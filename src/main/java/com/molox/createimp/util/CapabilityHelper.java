package com.molox.createimp.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;

/**
 * 1.20.1 Forge 没有 Level#getCapability，统一通过方块实体获取能力。
 */
public final class CapabilityHelper {

    private CapabilityHelper() {
    }

    public static <T> T get(Level level, BlockPos pos, Capability<T> capability, Direction side) {
        if (level == null) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return null;
        }
        return be.getCapability(capability, side).resolve().orElse(null);
    }
}
