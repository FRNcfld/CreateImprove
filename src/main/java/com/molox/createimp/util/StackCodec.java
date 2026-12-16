package com.molox.createimp.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 does not have a built-in {@code ItemStack} codec; serialize stacks through NBT.
 */
public final class StackCodec {

    public static final Codec<ItemStack> CODEC = Codec.PASSTHROUGH.xmap(
            dynamic -> {
                Object value = dynamic.convert(NbtOps.INSTANCE).getValue();
                return value instanceof CompoundTag tag ? ItemStack.of(tag) : ItemStack.EMPTY;
            },
            stack -> new Dynamic<>(NbtOps.INSTANCE, stack.save(new CompoundTag()))
    );

    public static final Codec<ItemStack> OPTIONAL_CODEC = Codec.PASSTHROUGH.xmap(
            dynamic -> {
                Object value = dynamic.convert(NbtOps.INSTANCE).getValue();
                if (!(value instanceof CompoundTag tag) || tag.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                return ItemStack.of(tag);
            },
            stack -> new Dynamic<>(NbtOps.INSTANCE, stack.isEmpty() ? new CompoundTag() : stack.save(new CompoundTag()))
    );

    private StackCodec() {
    }
}
