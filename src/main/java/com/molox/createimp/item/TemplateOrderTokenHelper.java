package com.molox.createimp.item;

import com.molox.createimp.compat.fluidlogistics.FluidLogisticsCompat;
import com.molox.createimp.compat.fluidlogistics.TemplateFluidDisplayHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public final class TemplateOrderTokenHelper {

    private TemplateOrderTokenHelper() {
    }

    public static boolean isToken(ItemStack stack) {
        return ItemData.getTemplateTarget(stack) != null;
    }

    @Nullable
    public static TemplateOrderTarget getTarget(ItemStack stack) {
        return ItemData.getTemplateTarget(stack);
    }

    /**
     * 直接复制监测目标的展示物本身；{@link TemplateOrderTarget}（包含真正的
     * 监测目标）完整保留在数据组件里。
     */
    public static ItemStack of(TemplateOrderTarget target) {
        ItemStack display = target.display();
        ItemStack stack;
        if (FluidLogisticsCompat.isLoaded() && TemplateFluidDisplayHelper.isVirtualFluidDisplay(display)) {
            // 监测目标是流包的虚拟流体过滤物：令牌改用我们自己的 TemplateFluidTokenItem
            // 承载同一份流体信息，避免被流包那整套仓管界面 Mixin 连带命中。
            FluidStack fluid = TemplateFluidDisplayHelper.getFluid(display);
            stack = TemplateFluidTokenItem.create(fluid);
        } else {
            // 其余情况（监测目标是普通物品）行为不变：显式拷贝展品本身及其 NBT，
            // 绝不能就地修改目标快照里的 ItemStack。
            CompoundTag tag = display.hasTag() ? display.getTag().copy() : new CompoundTag();
            stack = new ItemStack(display.getItem(), 1);
            stack.setTag(tag);
        }
        Component baseName = stack.getHoverName();
        stack.setHoverName(Component.translatable("createimp.item.template_order_token.name", baseName));
        ItemData.setTemplateTarget(stack, target);
        return stack;
    }
}