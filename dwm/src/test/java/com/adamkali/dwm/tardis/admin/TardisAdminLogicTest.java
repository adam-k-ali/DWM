package com.adamkali.dwm.tardis.admin;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic.Filter;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TardisAdminLogicTest {
    private static final UUID ALICE = new UUID(0, 1);
    private static final UUID BOB = new UUID(0, 2);
    private static final Map<UUID, String> NAMES = Map.of(ALICE, "Alice");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static TardisDataModel model(UUID owner) {
        TardisDataModel model = new TardisDataModel();
        model.ownerUuid = owner;
        return model;
    }

    @Test
    void entriesSortNamedThenUnnamedThenUnowned() {
        TardisDataModel unowned = model(null);
        TardisDataModel alice = model(ALICE);
        TardisDataModel stranger = model(BOB);

        List<TardisAdminEntry> entries = TardisAdminLogic.entries(List.of(unowned, alice, stranger), NAMES::get);

        assertEquals(List.of(alice.uuid, stranger.uuid, unowned.uuid),
                entries.stream().map(TardisAdminEntry::id).toList());
        assertNull(entries.get(1).ownerName(), "uncached names stay unresolved");
    }

    @Test
    void detailNeverAllocatesAPlotOrExterior() {
        TardisDataModel model = model(null);

        TardisAdminDetail detail = TardisAdminLogic.detail(model, NAMES::get);

        assertNull(detail.interior());
        assertNull(detail.exterior());
        assertNull(detail.entry().dimension());
        assertNull(model.plotSlotX, "reading must not change the save");
        assertFalse(model.needsSaving());
    }

    @Test
    void detailUsesTheStoredPlotSlot() {
        TardisDataModel model = model(ALICE);
        model.plotSlotX = -1;
        model.plotSlotZ = 1;

        assertEquals(new BlockPos(-10000, 64, 10000), TardisAdminLogic.detail(model, NAMES::get).interior());
    }

    @Test
    void searchAndFilters() {
        TardisDataModel model = model(ALICE);
        model.setExteriorLocation("dwm:skaro", 1, 2, 3, 0);
        TardisAdminEntry entry = TardisAdminLogic.entry(model, NAMES::get);

        assertTrue(TardisAdminLogic.matches(entry, Filter.ALL, " ali "));
        assertTrue(TardisAdminLogic.matches(entry, Filter.ALL, "SKARO"));
        assertTrue(TardisAdminLogic.matches(entry, Filter.ALL, model.uuid.toString()));
        assertFalse(TardisAdminLogic.matches(entry, Filter.ALL, "nobody"));
        assertFalse(TardisAdminLogic.matches(entry, Filter.UNOWNED, ""));
        assertFalse(TardisAdminLogic.matches(entry, Filter.IN_FLIGHT, ""));

        model.setTravelPhase(TardisTravelPhase.DEMATERIALISING);
        assertTrue(TardisAdminLogic.matches(
                TardisAdminLogic.entry(model, NAMES::get), Filter.IN_FLIGHT, ""));
    }

    @Test
    void detailSurvivesTheWire() {
        TardisDataModel model = model(BOB);
        model.plotSlotX = 0;
        model.plotSlotZ = 0;
        model.setExteriorLocation("minecraft:overworld", -3021, -12, 884, 8);
        model.getLocationHistory().add(new TardisExteriorLocation("dwm:skaro", -90, 66, 210, 4));
        model.getWaypoints().add(new TardisWaypoint(new UUID(3, 4), "Base", "minecraft:the_nether", 1, -2, 3, 12));
        TardisAdminDetail sent = TardisAdminLogic.detail(model, NAMES::get);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        sent.write(buf);

        assertEquals(sent, TardisAdminDetail.read(buf));
        assertEquals(0, buf.readableBytes());
    }
}
