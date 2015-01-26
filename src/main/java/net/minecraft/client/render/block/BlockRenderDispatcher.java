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
import net.minecraft.client.resource.model.WeightedBakedModel;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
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
        Block block = blockState.getBlock();
        int i = block.getRenderType();
        if (i == 3) {
            blockState = block.resolveVirtualProperties(blockState, worldView, blockPos);
            BakedModel bakedModel = this.modelShaper.getModel(blockState);
            BakedModel bakedModel2 = new BasicBakedModel.Builder(bakedModel, textureAtlasSprite).build();
            this.modelRenderer.render(worldView, bakedModel2, blockState, blockPos, Tesselator.getInstance().getBuffer());
        }
    }

    public boolean render(BlockState blockState, BlockPos blockPos, WorldView worldView, BufferBuilder bufferBuilder) {
        try {
            int i = blockState.getBlock().getRenderType();
            if (i == -1) {
                return false;
            }

            switch (i) {
                case 1:
                    return this.liquidRenderer.render(worldView, blockState, blockPos, bufferBuilder);
                case 2:
                    return false;
                case 3:
                    BakedModel bakedModel = this.getModel(blockState, worldView, blockPos);
                    return this.modelRenderer.render(worldView, bakedModel, blockState, blockPos, bufferBuilder);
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

    private BakedModel getModel(BlockState blockState, BlockPos blockPos) {
        BakedModel bakedModel = this.modelShaper.getModel(blockState);
        if (blockPos != null && this.options.allowBlockAlternatives && bakedModel instanceof WeightedBakedModel) {
            bakedModel = ((WeightedBakedModel)bakedModel).pick(MathHelper.hashCode(blockPos));
        }

        return bakedModel;
    }

    public BakedModel getModel(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = blockState.getBlock();
        if (worldView.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            try {
                blockState = block.resolveVirtualProperties(blockState, worldView, blockPos);
            } catch (Exception var6) {
            }
        }

        BakedModel bakedModel = this.modelShaper.getModel(blockState);
        if (blockPos != null && this.options.allowBlockAlternatives && bakedModel instanceof WeightedBakedModel) {
            bakedModel = ((WeightedBakedModel)bakedModel).pick(MathHelper.hashCode(blockPos));
        }

        return bakedModel;
    }

    public void renderAsItem(BlockState blockState, float f) {
        int i = blockState.getBlock().getRenderType();
        if (i != -1) {
            switch (i) {
                case 1:
                default:
                    break;
                case 2:
                    this.blockEntityRenderer.render(blockState.getBlock(), f);
                    break;
                case 3:
                    BakedModel bakedModel = this.getModel(blockState, null);
                    this.modelRenderer.render(bakedModel, blockState, f, true);
            }
        }
    }

    public boolean isItem3d(Block block, int i) {
        if (block == null) {
            return false;
        }

        int j = block.getRenderType();
        return j == 3 ? false : j == 2;
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.liquidRenderer.reload();
    }
}

