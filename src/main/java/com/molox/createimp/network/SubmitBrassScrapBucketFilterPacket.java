package com.molox.createimp.network;

import com.molox.createimp.CreateImp;
import com.molox.createimp.screen.BrassScrapBucketMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record SubmitBrassScrapBucketFilterPacket(
        BlockPos pos,
        ItemStack item
) implements CustomPacketPayload {

    public static final Type<SubmitBrassScrapBucketFilterPacket> TYPE =
            new Type<>(new ResourceLocation(CreateImp.MODID, "submit_brass_scrap_bucket_filter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SubmitBrassScrapBucketFilterPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> {
                        StreamCodecs.BLOCK_POS.encode(buf, packet.pos());
                        StreamCodecs.OPTIONAL_ITEM_STACK.encode(buf, packet.item());
                    },
                    buf -> {
                        BlockPos pos = StreamCodecs.BLOCK_POS.decode(buf);
                        ItemStack item = StreamCodecs.OPTIONAL_ITEM_STACK.decode(buf);
                        return new SubmitBrassScrapBucketFilterPacket(pos, item);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SubmitBrassScrapBucketFilterPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (!(player.containerMenu instanceof BrassScrapBucketMenu menu)) return;
            if (!menu.pos.equals(packet.pos())) return;
            menu.submitGhostFilterItem(packet.item(), player);
        });
    }
}