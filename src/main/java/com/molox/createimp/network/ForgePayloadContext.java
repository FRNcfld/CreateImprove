package com.molox.createimp.network;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

final class ForgePayloadContext implements IPayloadContext {

    private final NetworkEvent.Context context;

    ForgePayloadContext(NetworkEvent.Context context) {
        this.context = context;
    }

    @Override
    public void enqueueWork(Runnable task) {
        context.enqueueWork(task);
    }

    @Override
    public Player player() {
        return context.getSender();
    }

    @Override
    public void reply(Object payload) {
        NetworkHandler.reply(payload, context);
    }
}
