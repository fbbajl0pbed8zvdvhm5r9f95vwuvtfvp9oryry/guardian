package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BasicBakedModel;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.WorldGeneratorType;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher implements ResourceReloadListener {
    private BlockModelShaper modelShaper;
    private final GameOptions options;
    private final BlockModelRenderer modelRenderer = new BlockModelRenderer();
    private final AnimatedBlockEntityRenderer blockEntityRenderer = new AnimatedBlockEntityRenderer();
    private final LiquidRenderer liquidRenderer = new LiquidRenderer();

    public BlockRenderDispatcher(BlockModelShaper blockModelShaper, GameOptions gameOptions) {
        this.modelShaper = blockModelShaper;
        this.options = gameOptions;
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }

    public void renderMiningProgress(BlockState blockState, BlockPos blockPos, TextureAtlasSprite textureAtlasSprite, WorldView worldView) {
        if (blockState.getRenderType() == RenderType.MODEL) {
            blockState = blockState.resolveVirtualProperties(worldView, blockPos);
            BakedModel bakedModel = this.modelShaper.getModel(blockState);
            BakedModel bakedModel2 = new BasicBakedModel.Builder(blockState, bakedModel, textureAtlasSprite, blockPos).build();
            this.modelRenderer.render(worldView, bakedModel2, blockState, blockPos, Tesselator.getInstance().getBuffer());
        }
    }

    public boolean render(BlockState blockState, BlockPos blockPos, WorldView worldView, BufferBuilder bufferBuilder) {
        try {
            RenderType renderType = blockState.getRenderType();
            if (renderType == RenderType.INVISIBLE) {
                return false;
            }

            if (worldView.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
                try {
                    blockState = blockState.resolveVirtualProperties(worldView, blockPos);
                } catch (Exception var8) {
                }
            }

            switch (renderType) {
                case MODEL:
                    return this.modelRenderer.render(worldView, this.getModel(blockState, worldView, blockPos), blockState, blockPos, bufferBuilder);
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
            CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState.getBlock(), blockState.getBlock().getMetadataFromState(blockState));
            throw new CrashException(crashReport);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.modelRenderer;
    }

    private BakedModel getModel(BlockState blockState) {
        return this.modelShaper.getModel(blockState);
    }

    public BakedModel getModel(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.getModel(blockState);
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

    public boolean isItem3d(Block block) {
        if (block == null) {
            return false;
        }

        RenderType renderType = block.defaultState().getRenderType();
        return renderType == RenderType.MODEL ? false : renderType == RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.liquidRenderer.reload();
    }
}

