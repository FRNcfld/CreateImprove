package com.molox.createimp.network;

import com.molox.createimp.CreateImp;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/**
 * 1.20.1 Forge SimpleChannel 网络通道，承接从 1.21 NeoForge payload 体系
 * 移植过来的全部自定义数据包。
 */
public final class NetworkHandler {

    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;
    private static int nextMessageId;

    private NetworkHandler() {
    }

    public static synchronized void init(String modId) {
        if (channel != null) {
            return;
        }
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(modId, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );
    }

    public static <T> void register(Class<T> type, StreamCodec<?, T> codec, IPayloadHandler<T> handler,
                                    NetworkDirection direction) {
        if (channel == null) {
            init(CreateImp.MODID);
        }
        channel.messageBuilder(type, nextMessageId++, direction)
                .encoder((message, buf) -> codec.encode(buf, message))
                .decoder(codec::decode)
                .consumerMainThread((message, contextSupplier) -> {
                    NetworkEvent.Context forgeContext = contextSupplier.get();
                    handler.handle(message, new ForgePayloadContext(forgeContext));
                    forgeContext.setPacketHandled(true);
                })
                .add();
    }

    public static SimpleChannel channel() {
        return channel;
    }

    static void sendToServer(Object message) {
        channel.sendToServer(message);
    }

    static void send(net.minecraftforge.network.PacketDistributor.PacketTarget target, Object message) {
        channel.send(target, message);
    }

    static void reply(Object message, NetworkEvent.Context context) {
        channel.reply(message, context);
    }
}
