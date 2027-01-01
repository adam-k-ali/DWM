package com.adamkali.dwm.block;

import com.adamkali.dwm.block.FirstDoctorConsoleControls.InteractionPose;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Where one console model's controls sit in the world. A console block exposes its layout through
 * {@link AbstractConsoleBlock#controls()}, so shared code (interaction entities, broken-circuit smoke, debug
 * drawing) never names a specific console's geometry.
 */
public interface ConsoleControlLayout {
    /** World-space interaction pose of {@code target} on a console at {@code pos}, or {@code null} for none. */
    @Nullable InteractionPose interactionPose(LookTarget target, BlockPos pos, Direction facing);

    /** World-space box of {@code target} on a console at {@code pos}. */
    AABB worldBoxForTarget(LookTarget target, BlockPos pos, Direction facing);
}
