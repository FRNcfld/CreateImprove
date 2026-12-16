package com.molox.createimp.network;

import net.minecraftforge.network.NetworkDirection;

/**
 * 与 1.21 NeoForge PayloadRegistrar 用法一致的注册器封装。
 */
public final class PayloadRegistrar {

    public PayloadRegistrar(String channelName) {
        NetworkHandler.init(channelName);
    }

    public <T> void playToServer(Class<T> type, StreamCodec<?, T> codec, IPayloadHandler<T> handler) {
        NetworkHandler.register(type, codec, handler, NetworkDirection.PLAY_TO_SERVER);
    }

    public <T> void playToClient(Class<T> type, StreamCodec<?, T> codec, IPayloadHandler<T> handler) {
        NetworkHandler.register(type, codec, handler, NetworkDirection.PLAY_TO_CLIENT);
    }
}
