package com.adamkali.dwm.gui;

import com.adamkali.dwm.network.TardisAdminActionC2SPayload;
import com.adamkali.dwm.network.TardisAdminActionC2SPayload.Action;
import com.adamkali.dwm.network.TardisAdminDetailS2CPayload;
import com.adamkali.dwm.network.TardisAdminListC2SPayload;
import com.adamkali.dwm.network.TardisAdminListS2CPayload;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.admin.TardisAdminDetail;
import com.adamkali.dwm.tardis.admin.TardisAdminEntry;
import com.adamkali.dwm.tardis.admin.TardisAdminListRequests;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic.Filter;
import com.adamkali.dwm.tardis.admin.TardisAdminPage;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import com.adamkali.dwm.tardis.logic.FastReturnLogic;
import com.adamkali.dwm.tardis.logic.WaypointLogic;
import com.adamkali.dwm.text.DimensionNames;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * Operator console: a searchable list of every TARDIS beside the selected one's location, history and waypoints.
 * The server owns all the data; this screen only asks for it and for actions on it.
 */
@Environment(EnvType.CLIENT)
public class TardisAdminScreen extends Screen {
    public enum Tab {
        OVERVIEW, HISTORY, WAYPOINTS
    }

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("popup/background");
    private static final int WHITE = 0xFFFFFFFF;
    private static final int LABEL = 0xFFA0A0A0;
    private static final int GOLD = 0xFFD4A84B;
    private static final int GOOD = 0xFF7FE07F;
    private static final int BAD = 0xFFFF7A6A;
    private static final int FLIGHT = 0xFFFFD06A;
    private static final int BOX = 0xFF333333;

    private static final int MAX_PANEL_WIDTH = 480;
    private static final int MAX_PANEL_HEIGHT = 270;
    private static final int LIST_ROW_HEIGHT = 24;
    private static final int ROW_HEIGHT = 23;
    private static final int DETAIL_REFRESH_TICKS = 40;
    private static final int LIST_REFRESH_TICKS = 100;
    /** Wait for typing to pause before asking the server to search. */
    private static final int SEARCH_DELAY_TICKS = 6;

    private TardisAdminPage page;
    private int requestedPage;
    private final TardisAdminListRequests requests = new TardisAdminListRequests();
    private int searchDelay;
    private @Nullable Button previousPage;
    private @Nullable Button nextPage;
    private @Nullable UUID selectedId;
    private @Nullable TardisAdminDetail detail;
    private @Nullable Component status;
    private boolean statusGood;

    private String query = "";
    private Filter filter = Filter.ALL;
    private Tab tab = Tab.OVERVIEW;
    private int scroll;
    private boolean assigningOwner;
    private String ownerDraft = "";
    private int ticks;

    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int listWidth;
    private int rightLeft;
    private int rightWidth;
    private int contentTop;
    private int contentBottom;

    private @Nullable TardisList list;
    private final List<AbstractWidget> detailWidgets = new ArrayList<>();

    public TardisAdminScreen(TardisAdminPage page) {
        super(Component.translatable("dwm.gui.admin.title"));
        this.page = page;
        this.requestedPage = page.page();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(MAX_PANEL_WIDTH, width - 8);
        panelHeight = Math.min(MAX_PANEL_HEIGHT, height - 8);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        listWidth = Math.clamp(panelWidth * 32 / 100, 118, 150);
        rightLeft = left + listWidth + 10;
        rightWidth = panelWidth - listWidth - 16;
        contentTop = top + 64;
        contentBottom = top + panelHeight - 40;
        detailWidgets.clear();

        EditBox search = new EditBox(font, left + 6, top + 20, listWidth, 16,
                Component.translatable("dwm.gui.admin.search"));
        search.setHint(Component.translatable("dwm.gui.admin.search"));
        search.setMaxLength(TardisAdminLogic.MAX_QUERY_LENGTH);
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            requestedPage = 0;
            requests.operatorChanged();
            searchDelay = SEARCH_DELAY_TICKS;
        });
        addRenderableWidget(search);

        for (Filter value : Filter.values()) {
            addRenderableWidget(Button.builder(
                            Component.translatable("dwm.gui.admin.filter." + value.name().toLowerCase(Locale.ROOT)),
                            button -> {
                                filter = value;
                                showPage(0);
                            })
                    .bounds(chipX(value), top + 39, chipWidth(value), 14)
                    .build());
        }

        int listHeight = panelHeight - 78;
        list = new TardisList(minecraft, listWidth, listHeight, top + 56);
        list.updateSizeAndPosition(listWidth, listHeight, left + 6, top + 56);
        addRenderableWidget(list);
        previousPage = addRenderableWidget(Button.builder(
                        Component.translatable("dwm.gui.admin.previous_page"), button -> showPage(page.page() - 1))
                .bounds(left + 6, top + panelHeight - 20, 24, 14)
                .build());
        nextPage = addRenderableWidget(Button.builder(
                        Component.translatable("dwm.gui.admin.next_page"), button -> showPage(page.page() + 1))
                .bounds(left + 6 + listWidth - 24, top + panelHeight - 20, 24, 14)
                .build());
        fillList();
        updatePager();

        selectFirstIfNone();
        refreshDetail();
    }

    /** The filter chips share the list's width in proportion to their label lengths. */
    private int chipWidth(Filter value) {
        int usable = listWidth - 4;
        int all = usable * 22 / 100;
        int flying = usable * 34 / 100;
        return switch (value) {
            case ALL -> all;
            case IN_FLIGHT -> flying;
            case UNOWNED -> usable - all - flying;
        };
    }

    private int chipX(Filter value) {
        int x = left + 6;
        for (Filter before : Filter.values()) {
            if (before == value) {
                break;
            }
            x += chipWidth(before) + 2;
        }
        return x;
    }

    // ---- Server updates ----

    public void updatePage(TardisAdminListS2CPayload payload) {
        // A reply to an earlier search or page is out of date.
        if (!requests.isCurrent(payload.requestId())) {
            return;
        }
        TardisAdminPage updated = payload.page();
        requestedPage = updated.page();
        if (!updated.equals(page)) {
            boolean turned = updated.page() != page.page();
            page = updated;
            fillList();
            if (turned && list != null) {
                list.setScrollAmount(0);
            }
            updatePager();
        }
        // Never leave actions pointing at a TARDIS the operator has searched or paged away from.
        if (requests.takeOperatorChange() && selectedId != null && !shownIds().contains(selectedId)) {
            deselect();
        }
        selectFirstIfNone();
    }

    private void selectFirstIfNone() {
        if (selectedId == null && !page.entries().isEmpty()) {
            select(page.entries().getFirst().id());
        }
    }

    private void showPage(int number) {
        requestedPage = number;
        requests.operatorChanged();
        requestList();
    }

    private void requestList() {
        searchDelay = 0;
        ClientPlayNetworking.send(new TardisAdminListC2SPayload(filter, query, requestedPage, requests.nextId()));
    }

    private void updatePager() {
        if (previousPage == null || nextPage == null) {
            return;
        }
        previousPage.visible = page.pageCount() > 1;
        nextPage.visible = page.pageCount() > 1;
        previousPage.active = page.page() > 0;
        nextPage.active = page.page() < page.pageCount() - 1;
    }

    /** Zero-based page the list is showing. */
    public int shownPage() {
        return page.page();
    }

    /** Ids in the list, in order. */
    public List<UUID> shownIds() {
        return page.entries().stream().map(TardisAdminEntry::id).toList();
    }

    public void updateDetail(TardisAdminDetailS2CPayload payload) {
        if (!payload.tardisId().equals(selectedId)) {
            return;
        }
        if (payload.close()) {
            onClose();
            return;
        }
        if (payload.message() != null) {
            status = payload.message();
            statusGood = payload.success();
            // An action may have changed the list, for example the owner.
            requestList();
        }
        if (!Objects.equals(detail, payload.detail())) {
            detail = payload.detail();
            refreshDetail();
        }
    }

    @Override
    public void tick() {
        ticks++;
        if (searchDelay > 0) {
            if (--searchDelay == 0) {
                requestList();
            }
        } else if (ticks % LIST_REFRESH_TICKS == 0) {
            requestList();
        }
        if (ticks % DETAIL_REFRESH_TICKS == 0 && selectedId != null) {
            send(TardisAdminActionC2SPayload.of(Action.DETAIL, selectedId));
        }
    }

    // ---- State ----

    /** Selects a TARDIS and asks the server for its detail. Public so client GameTests can drive the screen. */
    public void select(UUID tardisId) {
        if (tardisId.equals(selectedId)) {
            return;
        }
        reset(tardisId);
        if (list != null) {
            list.highlight(tardisId);
        }
        send(TardisAdminActionC2SPayload.of(Action.DETAIL, tardisId));
        refreshDetail();
    }

    private void deselect() {
        reset(null);
        refreshDetail();
    }

    private void reset(@Nullable UUID tardisId) {
        selectedId = tardisId;
        detail = null;
        status = null;
        scroll = 0;
        assigningOwner = false;
        ownerDraft = "";
    }

    public @Nullable UUID selectedId() {
        return selectedId;
    }

    public void showTab(Tab value) {
        tab = value;
        scroll = 0;
        refreshDetail();
    }

    /** True once the server has sent the selected TARDIS. */
    public boolean hasDetail() {
        return detail != null;
    }

    private static void send(TardisAdminActionC2SPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    private void act(Action action) {
        send(TardisAdminActionC2SPayload.of(action, selectedId));
    }

    private void fillList() {
        if (list == null) {
            return;
        }
        double amount = list.scrollAmount();
        list.fill(page.entries());
        list.setScrollAmount(amount);
    }

    // ---- Right pane ----

    private void refreshDetail() {
        if (list == null) {
            return;
        }
        detailWidgets.forEach(this::removeWidget);
        detailWidgets.clear();
        if (detail == null) {
            return;
        }
        TardisAdminDetail shown = detail;
        boolean flying = shown.entry().inFlight();

        add(Button.builder(Component.translatable("dwm.gui.admin.copy_id"), button -> {
            minecraft.keyboardHandler.setClipboard(shown.entry().id().toString());
            status = Component.translatable("dwm.gui.admin.copied");
            statusGood = true;
        }).bounds(rightLeft + rightWidth - 48, top + 30, 48, 14).build());

        int tabWidth = (rightWidth - 4) / 3;
        int tabX = rightLeft;
        for (Tab value : Tab.values()) {
            add(Button.builder(tabLabel(value, shown), button -> showTab(value))
                    .bounds(tabX, top + 46, tabWidth, 14)
                    .build());
            tabX += tabWidth + 2;
        }

        switch (tab) {
            case OVERVIEW -> addOverviewButtons(shown, flying);
            case HISTORY -> addHistoryButtons(shown);
            case WAYPOINTS -> addWaypointButtons(shown);
        }
        addFooter(shown, flying);
    }

    private Component tabLabel(Tab value, TardisAdminDetail shown) {
        return switch (value) {
            case OVERVIEW -> Component.translatable("dwm.gui.admin.tab.overview");
            case HISTORY -> Component.translatable("dwm.gui.admin.tab.history",
                    shown.history().size(), FastReturnLogic.MAX_HISTORY);
            case WAYPOINTS -> Component.translatable("dwm.gui.admin.tab.waypoints",
                    shown.waypoints().size(), WaypointLogic.MAX_WAYPOINTS);
        };
    }

    private void addOverviewButtons(TardisAdminDetail shown, boolean flying) {
        int boxWidth = (rightWidth - 4) / 2;
        Button exterior = Button.builder(Component.translatable("dwm.gui.admin.teleport_exterior"),
                        button -> act(Action.TELEPORT_EXTERIOR))
                .bounds(rightLeft + 4, contentTop + 58, boxWidth - 8, 16)
                .build();
        exterior.active = !flying && shown.exterior() != null;
        if (flying) {
            exterior.setTooltip(Tooltip.create(Component.translatable("dwm.gui.admin.unavailable_in_flight")));
        }
        add(exterior);
        Button interior = Button.builder(Component.translatable("dwm.gui.admin.teleport_interior"),
                        button -> act(Action.TELEPORT_INTERIOR))
                .bounds(rightLeft + boxWidth + 8, contentTop + 58, boxWidth - 8, 16)
                .build();
        // The server can also build the room of a landed TARDIS that has no plot yet.
        interior.active = shown.interior() != null || (!flying && shown.exterior() != null);
        add(interior);
    }

    private int visibleRows() {
        return Math.max(1, (contentBottom - contentTop) / ROW_HEIGHT);
    }

    private int rowCount() {
        if (detail == null) {
            return 0;
        }
        return switch (tab) {
            case OVERVIEW -> 0;
            case HISTORY -> detail.history().size();
            case WAYPOINTS -> detail.waypoints().size();
        };
    }

    private void addHistoryButtons(TardisAdminDetail shown) {
        scroll = Math.clamp(scroll, 0, Math.max(0, shown.history().size() - visibleRows()));
        for (int row = 0; row < visibleRows() && scroll + row < shown.history().size(); row++) {
            TardisExteriorLocation location = shown.history().get(scroll + row);
            add(Button.builder(Component.translatable("dwm.gui.admin.teleport"),
                            button -> send(new TardisAdminActionC2SPayload(
                                    Action.TELEPORT_HISTORY, selectedId, null, "", location)))
                    .bounds(rightLeft + rightWidth - 58, contentTop + row * ROW_HEIGHT + 3, 52, 16)
                    .build());
        }
    }

    private void addWaypointButtons(TardisAdminDetail shown) {
        scroll = Math.clamp(scroll, 0, Math.max(0, shown.waypoints().size() - visibleRows()));
        for (int row = 0; row < visibleRows() && scroll + row < shown.waypoints().size(); row++) {
            TardisWaypoint waypoint = shown.waypoints().get(scroll + row);
            int y = contentTop + row * ROW_HEIGHT + 3;
            add(Button.builder(Component.translatable("dwm.gui.admin.teleport"),
                            button -> send(new TardisAdminActionC2SPayload(
                                    Action.TELEPORT_WAYPOINT, selectedId, waypoint.id, "", null)))
                    .bounds(rightLeft + rightWidth - 102, y, 52, 16)
                    .build());
            add(Button.builder(Component.translatable("dwm.gui.admin.delete"),
                            button -> confirm(
                                    Component.translatable("dwm.gui.admin.delete_waypoint.title"),
                                    Component.translatable("dwm.gui.admin.delete_waypoint.message", waypoint.name),
                                    new TardisAdminActionC2SPayload(
                                            Action.DELETE_WAYPOINT, selectedId, waypoint.id, "", null)))
                    .bounds(rightLeft + rightWidth - 48, y, 42, 16)
                    .build());
        }
    }

    private void addFooter(TardisAdminDetail shown, boolean flying) {
        int y = top + panelHeight - 24;
        if (assigningOwner) {
            EditBox name = new EditBox(font, rightLeft, y, rightWidth - 108, 18,
                    Component.translatable("dwm.gui.admin.player_name"));
            name.setHint(Component.translatable("dwm.gui.admin.player_name"));
            name.setMaxLength(TardisAdminActionC2SPayload.MAX_NAME_LENGTH);
            name.setValue(ownerDraft);
            name.setResponder(value -> ownerDraft = value);
            add(name);
            add(Button.builder(Component.translatable("dwm.gui.admin.assign"), button -> {
                send(new TardisAdminActionC2SPayload(Action.SET_OWNER, selectedId, null, name.getValue(), null));
                assigningOwner = false;
                refreshDetail();
            }).bounds(rightLeft + rightWidth - 104, y, 50, 18).build());
            add(Button.builder(CommonComponents.GUI_CANCEL, button -> {
                assigningOwner = false;
                refreshDetail();
            }).bounds(rightLeft + rightWidth - 52, y, 52, 18).build());
            setFocused(name);
            return;
        }

        int ownerWidth = (rightWidth - 4) * 28 / 100;
        add(Button.builder(Component.translatable("dwm.gui.admin.set_owner"), button -> {
            assigningOwner = true;
            refreshDetail();
        }).bounds(rightLeft, y, ownerWidth, 18).build());

        Button clear = Button.builder(Component.translatable("dwm.gui.admin.clear_owner"), button -> confirm(
                        Component.translatable("dwm.gui.admin.clear_owner.title"),
                        Component.translatable("dwm.gui.admin.clear_owner.message", ownerName(shown.entry())),
                        TardisAdminActionC2SPayload.of(Action.CLEAR_OWNER, selectedId)))
                .bounds(rightLeft + ownerWidth + 2, y, ownerWidth, 18)
                .build();
        clear.active = shown.entry().ownerUuid() != null;
        add(clear);

        Button rebuild = Button.builder(Component.translatable("dwm.gui.admin.rebuild"), button -> confirm(
                        Component.translatable("dwm.gui.admin.rebuild.title"),
                        Component.translatable("dwm.gui.admin.rebuild.message",
                                ownerName(shown.entry()), shown.entry().shortId()),
                        TardisAdminActionC2SPayload.of(Action.REBUILD, selectedId)))
                .bounds(rightLeft + 2 * ownerWidth + 4, y, rightWidth - 2 * ownerWidth - 4, 18)
                .build();
        rebuild.active = !flying;
        if (flying) {
            rebuild.setTooltip(Tooltip.create(Component.translatable("dwm.gui.admin.unavailable_in_flight")));
        }
        add(rebuild);
    }

    private <T extends AbstractWidget> void add(T widget) {
        detailWidgets.add(addRenderableWidget(widget));
    }

    private void confirm(Component title, Component message, TardisAdminActionC2SPayload action) {
        minecraft.gui.setScreen(new PopupScreen.Builder(this, title)
                .addMessage(message)
                .addButton(CommonComponents.GUI_YES, popup -> {
                    send(action);
                    popup.onClose();
                })
                .addButton(CommonComponents.GUI_NO, PopupScreen::onClose)
                .build());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (assigningOwner && event.isEscape()) {
            assigningOwner = false;
            refreshDetail();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= rightLeft && y >= contentTop && y < contentBottom && rowCount() > visibleRows()) {
            int next = Math.clamp(scroll - (int) Math.signum(scrollY), 0, rowCount() - visibleRows());
            if (next != scroll) {
                scroll = next;
                refreshDetail();
            }
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    // ---- Drawing ----

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, panelWidth, panelHeight);
        drawContentBackground(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(font, getTitle(), left + 7, top + 7, WHITE, false);
        Component summary = Component.translatable("dwm.gui.admin.summary",
                page.total(), page.owned(), page.inFlight());
        graphics.text(font, summary, left + panelWidth - 7 - font.width(summary), top + 7, LABEL, false);
        drawChipUnderline(graphics);
        if (page.pageCount() > 1) {
            graphics.centeredText(font, Component.translatable("dwm.gui.admin.page",
                    page.page() + 1, page.pageCount()), left + 6 + listWidth / 2, top + panelHeight - 17, LABEL);
        }

        if (page.entries().isEmpty() && page.total() > 0) {
            graphics.centeredText(font, Component.translatable("dwm.gui.admin.no_matches"),
                    left + 6 + listWidth / 2, top + 64, LABEL);
        }

        if (detail == null) {
            if (page.total() == 0 || selectedId != null) {
                graphics.text(font, Component.translatable(page.total() == 0
                                ? "dwm.gui.admin.empty"
                                : "dwm.gui.admin.loading"),
                        rightLeft, contentTop, LABEL, false);
            }
            return;
        }
        drawDetail(graphics, detail);
    }

    private void drawContentBackground(GuiGraphicsExtractor graphics) {
        if (detail == null) {
            return;
        }
        if (tab == Tab.OVERVIEW) {
            int boxWidth = (rightWidth - 4) / 2;
            graphics.fill(rightLeft, contentTop, rightLeft + boxWidth, contentTop + 78, BOX);
            graphics.fill(rightLeft + boxWidth + 4, contentTop, rightLeft + 2 * boxWidth + 4, contentTop + 78, BOX);
            return;
        }
        for (int row = 0; row < Math.min(visibleRows(), rowCount() - scroll); row++) {
            int y = contentTop + row * ROW_HEIGHT;
            graphics.fill(rightLeft, y, rightLeft + rightWidth - 3, y + ROW_HEIGHT - 1, BOX);
        }
    }

    private void drawChipUnderline(GuiGraphicsExtractor graphics) {
        graphics.fill(chipX(filter), top + 53, chipX(filter) + chipWidth(filter), top + 55, GOLD);
        if (detail != null) {
            int tabWidth = (rightWidth - 4) / 3;
            int tabX = rightLeft + tab.ordinal() * (tabWidth + 2);
            graphics.fill(tabX, top + 60, tabX + tabWidth, top + 62, GOLD);
        }
    }

    private void drawDetail(GuiGraphicsExtractor graphics, TardisAdminDetail shown) {
        TardisAdminEntry entry = shown.entry();
        Component phase = Component.translatable("dwm.gui.admin.phase." + entry.phase().name().toLowerCase(Locale.ROOT));
        int phaseColor = entry.inFlight() ? FLIGHT : GOOD;
        graphics.text(font, fit(ownerName(entry).getString(), rightWidth - font.width(phase) - 6),
                rightLeft, top + 20, WHITE, false);
        graphics.text(font, phase, rightLeft + rightWidth - font.width(phase), top + 20, phaseColor, false);
        graphics.text(font, fit(Component.translatable(entry.variant().getId().toLanguageKey()).getString()
                        + " · " + entry.shortId(), rightWidth - 54),
                rightLeft, top + 33, LABEL, false);

        switch (tab) {
            case OVERVIEW -> drawOverview(graphics, shown);
            case HISTORY -> drawHistory(graphics, shown);
            case WAYPOINTS -> drawWaypoints(graphics, shown);
        }

        if (status != null) {
            graphics.text(font, fit(status.getString(), rightWidth), rightLeft, top + panelHeight - 35,
                    statusGood ? GOOD : BAD, false);
        }
    }

    private void drawOverview(GuiGraphicsExtractor graphics, TardisAdminDetail shown) {
        int boxWidth = (rightWidth - 4) / 2;
        int textWidth = boxWidth - 8;
        int exteriorX = rightLeft + 4;
        int interiorX = rightLeft + boxWidth + 8;

        graphics.text(font, Component.translatable(shown.entry().inFlight()
                        ? "dwm.gui.admin.last_exterior"
                        : "dwm.gui.admin.exterior"), exteriorX, contentTop + 5, GOLD, false);
        TardisExteriorLocation exterior = shown.exterior();
        if (exterior == null) {
            graphics.text(font, Component.translatable("dwm.gui.admin.never_landed"),
                    exteriorX, contentTop + 18, LABEL, false);
        } else {
            graphics.text(font, fit(DimensionNames.of(exterior.dimension).getString(), textWidth),
                    exteriorX, contentTop + 18, WHITE, false);
            graphics.text(font, fit(coords(exterior.x, exterior.y, exterior.z), textWidth),
                    exteriorX, contentTop + 30, WHITE, false);
            graphics.text(font, Component.translatable("dwm.gui.admin.faces", facing(exterior.rotation)),
                    exteriorX, contentTop + 42, LABEL, false);
        }

        graphics.text(font, Component.translatable("dwm.gui.admin.interior"), interiorX, contentTop + 5, GOLD, false);
        if (shown.interior() == null) {
            graphics.text(font, Component.translatable("dwm.gui.admin.not_built"),
                    interiorX, contentTop + 18, LABEL, false);
        } else {
            graphics.text(font, fit("dwm:tardis", textWidth), interiorX, contentTop + 18, WHITE, false);
            graphics.text(font, fit(coords(shown.interior().getX(), shown.interior().getY(), shown.interior().getZ()),
                    textWidth), interiorX, contentTop + 30, WHITE, false);
            graphics.text(font, Component.translatable("dwm.gui.admin.rooms", shown.addedRooms()),
                    interiorX, contentTop + 42, LABEL, false);
        }

        int statsY = contentTop + 83;
        stat(graphics, rightLeft, statsY, "dwm.gui.admin.doors",
                Component.translatable(shown.doorsLocked() ? "dwm.gui.admin.locked" : "dwm.gui.admin.unlocked"),
                WHITE);
        stat(graphics, interiorX - 4, statsY, "dwm.gui.admin.cloak",
                shown.cloaked() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF, WHITE);
        stat(graphics, rightLeft, statsY + 12, "dwm.gui.admin.artron",
                Component.literal(shown.artron() + " / " + ArtronLogic.CAPACITY),
                shown.artron() < ArtronLogic.CAPACITY / 5 ? BAD : WHITE);
    }

    private void stat(GuiGraphicsExtractor graphics, int x, int y, String key, Component value, int color) {
        Component label = Component.translatable(key);
        graphics.text(font, label, x, y, LABEL, false);
        graphics.text(font, value, x + font.width(label) + 4, y, color, false);
    }

    private void drawHistory(GuiGraphicsExtractor graphics, TardisAdminDetail shown) {
        if (shown.history().isEmpty()) {
            graphics.text(font, Component.translatable("dwm.gui.admin.no_history"),
                    rightLeft, contentTop + 4, LABEL, false);
            return;
        }
        int textWidth = rightWidth - 70;
        for (int row = 0; row < visibleRows() && scroll + row < shown.history().size(); row++) {
            TardisExteriorLocation location = shown.history().get(scroll + row);
            int y = contentTop + row * ROW_HEIGHT;
            graphics.text(font, fit((scroll + row + 1) + ". "
                            + DimensionNames.of(location.dimension).getString()
                            + " · " + facing(location.rotation).getString(), textWidth),
                    rightLeft + 4, y + 3, WHITE, false);
            graphics.text(font, fit(coords(location.x, location.y, location.z), textWidth),
                    rightLeft + 4, y + 13, LABEL, false);
        }
        drawScrollbar(graphics);
    }

    private void drawWaypoints(GuiGraphicsExtractor graphics, TardisAdminDetail shown) {
        if (shown.waypoints().isEmpty()) {
            graphics.text(font, Component.translatable("dwm.gui.admin.no_waypoints"),
                    rightLeft, contentTop + 4, LABEL, false);
            return;
        }
        int textWidth = rightWidth - 112;
        for (int row = 0; row < visibleRows() && scroll + row < shown.waypoints().size(); row++) {
            TardisWaypoint waypoint = shown.waypoints().get(scroll + row);
            int y = contentTop + row * ROW_HEIGHT;
            graphics.text(font, fit(waypoint.name, textWidth), rightLeft + 4, y + 3, WHITE, false);
            graphics.text(font, fit(coords(waypoint.x, waypoint.y, waypoint.z) + " · "
                            + DimensionNames.of(waypoint.dimension).getString(), textWidth),
                    rightLeft + 4, y + 13, LABEL, false);
        }
        drawScrollbar(graphics);
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics) {
        int rows = rowCount();
        if (rows <= visibleRows()) {
            return;
        }
        int track = visibleRows() * ROW_HEIGHT;
        int thumb = Math.max(8, track * visibleRows() / rows);
        int y = contentTop + (track - thumb) * scroll / (rows - visibleRows());
        graphics.fill(rightLeft + rightWidth - 2, y, rightLeft + rightWidth, y + thumb, LABEL);
    }

    private String fit(String text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        return font.plainSubstrByWidth(text, maxWidth - font.width("…")) + "…";
    }

    private static String coords(int x, int y, int z) {
        return x + ", " + y + ", " + z;
    }

    private static Component facing(int rotation) {
        return Component.translatable("dwm.gui.admin.facing."
                + TardisExteriorFacing.doorDirection(rotation).getName());
    }

    private static Component ownerName(TardisAdminEntry entry) {
        if (entry.ownerUuid() == null) {
            return Component.translatable("dwm.gui.admin.unowned");
        }
        return entry.ownerName() == null
                ? Component.translatable("dwm.gui.admin.unknown_player")
                : Component.literal(entry.ownerName());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class TardisList extends ObjectSelectionList<TardisList.Row> {
        TardisList(Minecraft minecraft, int width, int height, int y) {
            super(minecraft, width, height, y, LIST_ROW_HEIGHT);
        }

        void fill(List<TardisAdminEntry> shown) {
            clearEntries();
            Row current = null;
            for (TardisAdminEntry entry : shown) {
                Row row = new Row(entry);
                addEntry(row);
                if (entry.id().equals(selectedId)) {
                    current = row;
                }
            }
            super.setSelected(current);
        }

        /** Marks the row for {@code tardisId} without selecting it again. */
        void highlight(UUID tardisId) {
            children().stream()
                    .filter(row -> row.entry.id().equals(tardisId))
                    .findFirst()
                    .ifPresent(super::setSelected);
        }

        @Override
        public int getRowWidth() {
            return listWidth - 10;
        }

        @Override
        protected int scrollBarX() {
            return getRight() - 6;
        }

        @Override
        public void setSelected(@Nullable Row row) {
            super.setSelected(row);
            if (row != null) {
                select(row.entry.id());
            }
        }

        class Row extends ObjectSelectionList.Entry<Row> {
            private final TardisAdminEntry entry;

            Row(TardisAdminEntry entry) {
                this.entry = entry;
            }

            @Override
            public void extractContent(
                    GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
                int textWidth = getContentWidth() - 2;
                graphics.text(font, fit(ownerName(entry).getString(), textWidth),
                        getContentX() + 1, getContentY() + 1,
                        entry.ownerUuid() == null ? LABEL : WHITE, false);
                String second = entry.inFlight()
                        ? Component.translatable("dwm.gui.admin.phase.in_flight").getString()
                        : entry.dimension() == null ? "" : DimensionNames.of(entry.dimension()).getString();
                graphics.text(font, fit(second.isEmpty() ? entry.shortId() : entry.shortId() + " · " + second, textWidth),
                        getContentX() + 1, getContentY() + 11,
                        entry.inFlight() ? FLIGHT : LABEL, false);
            }

            @Override
            public Component getNarration() {
                return ownerName(entry);
            }
        }
    }
}
