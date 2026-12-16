package com.molox.createimp.network;

import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.1 兼容的数据包标记接口（对应 NeoForge 1.21 的 CustomPacketPayload）。
 */
public interface CustomPacketPayload {

    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}
