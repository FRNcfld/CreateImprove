package com.molox.createimp.network;

import net.minecraft.world.entity.player.Player;

/**
 * 数据包处理上下文（对应 NeoForge 1.21 的 IPayloadContext）。
 */
public interface IPayloadContext {

    void enqueueWork(Runnable task);

    Player player();

    void reply(Object payload);
}
