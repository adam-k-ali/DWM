package com.adamkali.dwm.gui;

import com.adamkali.dwm.guide.FieldGuideBodyPaginator;
import com.adamkali.dwm.guide.FieldGuideBookLayout;
import com.adamkali.dwm.guide.FieldGuideCatalog;
import com.adamkali.dwm.guide.FieldGuideChapter;
import com.adamkali.dwm.guide.FieldGuideItemName;
import com.adamkali.dwm.guide.FieldGuidePage;
import com.adamkali.dwm.guide.FieldGuideProgress;
import com.adamkali.dwm.guide.FieldGuideRecipeGridBuilder;
import com.adamkali.dwm.guide.FieldGuideRecipes;
import com.adamkali.dwm.guide.FieldGuideRowWidget;
import com.adamkali.dwm.guide.FieldGuideSelectorWidget;
import com.adamkali.dwm.guide.FieldGuideSlotWidget;
import com.adamkali.dwm.guide.FieldGuideTabWidget;
import com.adamkali.dwm.guide.FieldGuideVariantGroups;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The Field Guide book. Shows either the contents spread (chapters, search, topics) or one topic with its recipe.
 */
@Environment(EnvType.CLIENT)
public class FieldGuideScreen extends Screen {
    private static final Identifier BOOK_TEXTURE = Identifier.withDefaultNamespace("textures/gui/book.png");
    private static final Identifier FLAME_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final int BOOK_TEXTURE_SIZE = 256;
    private static final int RECIPE_ARROW_COLOR = 0xFF8B8B8B;

    private final @Nullable Screen parent;
    /** Text and art of the current spread, drawn over the book and under nothing else. */
    private final List<Renderable> decorations = new ArrayList<>();
    /** Contents widgets that change while the player types, so the search box itself can stay in place. */
    private final List<AbstractWidget> contentsWidgets = new ArrayList<>();
    /** Recipes opened by clicking ingredients, innermost last. */
    private final Deque<Identifier> browsedRecipes = new ArrayDeque<>();

    private List<FieldGuideChapter> chapters = List.of();
    private @Nullable FieldGuideChapter selectedChapter;
    /** Null while the contents spread is open. */
    private @Nullable FieldGuidePage selectedPage;
    private FieldGuideRecipes.Station selectedStation = FieldGuideRecipes.Station.CRAFTING;
    private int selectedGroupIndex;
    private boolean selectedZeiton;
    private int spreadIndex;
    private int scroll;
    private String query = "";
    private int bookLeft;
    private int bookTop;

    public FieldGuideScreen() {
        this(null, null);
    }

    public FieldGuideScreen(@Nullable FieldGuidePage initialPage) {
        this(null, initialPage);
    }

    public FieldGuideScreen(@Nullable Screen parent, @Nullable FieldGuidePage initialPage) {
        super(Component.translatable("dwm.guide.title"));
        this.parent = parent;
        selectedPage = initialPage;
    }

    @Override
    protected void init() {
        bookLeft = FieldGuideBookLayout.bookLeft(width);
        bookTop = FieldGuideBookLayout.bookTop(height);
        chapters = minecraft.level == null
                ? List.of()
                : FieldGuideCatalog.chapters(minecraft.level.registryAccess());
        if (selectedPage != null && !FieldGuideCatalog.allPages(chapters).contains(selectedPage)) {
            selectedPage = null;
        }
        if (selectedPage != null) {
            selectedChapter = FieldGuideCatalog.chapterForPage(chapters, selectedPage);
            progress().markRead(selectedPage);
        } else if (selectedChapter == null) {
            selectedChapter = firstUnfinishedChapter();
        }
        rebuild();
    }

    private @Nullable FieldGuideChapter firstUnfinishedChapter() {
        return chapters.stream()
                .filter(chapter -> progress().firstUnread(chapter.pages()) != null)
                .findFirst()
                .orElse(chapters.isEmpty() ? null : chapters.getFirst());
    }

    private void rebuild() {
        clearFocus();
        clearWidgets();
        decorations.clear();
        contentsWidgets.clear();

        // Tabs come first so that the book covers their right edge.
        for (int index = 0; index < chapters.size(); index++) {
            FieldGuideChapter chapter = chapters.get(index);
            addRenderableWidget(new FieldGuideTabWidget(
                    bookLeft + FieldGuideBookLayout.TAB_X,
                    bookTop + FieldGuideBookLayout.TAB_Y + index * FieldGuideBookLayout.TAB_HEIGHT,
                    Component.translatable(chapter.titleKey()),
                    icon(chapter.icon()),
                    chapter.equals(selectedChapter),
                    button -> openContents(chapter)
            ));
        }
        addRenderableOnly((graphics, mouseX, mouseY, delta) -> drawBook(graphics));
        addRenderableOnly((graphics, mouseX, mouseY, delta) ->
                decorations.forEach(decoration -> decoration.extractRenderState(graphics, mouseX, mouseY, delta)));

        if (selectedChapter == null) {
            addDoneButton(100);
        } else if (selectedPage == null) {
            buildContents();
            addDoneButton(100);
        } else {
            buildTopic(selectedChapter, selectedPage);
        }
    }

    // ---- Contents spread ----

    private void buildContents() {
        EditBox searchBox = new EditBox(
                font,
                bookLeft + FieldGuideBookLayout.CONTENTS_LEFT_X,
                bookTop + FieldGuideBookLayout.SEARCH_Y,
                FieldGuideBookLayout.CONTENTS_WIDTH,
                FieldGuideBookLayout.SEARCH_HEIGHT,
                Component.translatable("dwm.guide.search")
        );
        searchBox.setHint(Component.translatable("dwm.guide.search"));
        searchBox.setValue(query);
        searchBox.setResponder(value -> {
            query = value;
            scroll = 0;
            refreshContents();
        });
        addRenderableWidget(searchBox);
        refreshContents();
    }

    private void refreshContents() {
        contentsWidgets.forEach(this::removeWidget);
        contentsWidgets.clear();
        decorations.clear();

        List<FieldGuidePage> allPages = FieldGuideCatalog.allPages(chapters);
        spreadHeader(
                FieldGuideBookLayout.CONTENTS_LEFT_X,
                Component.translatable("dwm.guide.index.header"),
                Component.translatable("dwm.guide.progress.total", progress().readCount(allPages), allPages.size())
        );
        boolean searching = !query.isBlank();
        for (int index = 0; index < chapters.size(); index++) {
            FieldGuideChapter chapter = chapters.get(index);
            int y = FieldGuideBookLayout.CHAPTER_LIST_Y + index * FieldGuideBookLayout.CHAPTER_ROW_HEIGHT;
            if (y + FieldGuideBookLayout.CHAPTER_ROW_HEIGHT > FieldGuideBookLayout.CONTENT_BOTTOM + 14) {
                break; // Extra datapack chapters still have a tab.
            }
            boolean selected = !searching && chapter.equals(selectedChapter);
            addContentsRow(
                    FieldGuideBookLayout.CONTENTS_LEFT_X,
                    y,
                    FieldGuideBookLayout.CHAPTER_ROW_HEIGHT,
                    Component.translatable(chapter.titleKey()),
                    new FieldGuideRowWidget.Look(
                            ItemStack.EMPTY,
                            null,
                            selected ? FieldGuideBookLayout.LINK_COLOR : FieldGuideBookLayout.TEXT_COLOR,
                            3,
                            progress().firstUnread(chapter.pages()) == null,
                            selected,
                            false
                    ),
                    button -> openContents(chapter)
            );
        }
        if (searching) {
            buildSearchResults();
        } else {
            buildTopicList(Objects.requireNonNull(selectedChapter));
        }
    }

    private void buildTopicList(FieldGuideChapter chapter) {
        List<FieldGuidePage> pages = chapter.pages();
        spreadHeader(
                FieldGuideBookLayout.CONTENTS_RIGHT_X,
                Component.translatable(chapter.titleKey()),
                Component.translatable("dwm.guide.progress", progress().readCount(pages), pages.size())
        );
        scroll = Math.clamp(scroll, 0, Math.max(0, pages.size() - FieldGuideBookLayout.VISIBLE_TOPICS));
        int end = Math.min(pages.size(), scroll + FieldGuideBookLayout.VISIBLE_TOPICS);
        for (int index = scroll; index < end; index++) {
            FieldGuidePage page = pages.get(index);
            addContentsRow(
                    FieldGuideBookLayout.CONTENTS_RIGHT_X,
                    FieldGuideBookLayout.LIST_Y + (index - scroll) * FieldGuideBookLayout.TOPIC_ROW_HEIGHT,
                    FieldGuideBookLayout.TOPIC_ROW_HEIGHT,
                    Component.translatable(page.titleKey()),
                    new FieldGuideRowWidget.Look(
                            icon(page.icon()),
                            null,
                            FieldGuideBookLayout.TEXT_COLOR,
                            0,
                            progress().isRead(page),
                            false,
                            false
                    ),
                    button -> openPage(page)
            );
        }
        FieldGuidePage next = progress().firstUnread(pages);
        if (next != null) {
            Button continueButton = Button.builder(
                            Component.translatable("dwm.guide.continue"),
                            button -> openPage(next)
                    )
                    .bounds(
                            bookLeft + FieldGuideBookLayout.CONTENTS_RIGHT_X,
                            bookTop + FieldGuideBookLayout.CONTINUE_Y,
                            FieldGuideBookLayout.CONTENTS_WIDTH,
                            20
                    )
                    .build();
            contentsWidgets.add(addRenderableWidget(continueButton));
        }
    }

    private void buildSearchResults() {
        List<FieldGuidePage> results = FieldGuideCatalog.search(chapters, query, key -> I18n.get(key));
        spreadHeader(
                FieldGuideBookLayout.CONTENTS_RIGHT_X,
                Component.translatable("dwm.guide.search.results"),
                Component.literal(String.valueOf(results.size()))
        );
        if (results.isEmpty()) {
            text(
                    Component.translatable("dwm.guide.search.none"),
                    FieldGuideBookLayout.CONTENTS_RIGHT_X,
                    FieldGuideBookLayout.LIST_Y,
                    FieldGuideBookLayout.MUTED_COLOR
            );
            return;
        }
        scroll = Math.clamp(scroll, 0, Math.max(0, results.size() - FieldGuideBookLayout.VISIBLE_RESULTS));
        int end = Math.min(results.size(), scroll + FieldGuideBookLayout.VISIBLE_RESULTS);
        for (int index = scroll; index < end; index++) {
            FieldGuidePage page = results.get(index);
            FieldGuideChapter chapter = FieldGuideCatalog.chapterForPage(chapters, page);
            addContentsRow(
                    FieldGuideBookLayout.CONTENTS_RIGHT_X,
                    FieldGuideBookLayout.LIST_Y + (index - scroll) * FieldGuideBookLayout.RESULT_ROW_HEIGHT,
                    FieldGuideBookLayout.RESULT_ROW_HEIGHT,
                    Component.translatable(page.titleKey()),
                    new FieldGuideRowWidget.Look(
                            ItemStack.EMPTY,
                            Component.translatable(chapter.titleKey()),
                            FieldGuideBookLayout.TEXT_COLOR,
                            0,
                            false,
                            false,
                            false
                    ),
                    button -> openPage(page)
            );
        }
        if (end < results.size()) {
            text(
                    Component.translatable("dwm.guide.search.more", results.size() - end),
                    FieldGuideBookLayout.CONTENTS_RIGHT_X,
                    FieldGuideBookLayout.LIST_Y
                            + FieldGuideBookLayout.VISIBLE_RESULTS * FieldGuideBookLayout.RESULT_ROW_HEIGHT + 2,
                    FieldGuideBookLayout.MUTED_COLOR
            );
        }
    }

    private void addContentsRow(
            int x,
            int y,
            int rowHeight,
            Component message,
            FieldGuideRowWidget.Look look,
            Button.OnPress onPress
    ) {
        contentsWidgets.add(addRenderableWidget(new FieldGuideRowWidget(
                font,
                bookLeft + x,
                bookTop + y,
                FieldGuideBookLayout.CONTENTS_WIDTH,
                rowHeight,
                message,
                look,
                onPress
        )));
    }

    private void spreadHeader(int x, Component title, Component status) {
        int width = FieldGuideBookLayout.CONTENTS_WIDTH;
        header(x, width, title, FieldGuideBookLayout.TITLE_COLOR, status);
        rule(x, FieldGuideBookLayout.CONTENTS_RULE_Y, width);
    }

    // ---- Topic spread ----

    private void buildTopic(FieldGuideChapter chapter, FieldGuidePage page) {
        List<FieldGuidePage> seeAlso = seeAlso(page);
        List<FormattedCharSequence> lines = wrappedBody(page);
        List<FieldGuideBodyPaginator.Spread> spreads = spreads(page);
        spreadIndex = Math.clamp(spreadIndex, 0, spreads.size() - 1);
        FieldGuideBodyPaginator.Spread spread = spreads.get(spreadIndex);

        int left = FieldGuideBookLayout.TOPIC_LEFT_X;
        Component position = Component.translatable(
                "dwm.guide.progress",
                FieldGuideCatalog.pageIndexInChapter(chapter, page) + 1,
                chapter.pages().size()
        );
        rightAligned(position, left, FieldGuideBookLayout.TOPIC_WIDTH, FieldGuideBookLayout.PAGE_NUMBER_Y);
        addLink(
                Component.translatable("dwm.guide.back_to", Component.translatable(chapter.titleKey())),
                ItemStack.EMPTY,
                left,
                FieldGuideBookLayout.HEADER_Y,
                FieldGuideBookLayout.CONTENTS_WIDTH,
                FieldGuideBookLayout.LINE_HEIGHT,
                button -> openContents(chapter)
        );
        clipped(
                Component.translatable(page.titleKey()),
                left,
                FieldGuideBookLayout.TITLE_Y,
                FieldGuideBookLayout.TOPIC_WIDTH,
                FieldGuideBookLayout.TITLE_COLOR
        );
        rule(left, FieldGuideBookLayout.TOPIC_RULE_Y, FieldGuideBookLayout.TOPIC_WIDTH);
        int leftEnd = spread.start() + spread.left();
        lines(lines.subList(spread.start(), leftEnd), left, FieldGuideBookLayout.BODY_Y);
        lines(
                lines.subList(leftEnd, spread.end()),
                FieldGuideBookLayout.TOPIC_RIGHT_X,
                FieldGuideBookLayout.HEADER_Y
        );
        buildSeeAlso(seeAlso);

        Identifier recipeId = currentRecipe(page);
        boolean pinnable = false;
        if (recipeId != null) {
            Optional<FieldGuideRecipes.View> view = FieldGuideRecipes.view(minecraft, recipeId);
            pinnable = view.isPresent();
            buildRecipePage(page, view);
        }

        addPageArrow(false, FieldGuideBookLayout.ARROW_BACK_X, spreadIndex > 0 || neighbour(-1) != null);
        addPageArrow(
                true,
                FieldGuideBookLayout.ARROW_FORWARD_X,
                spreadIndex < spreads.size() - 1 || neighbour(1) != null
        );
        if (pinnable) {
            addPinAndDoneButtons(recipeId);
        } else {
            addDoneButton(100);
        }
    }

    private void buildSeeAlso(List<FieldGuidePage> pages) {
        if (pages.isEmpty()) {
            return;
        }
        int y = FieldGuideBookLayout.seeAlsoY(pages.size());
        text(
                Component.translatable("dwm.guide.see_also"),
                FieldGuideBookLayout.TOPIC_LEFT_X,
                y,
                FieldGuideBookLayout.MUTED_COLOR
        );
        y += FieldGuideBookLayout.LINE_HEIGHT + 1;
        for (FieldGuidePage page : pages) {
            addLink(
                    Component.translatable(page.titleKey()),
                    icon(page.icon()),
                    FieldGuideBookLayout.TOPIC_LEFT_X,
                    y,
                    FieldGuideBookLayout.TOPIC_WIDTH,
                    FieldGuideBookLayout.SEE_ALSO_ROW_HEIGHT,
                    button -> openPage(page)
            );
            y += FieldGuideBookLayout.SEE_ALSO_ROW_HEIGHT;
        }
    }

    private void buildRecipePage(FieldGuidePage page, Optional<FieldGuideRecipes.View> recipe) {
        int x = FieldGuideBookLayout.TOPIC_RIGHT_X;
        boolean browsing = !browsedRecipes.isEmpty();
        List<FieldGuideRecipes.Station> stations = FieldGuideRecipes.availableStations(page);
        List<FieldGuideVariantGroups.Group> groups =
                !browsing && selectedStation == FieldGuideRecipes.Station.CRAFTING ? craftingGroups(page) : List.of();
        boolean variants = groups.size() > 1;

        buildRecipeHeader(recipe, browsing, variants ? groups.size() : 0);
        if (recipe.isEmpty()) {
            lines(
                    font.split(
                            Component.translatable("dwm.guide.recipe.unavailable"),
                            FieldGuideBookLayout.TOPIC_WIDTH
                    ),
                    x,
                    FieldGuideBookLayout.RECIPE_Y
            );
            return;
        }
        FieldGuideRecipes.View view = recipe.get();

        int y = FieldGuideBookLayout.RECIPE_Y;
        if (!browsing && stations.size() > 1) {
            List<Button> selectors = new ArrayList<>();
            int selectorWidth = selectorWidth(stations.size());
            for (int index = 0; index < stations.size(); index++) {
                FieldGuideRecipes.Station station = stations.get(index);
                selectors.add(selector(index, selectorWidth, y, station.label(), station == selectedStation, () -> {
                    selectedStation = station;
                    selectedGroupIndex = 0;
                }));
            }
            selectors.forEach(this::addRenderableWidget);
            y += FieldGuideBookLayout.SELECTOR_HEIGHT + 3;
        }
        if (variants) {
            buildVariantPicker(groups, y - 1);
            y += 22;
        }
        if (browsing) {
            List<FormattedCharSequence> name = font.split(
                    view.result().getHoverName(),
                    FieldGuideBookLayout.TOPIC_WIDTH
            );
            name = name.subList(0, Math.min(2, name.size()));
            lines(name, x, y, FieldGuideBookLayout.TITLE_COLOR);
            y += name.size() * FieldGuideBookLayout.LINE_HEIGHT + 4;
        } else if (variants) {
            clipped(
                    view.result().getHoverName(),
                    x,
                    y,
                    FieldGuideBookLayout.TOPIC_WIDTH,
                    FieldGuideBookLayout.TITLE_COLOR
            );
            y += 13;
        }
        if (FieldGuideVariantGroups.hasPathToggle(groups)) {
            int selectorWidth = selectorWidth(2);
            addRenderableWidget(selector(
                    0, selectorWidth, y, Component.translatable("dwm.guide.recipe.path.vanilla"), !selectedZeiton,
                    () -> selectedZeiton = false
            ));
            addRenderableWidget(selector(
                    1, selectorWidth, y, Component.translatable("dwm.guide.recipe.path.zeiton"), selectedZeiton,
                    () -> selectedZeiton = true
            ));
            y += FieldGuideBookLayout.SELECTOR_HEIGHT + 2;
        }

        buildGrid(view, y);
        y += FieldGuideBookLayout.GRID_HEIGHT;
        if (variants) {
            Component cost = Component.literal(view.ingredients().stream()
                    .map(ingredient -> (ingredient.needed() > 1 ? ingredient.needed() + "× " : "")
                            + ingredient.options().getFirst().getHoverName().getString())
                    .collect(Collectors.joining(", ")));
            List<FormattedCharSequence> costLines = font.split(cost, FieldGuideBookLayout.TOPIC_WIDTH);
            int rows = (FieldGuideBookLayout.CONTENT_BOTTOM - y - 3) / FieldGuideBookLayout.LINE_HEIGHT;
            lines(
                    costLines.subList(0, Math.min(rows, costLines.size())),
                    x,
                    y + 3,
                    FieldGuideBookLayout.MUTED_COLOR
            );
        } else {
            buildIngredientList(view, y + 6);
        }
    }

    private void buildRecipeHeader(Optional<FieldGuideRecipes.View> recipe, boolean browsing, int variantCount) {
        int x = FieldGuideBookLayout.TOPIC_RIGHT_X;
        FieldGuideRecipes.Station station = recipe.map(FieldGuideRecipes.View::station).orElse(selectedStation);
        Component shape = station == FieldGuideRecipes.Station.CRAFTING && recipe.isPresent()
                ? Component.translatable(recipe.get().shaped()
                        ? "dwm.guide.recipe.shaped"
                        : "dwm.guide.recipe.shapeless")
                : CommonComponents.EMPTY;
        if (browsing) {
            Component back = Component.translatable("dwm.guide.recipe.back");
            addLink(
                    back,
                    ItemStack.EMPTY,
                    x,
                    FieldGuideBookLayout.HEADER_Y,
                    font.width(back),
                    FieldGuideBookLayout.LINE_HEIGHT,
                    button -> {
                        browsedRecipes.removeLast();
                        rebuild();
                    }
            );
            rightAligned(
                    station == FieldGuideRecipes.Station.CRAFTING ? shape : station.label(),
                    x,
                    FieldGuideBookLayout.TOPIC_WIDTH,
                    FieldGuideBookLayout.HEADER_Y
            );
        } else if (variantCount > 0) {
            Component label = recipe.isPresent()
                    ? Component.translatable("dwm.guide.recipe.station_shape", station.label(), shape)
                    : station.label();
            header(
                    x,
                    FieldGuideBookLayout.TOPIC_WIDTH,
                    label,
                    FieldGuideBookLayout.MUTED_COLOR,
                    Component.translatable("dwm.guide.progress", selectedGroupIndex + 1, variantCount)
            );
        } else {
            header(
                    x,
                    FieldGuideBookLayout.TOPIC_WIDTH,
                    station.label(),
                    FieldGuideBookLayout.MUTED_COLOR,
                    shape
            );
        }
    }

    private void buildVariantPicker(List<FieldGuideVariantGroups.Group> groups, int y) {
        int visible = FieldGuideBookLayout.VISIBLE_VARIANTS;
        // Keep the selection in view when a datapack page lists more results than fit on one row.
        int first = Math.clamp(selectedGroupIndex - visible / 2, 0, Math.max(0, groups.size() - visible));
        for (int index = first; index < Math.min(groups.size(), first + visible); index++) {
            Identifier recipeId = FieldGuideVariantGroups.recipeFor(groups.get(index), selectedZeiton);
            Optional<FieldGuideRecipes.View> view = FieldGuideRecipes.view(minecraft, recipeId);
            if (view.isEmpty()) {
                continue;
            }
            int groupIndex = index;
            addRenderableWidget(new FieldGuideSlotWidget(
                    minecraft,
                    bookLeft + FieldGuideBookLayout.TOPIC_RIGHT_X + (index - first) * FieldGuideBookLayout.VARIANT_STEP,
                    bookTop + y,
                    List.of(view.get().result()),
                    stack -> {
                        selectedGroupIndex = groupIndex;
                        rebuild();
                    }
            ).selected(index == selectedGroupIndex));
        }
    }

    private void buildGrid(FieldGuideRecipes.View view, int y) {
        int x = FieldGuideBookLayout.TOPIC_RIGHT_X;
        int middle = y + FieldGuideBookLayout.SLOT_SIZE;
        if (view.station() == FieldGuideRecipes.Station.CRAFTING) {
            decorations.add((graphics, mouseX, mouseY, delta) -> {
                for (int cell = 0; cell < 9; cell++) {
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            Identifier.withDefaultNamespace("container/slot"),
                            bookLeft + x + cell % 3 * FieldGuideBookLayout.SLOT_SIZE,
                            bookTop + y + cell / 3 * FieldGuideBookLayout.SLOT_SIZE,
                            FieldGuideBookLayout.SLOT_SIZE,
                            FieldGuideBookLayout.SLOT_SIZE
                    );
                }
            });
        } else if (view.station() == FieldGuideRecipes.Station.SMELTING) {
            decorations.add((graphics, mouseX, mouseY, delta) -> graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    FLAME_SPRITE,
                    bookLeft + x + FieldGuideBookLayout.SLOT_SIZE + 2,
                    bookTop + middle + FieldGuideBookLayout.SLOT_SIZE + 2,
                    14,
                    14
            ));
        }
        for (FieldGuideRecipeGridBuilder.GridSlot slot : view.slots()) {
            addRenderableWidget(ingredientSlot(
                    slot.options(),
                    x + slot.column() * FieldGuideBookLayout.SLOT_SIZE,
                    y + slot.row() * FieldGuideBookLayout.SLOT_SIZE
            ));
        }
        decorations.add((graphics, mouseX, mouseY, delta) -> drawRecipeArrow(
                graphics,
                bookLeft + x + FieldGuideBookLayout.RECIPE_ARROW_X,
                bookTop + middle
        ));
        addRenderableWidget(new FieldGuideSlotWidget(
                minecraft,
                bookLeft + x + FieldGuideBookLayout.RECIPE_RESULT_X,
                bookTop + middle,
                List.of(view.result()),
                null
        ));
    }

    private void buildIngredientList(FieldGuideRecipes.View view, int y) {
        int x = FieldGuideBookLayout.TOPIC_RIGHT_X;
        int listWidth = FieldGuideBookLayout.TOPIC_WIDTH;
        header(
                x,
                y,
                listWidth,
                Component.translatable("dwm.guide.recipe.ingredients"),
                FieldGuideBookLayout.MUTED_COLOR,
                Component.translatable("dwm.guide.recipe.have")
        );
        int top = y + FieldGuideBookLayout.LINE_HEIGHT + 1;
        List<FieldGuideRecipes.Ingredient> ingredients = view.ingredients();
        int columns = FieldGuideBookLayout.ingredientColumns(top, ingredients.size());
        int columnWidth = listWidth / columns;
        for (int index = 0; index < ingredients.size(); index++) {
            FieldGuideRecipes.Ingredient ingredient = ingredients.get(index);
            int slotX = x + index % columns * columnWidth;
            int slotY = top + index / columns * FieldGuideBookLayout.SLOT_SIZE;
            addRenderableWidget(ingredientSlot(ingredient.options(), slotX, slotY)
                    .count(ingredient.needed())
                    .missingWhen(() -> have(ingredient) < ingredient.needed()));
            decorations.add((graphics, mouseX, mouseY, delta) -> {
                int have = have(ingredient);
                Component count = Component.literal("×" + have);
                int color = have < ingredient.needed()
                        ? FieldGuideBookLayout.MISSING_COLOR
                        : FieldGuideBookLayout.MUTED_COLOR;
                int textX = bookLeft + slotX + FieldGuideBookLayout.SLOT_SIZE + 2;
                if (columns == 1) {
                    FieldGuideItemName.draw(
                            graphics,
                            font,
                            ingredient.shown().getHoverName(),
                            count,
                            textX,
                            bookTop + slotY,
                            listWidth - FieldGuideBookLayout.SLOT_SIZE - 2,
                            FieldGuideBookLayout.TEXT_COLOR,
                            color,
                            false
                    );
                } else {
                    graphics.text(font, count, textX, bookTop + slotY + 5, color, false);
                }
            });
        }
    }

    private FieldGuideSlotWidget ingredientSlot(List<ItemStack> options, int x, int y) {
        boolean clickable = options.stream().anyMatch(option -> canOpenRecipe(option.getItem()));
        FieldGuideSlotWidget slot = new FieldGuideSlotWidget(
                minecraft,
                bookLeft + x,
                bookTop + y,
                options,
                clickable ? stack -> openRecipeFor(stack.getItem()) : null
        );
        return clickable ? slot.hint(Component.translatable("dwm.guide.recipe.view")) : slot;
    }

    private int have(FieldGuideRecipes.Ingredient ingredient) {
        return minecraft.player == null ? 0 : ingredient.have(minecraft.player.getInventory());
    }

    private static int selectorWidth(int count) {
        return (FieldGuideBookLayout.TOPIC_WIDTH - (count - 1) * 2) / count;
    }

    private FieldGuideSelectorWidget selector(
            int index,
            int selectorWidth,
            int y,
            Component label,
            boolean selected,
            Runnable select
    ) {
        return new FieldGuideSelectorWidget(
                font,
                bookLeft + FieldGuideBookLayout.TOPIC_RIGHT_X + index * (selectorWidth + 2),
                bookTop + y,
                selectorWidth,
                label,
                selected,
                button -> {
                    select.run();
                    rebuild();
                }
        );
    }

    private void addLink(
            Component label,
            ItemStack icon,
            int x,
            int y,
            int linkWidth,
            int linkHeight,
            Button.OnPress onPress
    ) {
        addRenderableWidget(new FieldGuideRowWidget(
                font,
                bookLeft + x,
                bookTop + y,
                linkWidth,
                linkHeight,
                label,
                FieldGuideRowWidget.Look.link(icon),
                onPress
        ));
    }

    private void addPageArrow(boolean forward, int x, boolean available) {
        if (!available) {
            return;
        }
        PageButton arrow = new PageButton(
                bookLeft + x,
                bookTop + FieldGuideBookLayout.ARROW_Y,
                forward,
                button -> turnPage(forward ? 1 : -1),
                true
        );
        arrow.setMessage(Component.translatable(forward ? "dwm.guide.page.next" : "dwm.guide.page.previous"));
        addRenderableWidget(arrow);
    }

    // ---- Footer ----

    private void addDoneButton(int buttonWidth) {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(
                        bookLeft + (FieldGuideBookLayout.BOOK_WIDTH - buttonWidth) / 2,
                        bookTop + FieldGuideBookLayout.FOOTER_Y,
                        buttonWidth,
                        FieldGuideBookLayout.FOOTER_HEIGHT
                )
                .build());
    }

    private void addPinAndDoneButtons(Identifier recipeId) {
        int buttonWidth = 98;
        int left = bookLeft + FieldGuideBookLayout.BOOK_WIDTH / 2 - buttonWidth - 2;
        int y = bookTop + FieldGuideBookLayout.FOOTER_Y;
        addRenderableWidget(Button.builder(pinLabel(recipeId), button -> {
            progress().pin(recipeId.equals(progress().pinnedRecipe()) ? null : recipeId);
            button.setMessage(pinLabel(recipeId));
        }).bounds(left, y, buttonWidth, FieldGuideBookLayout.FOOTER_HEIGHT).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(left + buttonWidth + 4, y, buttonWidth, FieldGuideBookLayout.FOOTER_HEIGHT)
                .build());
    }

    private static Component pinLabel(Identifier recipeId) {
        return Component.translatable(recipeId.equals(progress().pinnedRecipe())
                ? "dwm.guide.recipe.unpin"
                : "dwm.guide.recipe.pin");
    }

    // ---- Navigation ----

    private void openContents(FieldGuideChapter chapter) {
        selectedChapter = chapter;
        selectedPage = null;
        query = "";
        scroll = 0;
        rebuild();
    }

    private void openPage(FieldGuidePage page) {
        openPage(page, 0);
    }

    private void openPage(FieldGuidePage page, int spread) {
        selectedPage = page;
        selectedChapter = FieldGuideCatalog.chapterForPage(chapters, page);
        selectedGroupIndex = 0;
        selectedZeiton = false;
        spreadIndex = spread;
        browsedRecipes.clear();
        List<FieldGuideRecipes.Station> stations = FieldGuideRecipes.availableStations(page);
        selectedStation = stations.isEmpty() ? FieldGuideRecipes.Station.CRAFTING : stations.getFirst();
        progress().markRead(page);
        rebuild();
    }

    private void turnPage(int delta) {
        if (selectedPage == null) {
            return;
        }
        int next = spreadIndex + delta;
        if (next >= 0 && next < spreads(selectedPage).size()) {
            spreadIndex = next;
            rebuild();
            return;
        }
        FieldGuidePage neighbour = neighbour(delta);
        if (neighbour != null) {
            openPage(neighbour, delta > 0 ? 0 : spreads(neighbour).size() - 1);
        }
    }

    private @Nullable FieldGuidePage neighbour(int delta) {
        return selectedPage == null ? null : FieldGuideCatalog.neighbour(chapters, selectedPage, delta);
    }

    /** Opens the topic that teaches the item, or shows its recipe in place when no topic does. */
    private void openRecipeFor(Item item) {
        FieldGuidePage page = pageFor(item);
        if (page != null) {
            openPage(page);
            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
            List<FieldGuideVariantGroups.Group> groups = craftingGroups(page);
            for (int index = 0; index < groups.size(); index++) {
                if (groups.get(index).resultId().equals(itemId)) {
                    selectedGroupIndex = index;
                    rebuild();
                }
            }
            return;
        }
        Identifier recipeId = FieldGuideRecipes.recipeFor(minecraft, item);
        if (recipeId != null) {
            browsedRecipes.addLast(recipeId);
            rebuild();
        }
    }

    private boolean canOpenRecipe(Item item) {
        return pageFor(item) != null || FieldGuideRecipes.recipeFor(minecraft, item) != null;
    }

    private @Nullable FieldGuidePage pageFor(Item item) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
        for (FieldGuidePage page : FieldGuideCatalog.allPages(chapters)) {
            List<Identifier> recipes = new ArrayList<>(page.craftingRecipes());
            Optional.ofNullable(page.smeltingRecipe()).ifPresent(recipes::add);
            Optional.ofNullable(page.stonecuttingRecipe()).ifPresent(recipes::add);
            if (!page.equals(selectedPage) && recipes.stream()
                    .anyMatch(recipe -> FieldGuideRecipes.resultId(minecraft, recipe).equals(itemId))) {
                return page;
            }
        }
        return null;
    }

    private @Nullable Identifier currentRecipe(FieldGuidePage page) {
        if (!browsedRecipes.isEmpty()) {
            return browsedRecipes.getLast();
        }
        return switch (selectedStation) {
            case CRAFTING -> {
                List<FieldGuideVariantGroups.Group> groups = craftingGroups(page);
                if (groups.isEmpty()) {
                    yield null;
                }
                selectedGroupIndex = Math.clamp(selectedGroupIndex, 0, groups.size() - 1);
                yield FieldGuideVariantGroups.recipeFor(groups.get(selectedGroupIndex), selectedZeiton);
            }
            case SMELTING -> page.smeltingRecipe();
            case STONECUTTING -> page.stonecuttingRecipe();
        };
    }

    private List<FieldGuideVariantGroups.Group> craftingGroups(FieldGuidePage page) {
        return FieldGuideVariantGroups.group(
                page.craftingRecipes(),
                recipe -> FieldGuideRecipes.resultId(minecraft, recipe)
        );
    }

    private List<FieldGuidePage> seeAlso(FieldGuidePage page) {
        return page.seeAlso().stream()
                .map(id -> FieldGuideCatalog.pageById(chapters, id))
                .filter(Objects::nonNull)
                .limit(FieldGuideBookLayout.MAX_SEE_ALSO)
                .toList();
    }

    private List<FormattedCharSequence> wrappedBody(FieldGuidePage page) {
        List<FormattedCharSequence> lines = new ArrayList<>(
                font.split(Component.translatable(page.bodyKey()), FieldGuideBookLayout.TOPIC_WIDTH)
        );
        if (page.patternPage()) {
            lines.add(FormattedCharSequence.EMPTY);
            lines.addAll(font.split(
                    Component.translatable("dwm.guide.pattern.all_colours"),
                    FieldGuideBookLayout.TOPIC_WIDTH
            ));
        }
        return lines;
    }

    private List<FieldGuideBodyPaginator.Spread> spreads(FieldGuidePage page) {
        boolean recipe = !FieldGuideRecipes.availableStations(page).isEmpty();
        return FieldGuideBodyPaginator.paginate(
                wrappedBody(page).size(),
                FieldGuideBookLayout.leftBodyRows(seeAlso(page).size()),
                recipe ? 0 : FieldGuideBookLayout.rightBodyRows()
        );
    }

    // ---- Drawing ----

    private void drawBook(GuiGraphicsExtractor graphics) {
        // The left leaf is the right leaf mirrored, by sampling the texture right to left.
        drawLeaf(
                graphics,
                bookLeft,
                FieldGuideBookLayout.LEAF_TEXTURE_X + FieldGuideBookLayout.LEAF_WIDTH,
                -FieldGuideBookLayout.LEAF_WIDTH
        );
        drawLeaf(
                graphics,
                bookLeft + FieldGuideBookLayout.LEAF_WIDTH,
                FieldGuideBookLayout.LEAF_TEXTURE_X,
                FieldGuideBookLayout.LEAF_WIDTH
        );
    }

    private void drawLeaf(GuiGraphicsExtractor graphics, int x, int textureX, int textureWidth) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BOOK_TEXTURE,
                x,
                bookTop,
                textureX,
                FieldGuideBookLayout.LEAF_TEXTURE_Y,
                FieldGuideBookLayout.LEAF_WIDTH,
                FieldGuideBookLayout.LEAF_HEIGHT,
                textureWidth,
                FieldGuideBookLayout.LEAF_HEIGHT,
                BOOK_TEXTURE_SIZE,
                BOOK_TEXTURE_SIZE
        );
    }

    /** The crafting table arrow: a 3px shaft with a triangular head, 22 by 15. */
    private static void drawRecipeArrow(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x + 1, y + 6, x + 15, y + 9, RECIPE_ARROW_COLOR);
        for (int row = 0; row < 15; row++) {
            int length = 8 - Math.abs(row - 7);
            graphics.fill(x + 15, y + row, x + 15 + length, y + row + 1, RECIPE_ARROW_COLOR);
        }
    }

    private void header(int x, int headerWidth, Component title, int color, Component status) {
        header(x, FieldGuideBookLayout.HEADER_Y, headerWidth, title, color, status);
    }

    private void header(int x, int y, int headerWidth, Component title, int color, Component status) {
        clipped(title, x, y, headerWidth - font.width(status) - 4, color);
        rightAligned(status, x, headerWidth, y);
    }

    private void rightAligned(Component text, int x, int areaWidth, int y) {
        text(text, x + areaWidth - font.width(text), y, FieldGuideBookLayout.MUTED_COLOR);
    }

    private void text(Component text, int x, int y, int color) {
        decorations.add((graphics, mouseX, mouseY, delta) ->
                graphics.text(font, text, bookLeft + x, bookTop + y, color, false));
    }

    private void clipped(Component text, int x, int y, int maxWidth, int color) {
        decorations.add((graphics, mouseX, mouseY, delta) -> drawClipped(graphics, text, x, y, maxWidth, color));
    }

    private void drawClipped(GuiGraphicsExtractor graphics, Component text, int x, int y, int maxWidth, int color) {
        FormattedCharSequence line = font.width(text) > maxWidth
                ? ComponentRenderUtils.clipText(text, font, maxWidth)
                : text.getVisualOrderText();
        graphics.text(font, line, bookLeft + x, bookTop + y, color, false);
    }

    private void lines(List<FormattedCharSequence> lines, int x, int y) {
        lines(lines, x, y, FieldGuideBookLayout.TEXT_COLOR);
    }

    private void lines(List<FormattedCharSequence> lines, int x, int y, int color) {
        List<FormattedCharSequence> shown = List.copyOf(lines);
        decorations.add((graphics, mouseX, mouseY, delta) -> {
            int lineY = bookTop + y;
            for (FormattedCharSequence line : shown) {
                graphics.text(font, line, bookLeft + x, lineY, color, false);
                lineY += FieldGuideBookLayout.LINE_HEIGHT;
            }
        });
    }

    private void rule(int x, int y, int ruleWidth) {
        decorations.add((graphics, mouseX, mouseY, delta) -> graphics.fill(
                bookLeft + x,
                bookTop + y,
                bookLeft + x + ruleWidth,
                bookTop + y + 1,
                FieldGuideBookLayout.ACCENT_COLOR
        ));
    }

    private static ItemStack icon(Optional<Identifier> itemId) {
        return new ItemStack(itemId.flatMap(BuiltInRegistries.ITEM::getOptional).orElse(DWMItems.FIELD_GUIDE));
    }

    private static FieldGuideProgress progress() {
        return FieldGuideProgress.get();
    }

    // ---- Screen ----

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }
        if (selectedPage != null || selectedChapter == null || scrollY == 0) {
            return false;
        }
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY));
        refreshContents();
        return true;
    }

    @Override
    public Component getNarrationMessage() {
        return selectedPage == null
                ? super.getNarrationMessage()
                : CommonComponents.joinForNarration(
                        super.getNarrationMessage(),
                        Component.translatable(selectedPage.titleKey()),
                        Component.translatable(selectedPage.bodyKey())
                );
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
