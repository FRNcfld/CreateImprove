package com.molox.createimp.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * 1.20.1 兼容的常用 ByteBuf 编解码器集合，替代 1.21 的
 * {@code net.minecraft.network.codec.ByteBufCodecs}。
 */
public final class ByteBufCodecs {

    public static final StreamCodec<RegistryFriendlyByteBuf, Boolean> BOOL =
            StreamCodec.of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);

    public static final StreamCodec<RegistryFriendlyByteBuf, Integer> INT =
            StreamCodec.of(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);

    public static final StreamCodec<RegistryFriendlyByteBuf, Integer> VAR_INT =
            StreamCodec.of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);

    public static final StreamCodec<RegistryFriendlyByteBuf, String> STRING_UTF8 =
            StreamCodec.of(FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf);

    public static final StreamCodec<RegistryFriendlyByteBuf, CompoundTag> COMPOUND_TAG =
            StreamCodec.of(FriendlyByteBuf::writeNbt, FriendlyByteBuf::readNbt);

    private ByteBufCodecs() {
    }

    public static <V> StreamCodec.CodecOperation<V, List<V>> list() {
        return new StreamCodec.CodecOperation<>() {
            @Override
            public <B> StreamCodec<B, List<V>> apply(StreamCodec<B, V> codec) {
                return StreamCodec.of((buf, list) -> {
                    buf.writeVarInt(list.size());
                    for (V value : list) {
                        codec.encode(buf, value);
                    }
                }, buf -> {
                    int size = buf.readVarInt();
                    if (size < 0 || size > 1_000_000) {
                        throw new IllegalArgumentException("Invalid list size: " + size);
                    }
                    List<V> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        list.add(codec.decode(buf));
                    }
                    return list;
                });
            }
        };
    }

    public static <B, K, V> StreamCodec<B, Map<K, V>> map(
            IntFunction<Map<K, V>> factory,
            StreamCodec<?, K> keyCodec,
            StreamCodec<?, V> valueCodec) {
        return StreamCodec.of((buf, map) -> {
            buf.writeVarInt(map.size());
            for (Map.Entry<K, V> entry : map.entrySet()) {
                keyCodec.encode(buf, entry.getKey());
                valueCodec.encode(buf, entry.getValue());
            }
        }, buf -> {
            int size = buf.readVarInt();
            if (size < 0 || size > 1_000_000) {
                throw new IllegalArgumentException("Invalid map size: " + size);
            }
            Map<K, V> map = factory.apply(size);
            for (int i = 0; i < size; i++) {
                K key = keyCodec.decode(buf);
                V value = valueCodec.decode(buf);
                map.put(key, value);
            }
            return map;
        });
    }
}
