package com.molox.createimp.network;

import com.molox.createimp.CreateImp;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record WorkWarehouseActivateEffectPacket(
        BlockPos pos
) implements CustomPacketPayload {

    public static final Type<WorkWarehouseActivateEffectPacket> TYPE =
            new Type<>(new ResourceLocation(CreateImp.MODID, "work_warehouse_activate_effect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkWarehouseActivateEffectPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeBlockPos(pkt.pos()),
                    buf -> new WorkWarehouseActivateEffectPacket(buf.readBlockPos())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}