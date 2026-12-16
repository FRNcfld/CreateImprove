package com.molox.createimp.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.render.FluidRenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/**
 * 流体模板令牌的图标渲染：直接复用 Create 自己的自定义物品渲染框架
 * （{@code CustomRenderedItemModelRenderer}）加 Catnip 自带的通用流体渲染工具
 * （{@code CatnipServices.FLUID_RENDERER}），画一个贴着流体真实材质、带正确染色
 * 的小方块——跟流包自己给压缩罐物品做的图标是同一套技术，但完全走
 * Create/Catnip 的公开基础设施，不引用流包的任何类。
 *
 * <p>数值上（半宽 0.5、深度 0.03125）与流包保持一致，视觉大小一致。
 *
 * <p>移植说明：1.20.1 catnip 的 {@code FLUID_RENDERER} 字段类型是
 * {@code FluidRenderHelper<?>}，泛型通配符无法直接传 {@code FluidStack}，这里
 * 按惯例转型成 {@code FluidRenderHelper<FluidStack>}。
 */
public class TemplateFluidTokenItemRenderer extends CustomRenderedItemModelRenderer {

    private static final float HALF_SIZE = 0.5f;
    private static final float DEPTH = 0.03125f;

    @Override
    @SuppressWarnings("unchecked")
    protected void render(ItemStack stack, CustomRenderedItemModel model, PartialItemModelRenderer renderer,
                          ItemDisplayContext displayContext, PoseStack ms, MultiBufferSource buffer,
                          int light, int overlay) {
        FluidStack fluid = TemplateFluidTokenItem.getFluid(stack);
        if (fluid.isEmpty()) {
            renderer.render(model.getOriginalModel(), light);
            return;
        }
        FluidRenderHelper<FluidStack> helper =
                (FluidRenderHelper<FluidStack>) CatnipServices.FLUID_RENDERER;
        helper.renderFluidBox(fluid,
                -HALF_SIZE, -HALF_SIZE, -DEPTH, HALF_SIZE, HALF_SIZE, 0.0f,
                buffer, ms, light, true, false);
    }
}
