package com.molox.createimp.network;
import com.molox.createimp.item.ItemData;

import com.molox.createimp.CreateImp;
import com.molox.createimp.item.NetworkLabel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SaveNetworkManagerDataPacket(
        InteractionHand hand,
        List<NetworkLabel> labels,
        boolean reopenMainMenu
) implements CustomPacketPayload {

    public static final Type<SaveNetworkManagerDataPacket> TYPE =
            new Type<>(new ResourceLocation(CreateImp.MODID, "save_network_manager_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveNetworkManagerDataPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        ByteBufCodecs.BOOL.encode(buf, pkt.hand() == InteractionHand.MAIN_HAND);
                        NetworkLabel.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, pkt.labels());
                        buf.writeBoolean(pkt.reopenMainMenu());
                    },
                    buf -> {
                        InteractionHand hand = buf.readBoolean()
                                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                        List<NetworkLabel> labels =
                                NetworkLabel.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
                        boolean reopen = buf.readBoolean();
                        return new SaveNetworkManagerDataPacket(hand, labels, reopen);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SaveNetworkManagerDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            ItemStack stack = player.getItemInHand(packet.hand());
            ItemData.setLabels(stack, packet.labels());
            if (packet.reopenMainMenu()) {
                NetworkDistributor.sendToPlayer(player,
                        new OpenNetworkManagerGuiPacket(packet.hand(), packet.labels()));
            }
        });
    }
}