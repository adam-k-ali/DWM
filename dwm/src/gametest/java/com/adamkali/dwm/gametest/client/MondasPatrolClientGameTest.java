package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.world.DWMBiomeKeys;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lets the real spawner fill each Mondas surface biome around a creative player (whom Cybermen ignore) and checks
 * that patrols appear, stay together and stay within their numbers. {@code mondas_patrol} shows a marching squad.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasPatrolClientGameTest implements FabricClientGameTest {
    private static final int SAMPLES = 60;
    private static final int SAMPLE_TICKS = 200;

    /** What the player had around them over one stay in a biome. */
    private record Stay(int firstSeen, double averageSquads, int mostMembers, double strayShare, double longestMarch) {
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "creative");
            server.runCommand("difficulty normal");
            server.runCommand("gamerule spawn_mobs true");
            ClientGameTestSupport.toggleHud(context);

            Stay fields = stay(context, world, DWMBiomeKeys.MONDAS_MACHINE_FIELDS);
            photographSquad(context, world);
            Stay plains = stay(context, world, DWMBiomeKeys.MONDAS_FROST_PLAINS);
            Stay frostwood = stay(context, world, DWMBiomeKeys.MONDAS_FROSTWOOD);
            System.out.println("Patrols: fields " + fields + ", plains " + plains + ", frostwood " + frostwood);
            // Patrols elsewhere are rare enough to miss a stay altogether, so only their limits are certain.
            check(fields.averageSquads() > 1.0, "Machine Fields need patrols");
            check(fields.mostMembers() <= 35 && plains.mostMembers() <= 20 && frostwood.mostMembers() <= 15, "too many Cybermen");
            check(fields.longestMarch() > 5.0, "patrols stand still");
            for (Stay stay : List.of(fields, plains, frostwood)) {
                // A member can fall into a ravine it cannot leave, so a few strays are normal.
                check(stay.strayShare() < 0.2, "squads fall apart");
            }
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static Stay stay(ClientGameTestContext context, TestSingleplayerContext world, ResourceKey<Biome> biome) {
        TestServerContext server = world.getServer();
        BlockPos ground = server.computeOnServer(
                minecraft -> MondasDimensionClientGameTest.dryGround(MondasDimensionClientGameTest.mondas(minecraft), biome));
        server.runCommand("gamerule spawn_monsters false");
        MondasDimensionClientGameTest.view(context, world, ground.above(), 0, 5);
        server.runOnServer(minecraft -> cybermen(MondasDimensionClientGameTest.mondas(minecraft))
                .forEach(CyberMondanEntity::discard));
        server.runCommand("gamerule spawn_monsters true");

        int first = -1;
        int most = 0;
        double squads = 0;
        int members = 0;
        int strays = 0;
        double march = 0.0;
        Map<UUID, Vec3> leaders = Map.of();
        for (int sample = 1; sample <= SAMPLES; sample++) {
            int[] seen = server.computeOnServer(minecraft -> {
                ServerLevel level = MondasDimensionClientGameTest.mondas(minecraft);
                for (int tick = 0; tick < SAMPLE_TICKS; tick++) {
                    level.tick(() -> true);
                }
                return count(level);
            });
            if (first < 0 && seen[0] > 0) {
                first = sample * SAMPLE_TICKS;
            }
            squads += seen[0];
            most = Math.max(most, seen[1]);
            members += seen[1];
            strays += seen[2];
            Map<UUID, Vec3> before = leaders;
            leaders = server.computeOnServer(minecraft -> {
                Map<UUID, Vec3> positions = new HashMap<>();
                cybermen(MondasDimensionClientGameTest.mondas(minecraft)).stream().filter(CyberMondanEntity::isSquadLeader)
                        .forEach(leader -> positions.put(leader.getUUID(), leader.position()));
                return positions;
            });
            for (var leader : leaders.entrySet()) {
                Vec3 from = before.get(leader.getKey());
                march = from == null ? march : Math.max(march, from.distanceTo(leader.getValue()));
            }
        }
        return new Stay(first, squads / SAMPLES, most, members == 0 ? 0.0 : (double) strays / members, march);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static List<? extends CyberMondanEntity> cybermen(ServerLevel level) {
        return level.getEntities(EntityTypeTest.forClass(CyberMondanEntity.class), CyberMondanEntity::isAlive);
    }

    /** Squads, members, and members more than 16 blocks from their leader that could walk back. */
    private static int[] count(ServerLevel level) {
        List<? extends CyberMondanEntity> all = cybermen(level);
        Map<UUID, Integer> sizes = new HashMap<>();
        int strays = 0;
        for (CyberMondanEntity member : all) {
            if (member.getSquad() == null) {
                throw new AssertionError("A CyberMondan spawned without a squad at " + member.blockPosition());
            }
            sizes.merge(member.getSquad(), 1, Integer::sum);
            CyberMondanEntity leader = member.squadLeader();
            boolean canWalk = level.canSpawnEntitiesInChunk(ChunkPos.containing(member.blockPosition()));
            strays += canWalk && !member.isSquadLeader() && (leader == null || leader.distanceTo(member) > 16.0F) ? 1 : 0;
        }
        return new int[]{sizes.size(), all.size(), strays};
    }

    /** Flies in front of the nearest squad on open ground and looks back at it. */
    private static void photographSquad(ClientGameTestContext context, TestSingleplayerContext world) {
        TestServerContext server = world.getServer();
        float[] shot = server.computeOnServer(minecraft -> {
            ServerLevel level = MondasDimensionClientGameTest.mondas(minecraft);
            CyberMondanEntity leader = cybermen(level).stream()
                    .filter(member -> member.isSquadLeader() && member.squadmates().size() >= 3)
                    .min(Comparator.comparingDouble(member -> member.squadmates().stream()
                            .mapToDouble(member::distanceTo).max().orElse(99.0)))
                    .map(CyberMondanEntity.class::cast)
                    .orElseThrow(() -> new AssertionError("No full squad to photograph"));
            Vec3 ahead = Vec3.directionFromRotation(0.0F, leader.yBodyRot + 25.0F);
            Vec3 eye = leader.position().add(ahead.scale(7.0)).add(0.0, 2.0, 0.0);
            return new float[]{(float) eye.x, (float) eye.y, (float) eye.z, leader.yBodyRot + 205.0F};
        });
        server.runCommand("gamemode spectator @a");
        server.runCommand(String.format("execute in dwm:mondas run tp @a %.2f %.2f %.2f %.1f 18", shot[0], shot[1], shot[2], shot[3]));
        context.waitTicks(15);
        ClientGameTestSupport.screenshot(context, "mondas_patrol");
        server.runCommand("gamemode creative @a");
    }
}
