package com.molox.createimp.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * 替代 1.21 版 Catnip 的 CatnipCodecUtils / CatnipCodecs（1.20.1 的 Catnip
 * 不包含这两个类），负责在 NBT Tag 与 DFU Codec 之间转换。
 */
public final class CodecUtils {

    /** 等价于 1.20.5+ 的 FluidStack.OPTIONAL_CODEC：空流体栈编码为空值，解码还原为 EMPTY。 */
    public static final Codec<FluidStack> OPTIONAL_FLUID_STACK =
            Codec.either(FluidStack.CODEC, Codec.unit(FluidStack.EMPTY))
                    .xmap(either -> either.map(stack -> stack, stack -> stack), Either::left);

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
