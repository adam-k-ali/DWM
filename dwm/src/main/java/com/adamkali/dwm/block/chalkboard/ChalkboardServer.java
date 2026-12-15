package com.adamkali.dwm.block.chalkboard;

import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaChalkboardEaselBlock;
import com.adamkali.dwm.block.entities.ChalkboardBlockEntity;
import com.adamkali.dwm.network.CloseChalkboardC2SPayload;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import com.adamkali.dwm.network.SaveChalkboardC2SPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Server half of the chalkboard screen: opens a board for one writer, validates and stores a save, and releases
 * the lock. Every decision comes from {@link ChalkboardSaveRules}; this class only gathers the facts.
 */
public final class ChalkboardServer {
    public static final String BUSY_KEY = "dwm.chalkboard.busy";

    private ChalkboardServer() {
    }

    /** Opens the board at {@code pos} for {@code player} if they may build and nobody else is writing. */
    public static boolean tryOpen(ServerPlayer player, ServerLevel level, BlockPos pos) {
        ChalkboardBlockEntity board = boardAt(level, pos);
        if (board == null) {
            return false;
        }
        long now = level.getGameTime();
        if (!ChalkboardSaveRules.mayHold(board.lock(), player.getUUID(), now, distanceSqr(player, board.getBlockPos(), board.lock()), player.mayBuild())) {
            player.sendOverlayMessage(Component.translatable(BUSY_KEY));
            return false;
        }
        board.acquireLock(player.getUUID(), now);
        ServerPlayNetworking.send(player, new OpenChalkboardScreen(pos, board.canvas(), board.revision()));
        return true;
    }

    public static ChalkboardSaveRules.Verdict handleSave(@Nullable ServerPlayer player, SaveChalkboardC2SPayload payload) {
        if (player == null || !(player.level() instanceof ServerLevel level)) {
            return ChalkboardSaveRules.Verdict.NOT_A_CHALKBOARD;
        }
        ChalkboardBlockEntity board = boardAt(level, payload.pos());
        long now = level.getGameTime();
        Optional<ChalkboardSaveRules.NextBoard> next = payload.next().map(nextPos -> describeNext(level, board, nextPos));
        ChalkboardSaveRules.Verdict verdict = ChalkboardSaveRules.check(new ChalkboardSaveRules.Request(
                payload.canvas(),
                board != null,
                board != null && player.isWithinBlockInteractionRange(payload.pos(), 1.0),
                board != null && holdsLock(board, player, now),
                now,
                board == null ? Long.MIN_VALUE / 2 : board.lastSaveTick(player.getUUID()),
                next));
        if (verdict != ChalkboardSaveRules.Verdict.OK) {
            return verdict;
        }
        board.setCanvas(payload.canvas());
        board.recordSave(player.getUUID(), now);
        if (payload.next().isPresent()) {
            board.releaseLock(player.getUUID());
            tryOpen(player, level, payload.next().get());
        }
        return verdict;
    }

    public static void handleClose(@Nullable ServerPlayer player, CloseChalkboardC2SPayload payload) {
        if (player != null && player.level() instanceof ServerLevel level) {
            ChalkboardBlockEntity board = boardAt(level, payload.pos());
            if (board != null) {
                board.releaseLock(player.getUUID());
            }
        }
    }

    private static boolean holdsLock(ChalkboardBlockEntity board, ServerPlayer player, long now) {
        ChalkboardSaveRules.Lock lock = board.lock();
        return lock != null
                && lock.owner().equals(player.getUUID())
                && ChalkboardSaveRules.isActive(lock, now, distanceSqr(player, board.getBlockPos(), lock));
    }

    private static double distanceSqr(ServerPlayer player, BlockPos pos, ChalkboardSaveRules.@Nullable Lock lock) {
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    private static ChalkboardSaveRules.NextBoard describeNext(ServerLevel level, @Nullable ChalkboardBlockEntity board, BlockPos nextPos) {
        ChalkboardBlockEntity other = boardAt(level, nextPos);
        if (board == null || other == null) {
            return new ChalkboardSaveRules.NextBoard(other != null, false, false);
        }
        BlockState a = board.getBlockState();
        BlockState b = other.getBlockState();
        boolean wall = a.getBlock() instanceof ToyotaChalkboardBlock && b.getBlock() instanceof ToyotaChalkboardBlock;
        Direction facing = wall ? a.getValue(ToyotaChalkboardBlock.FACING) : Direction.NORTH;
        return new ChalkboardSaveRules.NextBoard(
                true,
                wall && ChalkboardBoards.adjacentOnWall(facing, board.getBlockPos(), nextPos),
                wall && facing == b.getValue(ToyotaChalkboardBlock.FACING));
    }

    /** The board entity at {@code pos}; an easel keeps it on its lower half only. */
    public static @Nullable ChalkboardBlockEntity boardAt(ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof ChalkboardBlockEntity board ? board : null;
    }

    /** Position of the block entity for a use on {@code pos}: the lower half for an easel. */
    public static BlockPos boardPos(BlockState state, BlockPos pos) {
        return state.getBlock() instanceof ToyotaChalkboardEaselBlock ? ToyotaChalkboardEaselBlock.lowerPos(state, pos) : pos;
    }
}
