package com.molox.createimp.registry;

import com.molox.createimp.CreateImp;
import com.molox.createimp.item.NetworkManagerItem;
import com.molox.createimp.item.TemplateFluidTokenItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CreateImp.MODID);

    public static final RegistryObject<BlockItem> ANDESITE_SCRAP_BUCKET =
            ITEMS.register("andesite_scrap_bucket", () -> new BlockItem(ModBlocks.ANDESITE_SCRAP_BUCKET.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> BRASS_SCRAP_BUCKET =
            ITEMS.register("brass_scrap_bucket", () -> new BlockItem(ModBlocks.BRASS_SCRAP_BUCKET.get(), new Item.Properties()));

    public static final RegistryObject<NetworkManagerItem> NETWORK_MANAGER =
            ITEMS.register("network_manager",
                    () -> new NetworkManagerItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<BlockItem> LABELED_REDSTONE_LINK =
            ITEMS.register("labeled_redstone_link", () -> new BlockItem(ModBlocks.LABELED_REDSTONE_LINK.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> BATCH_MECHANICAL_CRAFTER =
            ITEMS.register("batch_mechanical_crafter", () -> new BlockItem(ModBlocks.BATCH_MECHANICAL_CRAFTER.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> BATCH_REPACKAGER =
            ITEMS.register("batch_repackager", () -> new BlockItem(ModBlocks.BATCH_REPACKAGER.get(), new Item.Properties()));

    public static final RegistryObject<com.molox.createimp.block.template_panel.TemplatePanelBlockItem> TEMPLATE_PANEL =
            ITEMS.register("template_panel",
                    () -> new com.molox.createimp.block.template_panel.TemplatePanelBlockItem(
                            ModBlocks.TEMPLATE_PANEL.get(), new Item.Properties()));

    public static final RegistryObject<com.molox.createimp.block.work_warehouse.WorkWarehouseBlockItem> WORK_WAREHOUSE =
            ITEMS.register("work_warehouse",
                    () -> new com.molox.createimp.block.work_warehouse.WorkWarehouseBlockItem(
                            ModBlocks.WORK_WAREHOUSE.get(), new Item.Properties()));

    public static final RegistryObject<com.molox.createimp.block.process_manager.ProcessManagerBlockItem> PROCESS_MANAGER =
            ITEMS.register("process_manager",
                    () -> new com.molox.createimp.block.process_manager.ProcessManagerBlockItem(
                            ModBlocks.PROCESS_MANAGER.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> REDSTONE_LINK_ROUTER =
            ITEMS.register("redstone_link_router", () -> new BlockItem(ModBlocks.REDSTONE_LINK_ROUTER.get(), new Item.Properties()));

    public static final RegistryObject<TemplateFluidTokenItem> TEMPLATE_FLUID_TOKEN =
            ITEMS.register("template_fluid_token",
                    () -> new TemplateFluidTokenItem(new Item.Properties().stacksTo(64)));
}