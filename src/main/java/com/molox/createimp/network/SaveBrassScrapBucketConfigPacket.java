package com.molox.createimp.network;

import com.molox.createimp.CreateImp;
import com.molox.createimp.block.brass_scrap_bucket.BrassScrapBucketBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record SaveBrassScrapBucketConfigPacket(
        BlockPos pos,
        int keepAmount,
        boolean keepInStacks
) implements CustomPacketPayload {

    public static final Type<SaveBrassScrapBucketConfigPacket> TYPE =
            new Type<>(new ResourceLocation(CreateImp.MODID, "save_brass_scrap_bucket_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveBrassScrapBucketConfigPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> {
                        StreamCodecs.BLOCK_POS.encode(buf, packet.pos());
                        ByteBufCodecs.INT.encode(buf, packet.keepAmount());
                        ByteBufCodecs.BOOL.encode(buf, packet.keepInStacks());
                    },
                    buf -> {
                        BlockPos pos = StreamCodecs.BLOCK_POS.decode(buf);
                        int keepAmount = ByteBufCodecs.INT.decode(buf);
                        boolean keepInStacks = ByteBufCodecs.BOOL.decode(buf);
                        return new SaveBrassScrapBucketConfigPacket(pos, keepAmount, keepInStacks);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SaveBrassScrapBucketConfigPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (!(player.level().getBlockEntity(packet.pos()) instanceof BrassScrapBucketBlockEntity be)) return;
            be.keepAmount = packet.keepAmount();
            be.keepInStacks = packet.keepInStacks();
            be.setChanged();
        });
    }
}