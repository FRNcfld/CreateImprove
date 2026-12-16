package com.molox.createimp.item;

import com.molox.createimp.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 模板令牌在"监测目标是流体"时使用的专属展示物品。
 *
 * <p>【为什么不直接用流体包裹的压缩罐物品】流体包裹对仓储发报机请求界面
 * （{@code StockKeeperRequestScreen}）打了一整套无差别的客户端 Mixin：只要一个
 * 展示条目的物品是它自己的压缩罐物品，就会被当成一次真实的流体库存来处理——
 * 包括角标数字格式化、点击/滚轮直接调整流体请求量。这些判断完全不看物品身上
 * 有没有挂我们自己的模板标记。如果模板令牌继续用那个物品本身，就会被流包这整套
 * 逻辑连带命中，导致仓管界面数值错乱、点击行为失控（上游是通过反编译流包源码
 * 实际确认的）。
 *
 * <p>所以模板令牌改用我们自己注册的这个物品：图标渲染直接复用 Create/Catnip
 * 自带的流体渲染工具（见 {@link TemplateFluidTokenItemRenderer}），效果与流包
 * 压缩罐物品的图标一致（同样贴着流体真实材质 + 染色），但完全不引用流包的类。
 * 真正的监测目标（流包的虚拟压缩罐过滤物）仍然完整保存在
 * {@link TemplateOrderTarget} 里，材料计算、下单等逻辑读那个，不受影响。
 */
public class TemplateFluidTokenItem extends Item {

    public TemplateFluidTokenItem(Properties properties) {
        super(properties);
    }

    public static FluidStack getFluid(ItemStack stack) {
        TemplateFluidContent content = ItemData.getFluidContent(stack);
        return content == null || content.isEmpty() ? FluidStack.EMPTY : content.fluid();
    }

    public static ItemStack create(FluidStack fluid) {
        ItemStack stack = new ItemStack(ModItems.TEMPLATE_FLUID_TOKEN.get());
        ItemData.setFluidContent(stack, new TemplateFluidContent(fluid.copy()));
        return stack;
    }

    /**
     * 自定义图标渲染器的注册入口。
     *
     * <p>【为什么用反射】1.20.1 Forge 只有重写本方法这一条注册途径（1.21 的
     * {@code RegisterClientExtensionsEvent} 在这边不存在），但方法体里一旦**直接**
     * 引用渲染器类，专用服务器在校验本类时就会顺着
     * {@code TemplateFluidTokenItemRenderer → CustomRenderedItemModelRenderer →
     * BlockEntityWithoutLevelRenderer} 这条继承链去加载被 Forge dist cleaner 屏蔽的
     * 原版客户端类，抛 {@code Attempted to load class ... for invalid dist
     * DEDICATED_SERVER} 并导致启动直接失败（已复现）。
     * 改成反射调用客户端专属的 {@code TemplateFluidTokenClientRenderer#create} 之后，
     * 本类常量池里不再出现任何客户端类型，服务器校验通过；客户端照常拿到渲染器。
     * 拿不到时静默退回默认物品图标，不影响任何功能。
     */
    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        try {
            Class<?> hook = Class.forName("com.molox.createimp.client.TemplateFluidTokenClientRenderer");
            Object extensions = hook.getMethod("create", Item.class).invoke(null, this);
            consumer.accept((net.minecraftforge.client.extensions.common.IClientItemExtensions) extensions);
        } catch (Throwable ignored) {
            // 客户端渲染器不可用：退回默认图标
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        if (!fluid.isEmpty()) {
            return fluid.getDisplayName().plainCopy();
        }
        return super.getName(stack);
    }

    /**
     * 高级提示（F3+H）里"由哪个模组提供"这一行，默认会按物品自己的注册命名空间
     * （也就是我们自己的模组）显示。流包自己压缩罐物品的这行是按流体真正所属的
     * 模组显示的（比如水显示 Minecraft）。Forge 为"这个物品其实代表另一个来源"
     * 这种情况专门提供了 {@code getCreatorModId}（官方文档举的例子正是万能桶的子
     * 物品返回流体所属模组），一处覆盖即可对任意界面生效。
     */
    @Nullable
    @Override
    public String getCreatorModId(ItemStack itemStack) {
        FluidStack fluid = getFluid(itemStack);
        if (!fluid.isEmpty()) {
            ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
            if (fluidId != null) {
                return fluidId.getNamespace();
            }
        }
        return super.getCreatorModId(itemStack);
    }
}
