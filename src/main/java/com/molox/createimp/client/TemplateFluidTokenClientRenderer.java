package com.molox.createimp.client;

import com.molox.createimp.item.TemplateFluidTokenItemRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;

/**
 * 纯客户端类：为流体模板令牌构造自定义图标渲染器（真实流体材质 + 染色，见
 * {@link TemplateFluidTokenItemRenderer}）。
 *
 * <p>【为什么要有这个中间层】1.20.1 Forge 只有重写
 * {@code Item#initializeClient} 这一条注册途径，而方法体里一旦直接引用渲染器类，
 * 专用服务器在**校验物品类**时就会顺着
 * {@code TemplateFluidTokenItemRenderer → CustomRenderedItemModelRenderer →
 * BlockEntityWithoutLevelRenderer} 这条继承链去加载被 Forge dist cleaner 屏蔽的
 * 原版客户端类，直接抛 {@code Attempted to load class ... for invalid dist
 * DEDICATED_SERVER} 并让启动失败（已复现）。所以物品类那边改成反射调用本类的
 * {@link #create(Item)}：物品类的常量池里不再出现任何客户端类型，服务器校验轻松
 * 通过，客户端则照常拿到渲染器。
 */
public final class TemplateFluidTokenClientRenderer {

    private TemplateFluidTokenClientRenderer() {
    }

    public static IClientItemExtensions create(Item item) {
        return SimpleCustomRenderer.create(item, new TemplateFluidTokenItemRenderer());
    }

    /**
     * 在仓管界面用流包自己的像素字体格式绘制一个流体数量角标（mB/B/KB），直接
     * 复用流包自己给工厂仪表用的同一个渲染方法，保证格式、字体、颜色跟流包一致。
     *
     * <p>放在这个纯客户端类里而不是通用的 {@code TemplateFluidDisplayHelper}：
     * 该方法签名引用 {@code GuiGraphics}、方法体引用流包的客户端渲染器类，放在
     * 通用类里会让专用服务器加载通用类时牵连到客户端类。
     */
    public static void renderFluidAmountBadge(net.minecraft.client.gui.GuiGraphics graphics, int amount) {
        com.yision.fluidlogistics.render.FluidSlotAmountRenderer.renderInStockKeeper(graphics, amount);
    }
}
