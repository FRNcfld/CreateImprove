package com.molox.createimp.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * 替代 1.21 版 Catnip 的 CatnipCodecUtils / CatnipCodecs（1.20.1 的 Catnip
 * 不包含这两个类），负责在 NBT Tag 与 DFU Codec 之间转换。
 */
public final class CodecUtils {

    private CodecUtils() {
    }

    public static <T> Optional<Tag> encode(Codec<T> codec, HolderLookup.Provider registries, T value) {
        return codec.encodeStart(registryOps(registries), value).result();
    }

    public static <T> Optional<T> decode(Codec<T> codec, HolderLookup.Provider registries, Tag tag) {
        if (tag == null) {
            return Optional.empty();
        }
        return codec.parse(registryOps(registries), tag).result();
    }

    public static <E> Codec<Set<E>> set(Codec<E> codec) {
        return codec.listOf().xmap(LinkedHashSet::new, ArrayList::new);
    }

    private static <T> DynamicOps<Tag> registryOps(HolderLookup.Provider registries) {
        // 本模组所有 Codec 只编码基础数据类型与物品 NBT（StackCodec 直接走 NBT 透传），
        // 不依赖注册表查询，直接使用 NbtOps 即可。
        return (DynamicOps<Tag>) NbtOps.INSTANCE;
    }
}
