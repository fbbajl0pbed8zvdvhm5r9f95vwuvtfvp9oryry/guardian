package net.minecraft.client.render.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.render.item.ItemDynamicRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloadListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

@Environment(EnvType.CLIENT)
public class BlockRenderManager implements SynchronousResourceReloadListener {
    private final BlockModels models;
    private final BlockModelRenderer renderer;
    private final FluidRenderer fluidRenderer;
    private final Random random = new Random();
    private final BlockColors field_20987;

    public BlockRenderManager(BlockModels blockModels, BlockColors blockColors) {
        this.models = blockModels;
        this.field_20987 = blockColors;
        this.renderer = new BlockModelRenderer(this.field_20987);
        this.fluidRenderer = new FluidRenderer();
    }

    public BlockModels getModels() {
        return this.models;
    }

    public void tesselateDamage(BlockState blockState, BlockPos blockPos, BlockRenderView blockRenderView, class_4587 lvt4, class_4588 lvt5) {
        if (blockState.getRenderType() == BlockRenderType.MODEL) {
            BakedModel bakedModel = this.models.getModel(blockState);
            long l = blockState.getRenderingSeed(blockPos);
            this.renderer.tesselate(blockRenderView, bakedModel, blockState, blockPos, lvt4, lvt5, true, this.random, l);
        }
    }

    public boolean tesselateBlock(
        BlockState blockState, BlockPos blockPos, BlockRenderView blockRenderView, class_4587 lvt4, class_4588 lvt5, boolean bl, Random random
    ) {
        try {
            BlockRenderType blockRenderType = blockState.getRenderType();
            return blockRenderType != BlockRenderType.MODEL
                ? false
                : this.renderer
                    .tesselate(blockRenderView, this.getModel(blockState), blockState, blockPos, lvt4, lvt5, bl, random, blockState.getRenderingSeed(blockPos));
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Tesselating block in world");
            CrashReportSection crashReportSection = crashReport.addElement("Block being tesselated");
            CrashReportSection.addBlockInfo(crashReportSection, blockPos, blockState);
            throw new CrashException(crashReport);
        }
    }

    public boolean tesselateFluid(BlockPos blockPos, BlockRenderView blockRenderView, class_4588 lvt3, FluidState fluidState) {
        try {
            return this.fluidRenderer.tesselate(blockRenderView, blockPos, lvt3, fluidState);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Tesselating liquid in world");
            CrashReportSection crashReportSection = crashReport.addElement("Block being tesselated");
            CrashReportSection.addBlockInfo(crashReportSection, blockPos, null);
            throw new CrashException(crashReport);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.renderer;
    }

    public BakedModel getModel(BlockState blockState) {
        return this.models.getModel(blockState);
    }

    public void renderDynamic(BlockState blockState, class_4587 lvt2, class_4597 lvt3, int i, int j, int k) {
        BlockRenderType blockRenderType = blockState.getRenderType();
        if (blockRenderType != BlockRenderType.INVISIBLE) {
            switch (blockRenderType) {
                case MODEL:
                    BakedModel bakedModel = this.getModel(blockState);
                    lvt2.method_22903();
                    lvt2.method_22907(Vector3f.field_20705.method_23214(90.0F, true));
                    int l = this.field_20987.getColorMultiplier(blockState, null, null, 0);
                    float f = (l >> 16 & 0xFF) / 255.0F;
                    float g = (l >> 8 & 0xFF) / 255.0F;
                    float h = (l & 0xFF) / 255.0F;
                    this.renderer.render(lvt2.method_22910(), lvt3.getBuffer(BlockRenderLayer.method_22715(blockState)), blockState, bakedModel, f, g, h, i);
                    lvt2.method_22909();
                    break;
                case ENTITYBLOCK_ANIMATED:
                    lvt2.method_22903();
                    lvt2.method_22907(Vector3f.field_20705.method_23214(90.0F, true));
                    ItemDynamicRenderer.INSTANCE.render(new ItemStack(blockState.getBlock()), lvt2, lvt3, i);
                    lvt2.method_22909();
            }
        }
    }

    @Override
    public void apply(ResourceManager resourceManager) {
        this.fluidRenderer.onResourceReload();
    }
}

