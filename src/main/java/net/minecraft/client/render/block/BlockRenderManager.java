package net.minecraft.client.render.block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.LoadedBlockEntityModels;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

@Environment(EnvType.CLIENT)
public class BlockRenderManager implements SynchronousResourceReloader {
    private final BlockModels models;
    private final BlockModelRenderer blockModelRenderer;
    private final Supplier<LoadedBlockEntityModels> blockEntityModelsGetter;
    private final FluidRenderer fluidRenderer;
    private final Random random = Random.create();
    private final List<BlockModelPart> field_57937 = new ArrayList<>();
    private final BlockColors blockColors;

    public BlockRenderManager(BlockModels blockModels, Supplier<LoadedBlockEntityModels> blockEntityModelsGetter, BlockColors blockColors) {
        this.models = blockModels;
        this.blockEntityModelsGetter = blockEntityModelsGetter;
        this.blockColors = blockColors;
        this.blockModelRenderer = new BlockModelRenderer(this.blockColors);
        this.fluidRenderer = new FluidRenderer();
    }

    public BlockModels getModels() {
        return this.models;
    }

    public void renderDamage(BlockState blockState, BlockPos blockPos, BlockRenderView world, MatrixStack matrixStack, VertexConsumer vertexConsumer) {
        if (blockState.getRenderType() == BlockRenderType.MODEL) {
            BlockStateModel blockStateModel = this.models.getModel(blockState);
            this.random.setSeed(blockState.getRenderingSeed(blockPos));
            this.field_57937.clear();
            blockStateModel.addParts(this.random, this.field_57937);
            this.blockModelRenderer.render(world, this.field_57937, blockState, blockPos, matrixStack, vertexConsumer, true, OverlayTexture.DEFAULT_UV);
        }
    }

    public void renderBlock(
        BlockState state, BlockPos pos, BlockRenderView world, MatrixStack matrices, VertexConsumer vertexConsumer, boolean cull, List<BlockModelPart> list
    ) {
        try {
            this.blockModelRenderer.render(world, list, state, pos, matrices, vertexConsumer, cull, OverlayTexture.DEFAULT_UV);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Tesselating block in world");
            CrashReportSection crashReportSection = crashReport.addElement("Block being tesselated");
            CrashReportSection.addBlockInfo(crashReportSection, world, pos, state);
            throw new CrashException(crashReport);
        }
    }

    public void renderFluid(BlockPos pos, BlockRenderView world, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState) {
        try {
            this.fluidRenderer.render(world, pos, vertexConsumer, blockState, fluidState);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Tesselating liquid in world");
            CrashReportSection crashReportSection = crashReport.addElement("Block being tesselated");
            CrashReportSection.addBlockInfo(crashReportSection, world, pos, null);
            throw new CrashException(crashReport);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.blockModelRenderer;
    }

    public BlockStateModel getModel(BlockState state) {
        return this.models.getModel(state);
    }

    public void renderBlockAsEntity(BlockState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        BlockRenderType blockRenderType = state.getRenderType();
        if (blockRenderType != BlockRenderType.INVISIBLE) {
            BlockStateModel blockStateModel = this.getModel(state);
            int i = this.blockColors.getColor(state, null, null, 0);
            float f = (i >> 16 & 0xFF) / 255.0F;
            float g = (i >> 8 & 0xFF) / 255.0F;
            float h = (i & 0xFF) / 255.0F;
            this.blockModelRenderer
                .render(matrices.peek(), vertexConsumers.getBuffer(RenderLayers.getEntityBlockLayer(state)), blockStateModel, f, g, h, light, overlay);
            this.blockEntityModelsGetter.get().render(state.getBlock(), ItemDisplayContext.NONE, matrices, vertexConsumers, light, overlay);
        }
    }

    @Override
    public void reload(ResourceManager manager) {
        this.fluidRenderer.onResourceReload();
    }
}

