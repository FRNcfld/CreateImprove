package com.molox.createimp.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** 1.20.1 没有 ServerPlayer#canInteractWithBlock，这里按距离做等价判断。 */
public final class InteractionHelper {

    private InteractionHelper() {
    }

    public static boolean canInteract(ServerPlayer player, BlockPos pos, double distance) {
        return player.distanceToSqr(Vec3.atCenterOf(pos)) <= distance * distance;
    }
}
