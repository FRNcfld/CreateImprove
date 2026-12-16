package com.molox.createimp.network;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

/**
 * 网络包发送入口，保持与 1.21 NeoForge PacketDistributor 相同的调用风格。
 */
public final class NetworkDistributor {

    private NetworkDistributor() {
    }

    public static void sendToServer(Object packet) {
        NetworkHandler.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        NetworkHandler.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToPlayersNear(ServerLevel level, ServerPlayer excluded,
                                         double x, double y, double z, double radius, Object packet) {
        PacketDistributor.TargetPoint targetPoint =
                new PacketDistributor.TargetPoint(excluded, x, y, z, radius, level.dimension());
        NetworkHandler.send(PacketDistributor.NEAR.with(() -> targetPoint), packet);
    }
}
