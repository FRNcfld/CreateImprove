package com.molox.createimp.network;
import com.molox.createimp.item.ItemData;

import com.molox.createimp.CreateImp;
import com.molox.createimp.item.NetworkSelectedState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public record SetNetworkSelectionPacket(
        InteractionHand hand,
        String labelName,
        UUID networkId
) implements CustomPacketPayload {

    public static final Type<SetNetworkSelectionPacket> TYPE =
            new Type<>(new ResourceLocation(CreateImp.MODID, "set_network_selection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetNetworkSelectionPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBoolean(pkt.hand() == InteractionHand.MAIN_HAND);
                        ByteBufCodecs.STRING_UTF8.encode(buf, pkt.labelName());
                        buf.writeUUID(pkt.networkId());
                    },
                    buf -> new SetNetworkSelectionPacket(
                            buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
                            ByteBufCodecs.STRING_UTF8.decode(buf),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetNetworkSelectionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            ItemStack stack = player.getItemInHand(packet.hand());
            ItemData.setSelectedState(stack, new NetworkSelectedState(packet.labelName(), packet.networkId()));
        });
    }
}