package com.molox.createimp.registry;

import com.molox.createimp.CreateImp;
import com.molox.createimp.screen.BrassScrapBucketMenu;
import com.molox.createimp.screen.NetworkManagerLabelEditMenu;
import com.molox.createimp.screen.NetworkManagerLabelEditorMenu;
import com.molox.createimp.screen.RedstoneLinkRouterSetItemMenu;
import com.molox.createimp.screen.TemplatePanelSetItemMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, CreateImp.MODID);

    public static final RegistryObject<MenuType<NetworkManagerLabelEditorMenu>> NETWORK_MANAGER_LABEL_EDITOR =
            MENU_TYPES.register("network_manager_label_editor",
                    () -> IForgeMenuType.create(NetworkManagerLabelEditorMenu::new));

    public static final RegistryObject<MenuType<NetworkManagerLabelEditMenu>> NETWORK_MANAGER_LABEL_EDIT =
            MENU_TYPES.register("network_manager_label_edit",
                    () -> IForgeMenuType.create(NetworkManagerLabelEditMenu::new));

    public static final RegistryObject<MenuType<BrassScrapBucketMenu>> BRASS_SCRAP_BUCKET =
            MENU_TYPES.register("brass_scrap_bucket",
                    () -> IForgeMenuType.create(BrassScrapBucketMenu::new));

    public static final RegistryObject<MenuType<TemplatePanelSetItemMenu>> TEMPLATE_PANEL_SET_ITEM =
            MENU_TYPES.register("template_panel_set_item",
                    () -> IForgeMenuType.create(TemplatePanelSetItemMenu::new));

    public static final RegistryObject<MenuType<RedstoneLinkRouterSetItemMenu>> REDSTONE_LINK_ROUTER_SET_ITEM =
            MENU_TYPES.register("redstone_link_router_set_item",
                    () -> IForgeMenuType.create(RedstoneLinkRouterSetItemMenu::new));
}