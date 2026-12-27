package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.item.SonicFieldMode;
import com.adamkali.dwm.item.SonicStateLogic;
import com.adamkali.dwm.item.SonicSurveyLogic;
import com.adamkali.dwm.item.SurveyTarget;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SonicSurveyGameTests {
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void scan_findsBuriedOresAndChestsInRange(GameTestHelper context) {
        BlockPos center = new BlockPos(4, 3, 4);
        BlockPos.betweenClosed(new BlockPos(1, 1, 1), new BlockPos(3, 5, 3))
                .forEach(pos -> context.setBlock(pos, Blocks.STONE));
        context.setBlock(new BlockPos(2, 3, 2), DWMBlocks.ZEITON_ORE);
        context.setBlock(new BlockPos(2, 2, 2), Blocks.DEEPSLATE_GOLD_ORE);
        context.setBlock(new BlockPos(5, 3, 4), Blocks.NETHER_QUARTZ_ORE);
        context.setBlock(new BlockPos(4, 3, 6), Blocks.CHEST);

        // Neighbouring tests share the level, so only this test's blocks are compared.
        List<BlockPos> placed = List.of(new BlockPos(2, 3, 2), new BlockPos(2, 2, 2),
                new BlockPos(5, 3, 4), new BlockPos(4, 3, 6), new BlockPos(1, 3, 2));
        Map<BlockPos, SurveyTarget> found = SonicSurveyLogic.scan(context.getLevel(), context.absolutePos(center))
                .stream()
                .collect(Collectors.toMap(SonicSurveyLogic.Hit::pos, SonicSurveyLogic.Hit::target));
        SurveyTarget[] expected = {SurveyTarget.ZEITON, SurveyTarget.GOLD, SurveyTarget.OTHER_ORE,
                SurveyTarget.CHEST, null};
        for (int i = 0; i < expected.length; i++) {
            SurveyTarget actual = found.get(context.absolutePos(placed.get(i)));
            if (actual != expected[i]) {
                throw new AssertionError("Expected " + expected[i] + " at " + placed.get(i) + ", got " + actual);
            }
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void scan_stopsAtEightBlocks(GameTestHelper context) {
        BlockPos ore = new BlockPos(1, 2, 1);
        context.setBlock(ore, DWMBlocks.ZEITON_ORE);
        BlockPos oreAbs = context.absolutePos(ore);
        if (!finds(context, oreAbs.above(8), oreAbs) || finds(context, oreAbs.above(9), oreAbs)) {
            throw new AssertionError("Survey must reach 8 blocks and no further");
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void surveySetting_installsOntoACraftedSonic(GameTestHelper context) {
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sonic = SonicStateLogic.openOnlyStack(new ItemStack(DWMItems.SONIC_THIRD_DOCTOR));
        ItemStack setting = new ItemStack(DWMItems.SONIC_SETTING_SURVEY);
        player.setItemInHand(InteractionHand.OFF_HAND, sonic);
        player.setItemInHand(InteractionHand.MAIN_HAND, setting);

        setting.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        if (!SonicStateLogic.isUnlocked(sonic, SonicFieldMode.SURVEY) || !setting.isEmpty()) {
            throw new AssertionError("Expected the Survey setting to be fitted and used up");
        }
        context.succeed();
    }

    private static boolean finds(GameTestHelper context, BlockPos center, BlockPos ore) {
        return SonicSurveyLogic.scan(context.getLevel(), center).stream().anyMatch(hit -> hit.pos().equals(ore));
    }
}
