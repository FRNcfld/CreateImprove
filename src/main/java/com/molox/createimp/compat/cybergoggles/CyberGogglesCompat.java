package com.molox.createimp.compat.cybergoggles;

import com.molox.createimp.compat.extragauges.ExtraGaugesCompat;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.util.List;

/**
 * 赛博护目镜大尺寸动力合成表的可选兼容入口（1.20.1 Forge 官方版）。
 * <p>
 * 赛博护目镜开启 {@code misc.jei.allowLargeCrafting} 时，会让原版工厂仪表
 * 接受机械合成表。若额外仪表已安装，赛博护目镜本身会让位，因此模板仪表也
 * 继续使用额外仪表兼容路径，不同时启用两套逻辑。
 */
public final class CyberGogglesCompat {

    public static final String MOD_ID = "create_cyber_goggles";

    private CyberGogglesCompat() {
    }

    public static boolean isLargeCraftingEnabled() {
        return !ExtraGaugesCompat.isLoaded()
                && ModList.get().isLoaded(MOD_ID)
                && CCG.config.misc.jei.allowLargeCrafting;
    }

    /**
     * 复用赛博护目镜自己的物品列表提示组件，以和原版工厂仪表相同的方式展示
     * 大尺寸配方的完整格位布局。
     */
    public static void addLargeRecipeTooltip(
            List<ItemStack> items, int columns, List<? super MutableComponent> tooltip) {
        CCGLang.of().itemList(items, columns).addTo(tooltip);
    }
}
