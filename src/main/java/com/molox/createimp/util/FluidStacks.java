package com.molox.createimp.util;

import net.minecraftforge.fluids.FluidStack;

import java.util.Objects;

/**
 * 1.20.1 缺失的 {@link FluidStack} 便捷方法补充。
 *
 * <p>这两个方法都是 1.20.5+ 才出现的 API，上游代码直接使用了它们：
 * <ul>
 *   <li>{@code copyWithAmount(int)} —— 复制一份流体堆并改数量；</li>
 *   <li>{@code isSameFluidSameComponents(a, b)} —— 流体相同<em>且</em> NBT 组件也相同。</li>
 * </ul>
 *
 * <p>1.20.1 只有 {@code copy()} + {@code setAmount()}，以及只比较流体本身的
 * {@code isSameFluid}；"组件也相同"要自己再叠一层 {@code areFluidStackTagsEqual}。
 */
public final class FluidStacks {

    private FluidStacks() {
    }

    /** 等价于 1.20.5+ 的 {@code FluidStack#copyWithAmount}：复制并改数量，原栈不动。 */
    public static FluidStack withAmount(FluidStack stack, int amount) {
        FluidStack copy = stack.copy();
        copy.setAmount(amount);
        return copy;
    }

    /** 等价于 1.20.5+ 的 {@code FluidStack#isSameFluidSameComponents}。 */
    public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
        return first.getFluid() == second.getFluid()
                && Objects.equals(first.getTag(), second.getTag());
    }
}
