package com.adamkali.dwm.tardis.admin;

import java.util.function.Predicate;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import com.adamkali.dwm.tardis.interior.PlotSlot;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.interior.TardisPlotSlots;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * Read-only mapping and list filtering for the operator console. Nothing here changes a model: in particular the
 * interior is read from the stored plot slot, never allocated.
 */
public final class TardisAdminLogic {
    /** List filter chips. */
    public enum Filter {
        ALL, IN_FLIGHT, UNOWNED
    }

    /** Rows per page of the list. */
    public static final int PAGE_SIZE = 50;
    /** Longest search text the server accepts. */
    public static final int MAX_QUERY_LENGTH = 64;
    /** How far from a recorded spot, in each direction, the operator may be moved to find footing. */
    public static final int STAND_SEARCH_RADIUS = 3;

    private TardisAdminLogic() {
    }

    public static TardisAdminEntry entry(TardisDataModel model, Function<UUID, @Nullable String> names) {
        return new TardisAdminEntry(
                model.uuid,
                model.ownerUuid,
                model.ownerUuid == null ? null : names.apply(model.ownerUuid),
                model.variant == null ? new TardisDataModel().variant : model.variant,
                model.getTravelPhase(),
                model.hasExteriorLocation ? model.exteriorDimension : null
        );
    }

    /** Named owners first, by name; then owners the server cannot name; then unclaimed TARDISes. */
    public static List<TardisAdminEntry> entries(
            List<TardisDataModel> models,
            Function<UUID, @Nullable String> names
    ) {
        return models.stream()
                .map(model -> entry(model, names))
                .sorted(Comparator
                        .comparing((TardisAdminEntry e) -> e.ownerUuid() == null)
                        .thenComparing(e -> e.ownerName() == null)
                        .thenComparing(e -> Objects.toString(e.ownerName(), "").toLowerCase(Locale.ROOT))
                        .thenComparing(e -> e.id().toString()))
                .toList();
    }

    /**
     * The requested page of the entries that pass the filter and search, in the order given. A page number outside
     * the range is clamped, so a list that shrank still returns rows.
     */
    public static TardisAdminPage page(List<TardisAdminEntry> all, Filter filter, String query, int page) {
        List<TardisAdminEntry> matched = all.stream().filter(e -> matches(e, filter, query)).toList();
        int pageCount = Math.max(1, (matched.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int shown = Math.clamp(page, 0, pageCount - 1);
        int from = shown * PAGE_SIZE;
        return new TardisAdminPage(
                List.copyOf(matched.subList(from, Math.min(from + PAGE_SIZE, matched.size()))),
                shown,
                pageCount,
                all.size(),
                (int) all.stream().filter(e -> e.ownerUuid() != null).count(),
                (int) all.stream().filter(TardisAdminEntry::inFlight).count()
        );
    }

    /**
     * The spot nearest {@code preferred} that {@code canStand} accepts, never inside the shell at {@code shell}.
     * Empty when nothing within {@link #STAND_SEARCH_RADIUS} will do.
     */
    public static Optional<BlockPos> nearestStandable(BlockPos preferred, BlockPos shell, Predicate<BlockPos> canStand) {
        int r = STAND_SEARCH_RADIUS;
        return BlockPos.betweenClosedStream(preferred.offset(-r, -r, -r), preferred.offset(r, r, r))
                .map(BlockPos::immutable)
                .sorted(Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(preferred))
                        .thenComparingInt(pos -> Math.abs(pos.getY() - preferred.getY())))
                .filter(pos -> !pos.equals(shell) && !pos.equals(shell.above()))
                .filter(canStand)
                .findFirst();
    }

    public static TardisAdminDetail detail(TardisDataModel model, Function<UUID, @Nullable String> names) {
        TardisExteriorLocation exterior = model.hasExteriorLocation && model.exteriorDimension != null
                ? TardisExteriorLocation.fromModel(model)
                : null;
        PlotSlot slot = TardisPlotSlots.storedSlot(model);
        return new TardisAdminDetail(
                entry(model, names),
                exterior,
                slot == null ? null : TardisPlotAllocator.plotOrigin(slot),
                model.getArsPieces().size(),
                model.doorsLocked,
                model.cloaked,
                ArtronLogic.read(model),
                model.getLocationHistory().stream()
                        .filter(location -> location != null && location.dimension != null)
                        .toList(),
                model.getWaypoints().stream()
                        .filter(w -> w != null && w.id != null && w.dimension != null)
                        .map(w -> new TardisWaypoint(w.id, Objects.toString(w.name, ""), w.dimension,
                                w.x, w.y, w.z, w.rotation))
                        .toList()
        );
    }

    /**
     * Whether {@code entry} passes the filter chip and the search text. The text matches the owner name, the full
     * TARDIS id or the exterior dimension id, ignoring case.
     */
    public static boolean matches(TardisAdminEntry entry, Filter filter, String query) {
        if (filter == Filter.IN_FLIGHT && !entry.inFlight()) {
            return false;
        }
        if (filter == Filter.UNOWNED && entry.ownerUuid() != null) {
            return false;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return true;
        }
        String haystack = Objects.toString(entry.ownerName(), "") + '\n' + entry.id() + '\n'
                + Objects.toString(entry.dimension(), "");
        return haystack.toLowerCase(Locale.ROOT).contains(needle);
    }
}
