package net.minecraft.client.render.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BasicBakedModel;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher implements ResourceReloadListener {
    private final BlockModelShaper modelShaper;
    private final BlockModelRenderer modelRenderer;
    private final AnimatedBlockEntityRenderer blockEntityRenderer = new AnimatedBlockEntityRenderer();
    private final LiquidRenderer liquidRenderer;
    private final Random random = new Random();

    public BlockRenderDispatcher(BlockModelShaper blockModelShaper, BlockColors blockColors) {
        this.modelShaper = blockModelShaper;
        this.modelRenderer = new BlockModelRenderer(blockColors);
        this.liquidRenderer = new LiquidRenderer(blockColors);
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }

    public void renderMiningProgress(BlockState blockState, BlockPos blockPos, TextureAtlasSprite textureAtlasSprite, WorldView worldView) {
        if (blockState.getRenderType() == RenderType.MODEL) {
            BakedModel bakedModel = this.modelShaper.getModel(blockState);
            long l = MathHelper.hashCode(blockPos);
            this.random.setSeed(l);
            BakedModel bakedModel2 = new BasicBakedModel.Builder(blockState, bakedModel, textureAtlasSprite, this.random, l).build();
            this.random.setSeed(MathHelper.hashCode(blockPos));
            this.modelRenderer.render(worldView, bakedModel2, blockState, blockPos, Tesselator.getInstance().getBuffer(), true, this.random);
        }
    }

    public boolean render(BlockState blockState, BlockPos blockPos, WorldView worldView, BufferBuilder bufferBuilder, Random random) {
        try {
            RenderType renderType = blockState.getRenderType();
            if (renderType == RenderType.INVISIBLE) {
                return false;
            }

            switch (renderType) {
                case MODEL:
                    random.setSeed(MathHelper.hashCode(blockPos));
                    return this.modelRenderer.render(worldView, this.getModel(blockState), blockState, blockPos, bufferBuilder, true, random);
                case ENTITYBLOCK_ANIMATED:
                    return false;
                case LIQUID:
                    return this.liquidRenderer.render(worldView, blockState, blockPos, bufferBuilder);
                default:
                    return false;
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Tesselating block in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being tesselated");
            CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
            throw new CrashException(crashReport);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.modelRenderer;
    }

    public BakedModel getModel(BlockState blockState) {
        return this.modelShaper.getModel(blockState);
    }

    public void renderAsItem(BlockState blockState, float f) {
        RenderType renderType = blockState.getRenderType();
        if (renderType != RenderType.INVISIBLE) {
            switch (renderType) {
                case MODEL:
                    BakedModel bakedModel = this.getModel(blockState);
                    this.modelRenderer.render(bakedModel, blockState, f, true);
                    break;
                case ENTITYBLOCK_ANIMATED:
                    this.blockEntityRenderer.render(blockState.getBlock(), f);
                case LIQUID:
            }
        }
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.liquidRenderer.reload();
    }
}

