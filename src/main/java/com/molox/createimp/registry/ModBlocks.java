package com.molox.createimp.registry;

import com.molox.createimp.CreateImp;
import com.molox.createimp.block.andesite_scrap_bucket.AndesiteScrapBucketBlock;
import com.molox.createimp.block.batch_mechanical_crafter.BatchMechanicalCrafterBlock;
import com.molox.createimp.block.batch_repackager.BatchRepackagerBlock;
import com.molox.createimp.block.brass_scrap_bucket.BrassScrapBucketBlock;
import com.molox.createimp.block.labeled_redstone_link.LabeledRedstoneLinkBlock;
import com.molox.createimp.block.process_manager.ProcessManagerBlock;
import com.molox.createimp.block.redstone_link_router.RedstoneLinkRouterBlock;
import com.molox.createimp.block.template_panel.TemplatePanelBlock;
import com.molox.createimp.block.work_warehouse.WorkWarehouseBlock;
import com.simibubi.create.AllBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, CreateImp.MODID);

    public static final RegistryObject<AndesiteScrapBucketBlock> ANDESITE_SCRAP_BUCKET =
            BLOCKS.register("andesite_scrap_bucket", () -> new AndesiteScrapBucketBlock(
                    BlockBehaviour.Properties.copy(Blocks.ANDESITE)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<BrassScrapBucketBlock> BRASS_SCRAP_BUCKET =
            BLOCKS.register("brass_scrap_bucket", () -> new BrassScrapBucketBlock(
                    BlockBehaviour.Properties.copy(Blocks.GOLD_BLOCK)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<LabeledRedstoneLinkBlock> LABELED_REDSTONE_LINK =
            BLOCKS.register("labeled_redstone_link", () -> new LabeledRedstoneLinkBlock(
                    BlockBehaviour.Properties.copy(Blocks.STONE)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<BatchMechanicalCrafterBlock> BATCH_MECHANICAL_CRAFTER =
            BLOCKS.register("batch_mechanical_crafter", () -> new BatchMechanicalCrafterBlock(
                    BlockBehaviour.Properties.copy(AllBlocks.MECHANICAL_CRAFTER.get())
            ));

    public static final RegistryObject<BatchRepackagerBlock> BATCH_REPACKAGER =
            BLOCKS.register("batch_repackager", () -> new BatchRepackagerBlock(
                    BlockBehaviour.Properties.copy(AllBlocks.REPACKAGER.get())
            ));

    public static final RegistryObject<TemplatePanelBlock> TEMPLATE_PANEL =
            BLOCKS.register("template_panel", () -> new TemplatePanelBlock(
                    BlockBehaviour.Properties.copy(AllBlocks.FACTORY_GAUGE.get())
            ));

    public static final RegistryObject<WorkWarehouseBlock> WORK_WAREHOUSE =
            BLOCKS.register("work_warehouse", () -> new WorkWarehouseBlock(
                    BlockBehaviour.Properties.copy(Blocks.ANDESITE)
                            .sound(SoundType.NETHERITE_BLOCK)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<ProcessManagerBlock> PROCESS_MANAGER =
            BLOCKS.register("process_manager", () -> new ProcessManagerBlock(
                    BlockBehaviour.Properties.copy(Blocks.ANDESITE)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));

    public static final RegistryObject<RedstoneLinkRouterBlock> REDSTONE_LINK_ROUTER =
            BLOCKS.register("redstone_link_router", () -> new RedstoneLinkRouterBlock(
                    BlockBehaviour.Properties.copy(Blocks.ANDESITE)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            ));
}