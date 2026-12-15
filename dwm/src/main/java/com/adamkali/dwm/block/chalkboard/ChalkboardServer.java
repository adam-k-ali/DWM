package com.adamkali.dwm.block.chalkboard;

import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaChalkboardEaselBlock;
import com.adamkali.dwm.block.entities.ChalkboardBlockEntity;
import com.adamkali.dwm.network.CloseChalkboardC2SPayload;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import com.adamkali.dwm.network.SaveChalkboardC2SPayload;
import java.util.ArrayList;
import java.util.List;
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
 * Server half of the chalkboard screen: opens a wall of joined boards for one writer, validates and stores a save,
 * and releases the locks. Every decision comes from {@link ChalkboardSaveRules}; this class only gathers the facts.
 */
public final class ChalkboardServer {
    public static final String BUSY_KEY = "dwm.chalkboard.busy";

    private ChalkboardServer() {
    }

    /**
     * Opens the wall around the board at {@code pos} for {@code player} if they may build and nobody else is writing
     * on any board of it. Locks every board of the wall.
     */
    public static boolean tryOpen(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (boardAt(level, pos) == null) {
            return false;
        }
        ChalkboardWall.Layout layout = layoutAt(level, pos);
        List<ChalkboardBlockEntity> boards = boardsOf(level, layout);
        if (boards == null) {
            return false;
        }
        long now = level.getGameTime();
        for (ChalkboardBlockEntity board : boards) {
            if (!ChalkboardSaveRules.mayHold(board.lock(), player.getUUID(), now, distanceSqr(player, board.getBlockPos()), player.mayBuild())) {
                player.sendOverlayMessage(Component.translatable(BUSY_KEY));
                return false;
            }
        }
        List<byte[]> canvases = new ArrayList<>(boards.size());
        for (ChalkboardBlockEntity board : boards) {
            board.acquireLock(player.getUUID(), now);
            canvases.add(board.canvas());
        }
        ServerPlayNetworking.send(player, new OpenChalkboardScreen(pos, layout.columns(), layout.rows(), canvases));
        return true;
    }

    public static ChalkboardSaveRules.Verdict handleSave(@Nullable ServerPlayer player, SaveChalkboardC2SPayload payload) {
        if (player == null || !(player.level() instanceof ServerLevel level)) {
            return ChalkboardSaveRules.Verdict.NOT_A_CHALKBOARD;
        }
        ChalkboardBlockEntity clicked = boardAt(level, payload.pos());
        ChalkboardWall.Layout layout = clicked == null ? null : layoutAt(level, payload.pos());
        List<ChalkboardBlockEntity> boards = layout == null ? null : boardsOf(level, layout);
        boolean wallMatches = boards != null && layout.columns() == payload.columns() && layout.rows() == payload.rows();
        long now = level.getGameTime();
        boolean reachable = wallMatches;
        boolean holdsAll = wallMatches;
        if (wallMatches) {
            for (ChalkboardBlockEntity board : boards) {
                reachable &= player.isWithinBlockInteractionRange(board.getBlockPos(), 1.0);
                holdsAll &= holdsLock(board, player, now);
            }
        }
        ChalkboardSaveRules.Verdict verdict = ChalkboardSaveRules.check(new ChalkboardSaveRules.Request(
                payload.canvases(),
                clicked != null,
                wallMatches,
                reachable,
                holdsAll,
                now,
                clicked == null ? Long.MIN_VALUE / 2 : clicked.lastSaveTick(player.getUUID())));
        if (verdict != ChalkboardSaveRules.Verdict.OK) {
            return verdict;
        }
        for (int i = 0; i < boards.size(); i++) {
            boards.get(i).setCanvas(payload.canvases().get(i));
            boards.get(i).recordSave(player.getUUID(), now);
        }
        return verdict;
    }

    /** Releases the player's lock on every board of the wall around {@code payload.pos()}. */
    public static void handleClose(@Nullable ServerPlayer player, CloseChalkboardC2SPayload payload) {
        if (player != null && player.level() instanceof ServerLevel level && boardAt(level, payload.pos()) != null) {
            List<ChalkboardBlockEntity> boards = boardsOf(level, layoutAt(level, payload.pos()));
            if (boards != null) {
                boards.forEach(board -> board.releaseLock(player.getUUID()));
            }
        }
    }

    /**
     * The wall around the board at {@code pos}: the largest filled rectangle of same-facing wall boards that contains
     * it and fits {@link ChalkboardWall#MAX_COLUMNS} x {@link ChalkboardWall#MAX_ROWS}. Anything that does not join
     * (an easel, a floor board) is a wall of one.
     */
    public static ChalkboardWall.Layout layoutAt(ServerLevel level, BlockPos pos) {
        BlockState here = level.getBlockState(pos);
        if (!(here.getBlock() instanceof ToyotaChalkboardBlock)) {
            return ChalkboardWall.Layout.single(pos);
        }
        Direction facing = here.getValue(ToyotaChalkboardBlock.FACING);
        Direction across = facing.getClockWise();
        ChalkboardWall.Rect rect = ChalkboardWall.find((column, row) -> {
            BlockState other = level.getBlockState(pos.relative(across, column).relative(Direction.DOWN, row));
            return other.getBlock() instanceof ToyotaChalkboardBlock && other.getValue(ToyotaChalkboardBlock.FACING) == facing;
        });
        return ChalkboardWall.Layout.of(pos, facing, rect);
    }

    /** The board entities of {@code layout} in wall order, or {@code null} when any of them is missing. */
    private static @Nullable List<ChalkboardBlockEntity> boardsOf(ServerLevel level, ChalkboardWall.Layout layout) {
        List<ChalkboardBlockEntity> boards = new ArrayList<>(layout.size());
        for (BlockPos at : layout.positions()) {
            ChalkboardBlockEntity board = boardAt(level, at);
            if (board == null) {
                return null;
            }
            boards.add(board);
        }
        return boards;
    }

    private static boolean holdsLock(ChalkboardBlockEntity board, ServerPlayer player, long now) {
        ChalkboardSaveRules.Lock lock = board.lock();
        return lock != null
                && lock.owner().equals(player.getUUID())
                && ChalkboardSaveRules.isActive(lock, now, distanceSqr(player, board.getBlockPos()));
    }

    private static double distanceSqr(ServerPlayer player, BlockPos pos) {
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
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
