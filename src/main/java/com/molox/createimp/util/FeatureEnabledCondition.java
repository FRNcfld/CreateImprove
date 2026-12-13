package com.molox.createimp.util;

import com.google.gson.JsonObject;
import com.molox.createimp.CreateImp;
import com.molox.createimp.CreateImpConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/**
 * 配方JSON里的{@code conditions}条件：按功能名读取
 * {@link com.molox.createimp.CreateImpConfig.FunctionConfig}对应的开关，
 * 关闭时这个条件在配方加载阶段就判定为false，配方从一开始就不会被收进
 * 配方管理器——JEI、原版工作台、其它模组读取配方管理器的任何功能都会认为
 * 这个配方压根不存在。判断只在配方加载（进入世界/{@code /reload}）时跑一次，
 * 所以开关的改动要重进世界或重启游戏才会体现在配方上。
 */
public record FeatureEnabledCondition(String feature) implements ICondition {

    public static final ResourceLocation ID = new ResourceLocation(CreateImp.MODID, "feature_enabled");

    public static final IConditionSerializer<FeatureEnabledCondition> SERIALIZER =
            new IConditionSerializer<>() {
                @Override
                public void write(JsonObject json, FeatureEnabledCondition value) {
                    json.addProperty("feature", value.feature());
                }

                @Override
                public FeatureEnabledCondition read(JsonObject json) {
                    return new FeatureEnabledCondition(GsonHelper.getAsString(json, "feature"));
                }

                @Override
                public ResourceLocation getID() {
                    return ID;
                }
            };

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        CreateImpConfig.FunctionConfig.ItemToggles config = CreateImp.getConfig().functionConfig.itemToggles;
        return switch (feature) {
            case "andesite_scrap_bucket" -> config.andesiteScrapBucketEnabled;
            case "brass_scrap_bucket" -> config.brassScrapBucketEnabled;
            case "network_manager" -> config.networkManagerEnabled;
            case "labeled_redstone_link" -> config.labeledRedstoneLinkEnabled;
            case "batch_crafting" -> config.batchCraftingEnabled;
            case "template_system" -> config.templateSystemEnabled;
            case "redstone_link_router" -> config.redstoneLinkRouterEnabled;
            default -> true;
        };
    }

    @Override
    public String toString() {
        return "createimp_feature_enabled(\"" + this.feature + "\")";
    }
}
