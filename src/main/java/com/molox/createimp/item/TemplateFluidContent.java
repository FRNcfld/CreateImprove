package com.molox.createimp.item;

import com.molox.createimp.util.CodecUtils;
import com.molox.createimp.util.FluidStacks;
import com.mojang.serialization.Codec;
import net.minecraftforge.fluids.FluidStack;

import java.util.Objects;

/**
 * 流体模板令牌携带的流体信息包装。
 * <p>
 * 数据组件（1.21）要求值类型自身实现 equals/hashCode 且不可变；1.20.1 没有
 * 数据组件，这个值直接编解码进物品 NBT（见 {@link ItemData}）。
 */
public record TemplateFluidContent(FluidStack fluid) {

    public static final Codec<TemplateFluidContent> CODEC =
            CodecUtils.OPTIONAL_FLUID_STACK.xmap(TemplateFluidContent::new, TemplateFluidContent::fluid);

    public static TemplateFluidContent empty() {
        return new TemplateFluidContent(FluidStack.EMPTY);
    }

    public boolean isEmpty() {
        return this.fluid.isEmpty();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TemplateFluidContent other)) {
            return false;
        }
        if (this.fluid.isEmpty() || other.fluid.isEmpty()) {
            return this.fluid.isEmpty() == other.fluid.isEmpty();
        }
        return FluidStacks.isSameFluidSameComponents(this.fluid, other.fluid)
                && this.fluid.getAmount() == other.fluid.getAmount();
    }

    @Override
    public int hashCode() {
        if (this.fluid.isEmpty()) {
            return 0;
        }
        return Objects.hash(this.fluid.getFluid(), this.fluid.getTag(), this.fluid.getAmount());
    }
}
