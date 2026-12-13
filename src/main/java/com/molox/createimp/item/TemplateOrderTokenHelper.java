package com.molox.createimp.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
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
        ItemStack stack = target.display().copyWithCount(1);
        Component baseName = stack.getHoverName();
        stack.setHoverName(Component.translatable("createimp.item.template_order_token.name", baseName));
        ItemData.setTemplateTarget(stack, target);
        return stack;
    }
}