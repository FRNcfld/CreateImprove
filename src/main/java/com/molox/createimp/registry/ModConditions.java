package com.molox.createimp.registry;

import com.molox.createimp.util.FeatureEnabledCondition;
import net.minecraftforge.common.crafting.CraftingHelper;

public class ModConditions {

    public static void register() {
        CraftingHelper.register(FeatureEnabledCondition.SERIALIZER);
    }
}
