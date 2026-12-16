package com.molox.createimp.network;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * 1.20.1 下原版/Create 没有提供 STREAM_CODEC 常量的常用类型编解码器。
 */
public final class StreamCodecs {

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockPos> BLOCK_POS =
            StreamCodec.of(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> ITEM_STACK =
            StreamCodec.of(FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem);

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_ITEM_STACK =
            ITEM_STACK;

    public static final StreamCodec<RegistryFriendlyByteBuf, UUID> UUID =
            StreamCodec.of(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);

    public static final StreamCodec<RegistryFriendlyByteBuf, BigItemStack> BIG_ITEM_STACK =
            StreamCodec.of((buf, stack) -> stack.send(buf), BigItemStack::receive);

    public static final StreamCodec<RegistryFriendlyByteBuf, FactoryPanelPosition> FACTORY_PANEL_POSITION =
            StreamCodec.of((buf, pos) -> pos.send(buf), FactoryPanelPosition::receive);

    private StreamCodecs() {
    }

    public static <B, T> StreamCodec<B, T> nullable(StreamCodec<?, T> codec) {
        return StreamCodec.of((buf, value) -> {
            buf.writeBoolean(value != null);
            if (value != null) {
                codec.encode(buf, value);
            }
        }, buf -> buf.readBoolean() ? codec.decode(buf) : null);
    }

    public static <E extends Enum<E>> StreamCodec<RegistryFriendlyByteBuf, E> enumCodec(Class<E> enumClass) {
        E[] constants = enumClass.getEnumConstants();
        return StreamCodec.of((buf, value) -> buf.writeVarInt(value.ordinal()), buf -> {
            int ordinal = buf.readVarInt();
            if (ordinal < 0 || ordinal >= constants.length) {
                throw new IllegalArgumentException("Invalid " + enumClass.getSimpleName() + " ordinal: " + ordinal);
            }
            return constants[ordinal];
        });
    }
}
