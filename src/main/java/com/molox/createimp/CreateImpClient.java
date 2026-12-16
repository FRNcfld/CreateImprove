package com.molox.createimp;

import com.molox.createimp.block.batch_mechanical_crafter.BatchMechanicalCrafterRenderer;
import com.molox.createimp.block.batch_repackager.BatchRepackagerRenderer;
import com.molox.createimp.block.batch_repackager.BatchRepackagerVisual;
import com.molox.createimp.block.brass_scrap_bucket.BrassScrapBucketRenderer;
import com.molox.createimp.client.BrassScrapBucketTooltipModifier;
import com.molox.createimp.block.labeled_redstone_link.LabeledRedstoneLinkRenderer;
import com.molox.createimp.block.template_panel.TemplatePanelConnectionHandler;
import com.molox.createimp.block.template_panel.TemplatePanelModel;
import com.molox.createimp.block.template_panel.TemplatePanelRenderer;
import com.molox.createimp.client.NetworkManagerClientHandler;
import com.molox.createimp.client.TemplateOrderTooltipHandler;
import com.molox.createimp.client.WorkWarehouseAvailabilityPollHandler;
import com.molox.createimp.ponder.CreateImpPonderPlugin;
import com.molox.createimp.registry.ModBlockEntityTypes;
import com.molox.createimp.registry.ModBlocks;
import com.molox.createimp.registry.ModItems;
import com.molox.createimp.registry.ModMenuTypes;
import com.molox.createimp.screen.BrassScrapBucketScreen;
import com.molox.createimp.screen.NetworkManagerLabelEditScreen;
import com.molox.createimp.screen.NetworkManagerLabelEditorScreen;
import com.molox.createimp.screen.RedstoneLinkRouterSetItemScreen;
import com.molox.createimp.screen.TemplatePanelSetItemScreen;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.molox.createimp.client.BatchCrafterCTQuadLibrary;
import com.molox.createimp.client.BatchCrafterUnbakedGeometry;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import me.shedaniel.autoconfig.AutoConfig;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class CreateImpClient {

    public CreateImpClient() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, screen) ->
                        AutoConfig.getConfigScreen(CreateImpConfig.class, screen).get()));

        modEventBus.addListener(CreateImpClient::onClientSetup);
        modEventBus.addListener(CreateImpClient::onRegisterRenderers);
        modEventBus.addListener(CreateImpClient::onRegisterGuiOverlays);
        modEventBus.addListener(CreateImpClient::onRegisterAdditionalModels);
        modEventBus.addListener(CreateImpClient::onModifyBakingResult);
        modEventBus.addListener(CreateImpClient::onRegisterGeometryLoaders);

        MinecraftForge.EVENT_BUS.addListener(CreateImpClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, CreateImpClient::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, CreateImpClient::onRightClickBlockTemplatePanel);
        MinecraftForge.EVENT_BUS.addListener(TemplateOrderTooltipHandler::onItemTooltip);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        com.molox.createimp.block.template_panel.TemplatePanelModel.init();
        // 1.20.1 Flywheel 的 PartialModel 只有在 RegisterAdditional 触发前已经实例化、
        // 且其模型被注册为 additional model 时才会在 BakingCompleted 阶段被烘焙进
        // get() 结果；这里提前触发类加载并创建 TEMPLATE_PANEL 这个 PartialModel，
        // 否则模板面板盘面（包括思索界面里的仪表）会完全不显示。
        TemplatePanelModel.TEMPLATE_PANEL.modelLocation();

        PonderIndex.addPlugin(new CreateImpPonderPlugin());

        TooltipModifier.REGISTRY.register(
                ModItems.ANDESITE_SCRAP_BUCKET.get().asItem(),
                new ItemDescription.Modifier(ModItems.ANDESITE_SCRAP_BUCKET.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.BRASS_SCRAP_BUCKET.get().asItem(),
                new BrassScrapBucketTooltipModifier(FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.NETWORK_MANAGER.get().asItem(),
                new ItemDescription.Modifier(ModItems.NETWORK_MANAGER.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.LABELED_REDSTONE_LINK.get().asItem(),
                new ItemDescription.Modifier(ModItems.LABELED_REDSTONE_LINK.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.BATCH_REPACKAGER.get().asItem(),
                new ItemDescription.Modifier(ModItems.BATCH_REPACKAGER.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.BATCH_MECHANICAL_CRAFTER.get().asItem(),
                new ItemDescription.Modifier(ModItems.BATCH_MECHANICAL_CRAFTER.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );
        TooltipModifier.REGISTRY.register(
                ModItems.REDSTONE_LINK_ROUTER.get().asItem(),
                new ItemDescription.Modifier(ModItems.REDSTONE_LINK_ROUTER.get().asItem(), FontHelper.Palette.STANDARD_CREATE)
        );

        CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
            ResourceLocation templatePanelId = new ResourceLocation(CreateImp.MODID, "template_panel");
            com.simibubi.create.CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                    .register(templatePanelId, TemplatePanelModel::new);
        });

        event.enqueueWork(() -> {
            registerMenuScreens();
            SimpleBlockEntityVisualizer.builder(ModBlockEntityTypes.BATCH_MECHANICAL_CRAFTER.get())
                    .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFTLESS_COGWHEEL))
                    .skipVanillaRender(be -> false)
                    .apply();
            SimpleBlockEntityVisualizer.builder(ModBlockEntityTypes.BATCH_REPACKAGER.get())
                    .factory(BatchRepackagerVisual::new)
                    .skipVanillaRender(be -> false)
                    .apply();
        });
    }

    private static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(BatchCrafterUnbakedGeometry.Loader.ID.getPath(), BatchCrafterUnbakedGeometry.Loader.INSTANCE);
    }

    private static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(BatchCrafterCTQuadLibrary.LIBRARY_MODEL);
        // 模板面板的盘面模型（block/template_panel/panel.json）没有被任何 blockstate
        // 直接引用，必须作为额外模型注册，否则 Flywheel PartialModel 取不到烘焙结果。
        event.register(TemplatePanelModel.TEMPLATE_PANEL.modelLocation());
    }

    private static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        var libraryModel = models.get(BatchCrafterCTQuadLibrary.LIBRARY_MODEL);
        if (libraryModel == null) {
            // 1.20.1 的独立模型键既可能是普通 ResourceLocation，也可能是带 standalone 变体的 ModelResourceLocation
            libraryModel = models.get(new ModelResourceLocation(BatchCrafterCTQuadLibrary.LIBRARY_MODEL, "standalone"));
        }
        if (libraryModel == null) {
            CreateImp.LOGGER.error("未能找到批量动力合成器连接纹理辅助模型(ct_library.json)，连接纹理替换将被跳过");
            return;
        }
        BatchCrafterCTQuadLibrary.init(libraryModel);
    }

    private static void registerMenuScreens() {
        MenuScreens.register(ModMenuTypes.NETWORK_MANAGER_LABEL_EDITOR.get(),
                NetworkManagerLabelEditorScreen::new);
        MenuScreens.register(ModMenuTypes.NETWORK_MANAGER_LABEL_EDIT.get(),
                NetworkManagerLabelEditScreen::new);
        MenuScreens.register(ModMenuTypes.BRASS_SCRAP_BUCKET.get(),
                BrassScrapBucketScreen::new);
        MenuScreens.register(ModMenuTypes.TEMPLATE_PANEL_SET_ITEM.get(),
                TemplatePanelSetItemScreen::new);
        MenuScreens.register(ModMenuTypes.REDSTONE_LINK_ROUTER_SET_ITEM.get(),
                RedstoneLinkRouterSetItemScreen::new);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModBlockEntityTypes.BRASS_SCRAP_BUCKET.get(),
                BrassScrapBucketRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntityTypes.LABELED_REDSTONE_LINK.get(),
                LabeledRedstoneLinkRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntityTypes.BATCH_MECHANICAL_CRAFTER.get(),
                BatchMechanicalCrafterRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntityTypes.BATCH_REPACKAGER.get(),
                BatchRepackagerRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntityTypes.TEMPLATE_PANEL.get(),
                TemplatePanelRenderer::new
        );
    }

    private static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(),
                "network_manager_hud",
                (gui, guiGraphics, partialTick, screenWidth, screenHeight) ->
                        NetworkManagerClientHandler.renderHud(guiGraphics, partialTick)
        );
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        NetworkManagerClientHandler.tick();
        TemplatePanelConnectionHandler.clientTick();
        WorkWarehouseAvailabilityPollHandler.tick();
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        NetworkManagerClientHandler.onRightClickBlock(event);
    }

    private static void onRightClickBlockTemplatePanel(PlayerInteractEvent.RightClickBlock event) {
        TemplatePanelConnectionHandler.onRightClick(event);
    }
}