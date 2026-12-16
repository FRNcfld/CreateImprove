package com.molox.createimp.network;

/**
 * 1.20.1 只有 {@link net.minecraft.network.FriendlyByteBuf}，没有注册表感知的
 * 包装类型。这里保留同名类型仅作为移植代码中 StreamCodec 的泛型标记，
 * 实际编解码全部通过 FriendlyByteBuf 完成。
 */
public final class RegistryFriendlyByteBuf {

    private RegistryFriendlyByteBuf() {
    }
}
