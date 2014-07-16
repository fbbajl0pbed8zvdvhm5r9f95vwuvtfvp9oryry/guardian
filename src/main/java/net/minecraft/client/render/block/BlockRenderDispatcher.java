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
import net.minecraft.client.resource.model.BasicBakedModel__Builder;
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

    public BlockRenderDispatcher(BlockModelShaper var1, GameOptions var2) {
        this.modelShaper = var1;
        this.options = var2;
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }

    public void renderMiningProgress(BlockState var1, BlockPos var2, TextureAtlasSprite var3, WorldView var4) {
        Block var5 = var1.getBlock();
        int var6 = var5.getRenderType();
        if (var6 == 3) {
            var1 = var5.resolveVirtualProperties(var1, var4, var2);
            BakedModel var7 = this.modelShaper.getModel(var1);
            BakedModel var8 = new BasicBakedModel__Builder(var7, var3).build();
            this.modelRenderer.render(var4, var8, var1, var2, Tesselator.getInstance().getBuffer());
        }
    }

    public boolean render(BlockState var1, BlockPos var2, WorldView var3, BufferBuilder var4) {
        try {
            int var5 = var1.getBlock().getRenderType();
            if (var5 == -1) {
                return false;
            }

            switch (var5) {
                case 1:
                    return this.liquidRenderer.render(var3, var1, var2, var4);
                case 2:
                    return false;
                case 3:
                    BakedModel var9 = this.getModel(var1, var3, var2);
                    return this.modelRenderer.render(var3, var9, var1, var2, var4);
                default:
                    return false;
            }
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.of(var8, "Tesselating block in world");
            CrashReportCategory var7 = var6.addCategory("Block being tesselated");
            CrashReportCategory.addBlockDetails(var7, var2, var1.getBlock(), var1.getBlock().getMetadataFromState(var1));
            throw new CrashException(var6);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.modelRenderer;
    }

    private BakedModel getModel(Block var1, int var2, BlockPos var3) {
        BakedModel var4 = this.modelShaper.getModel(var1.getStateFromMetadata(var2));
        if (var3 != null && this.options.allowBlockAlternatives && var4 instanceof WeightedBakedModel) {
            var4 = ((WeightedBakedModel)var4).pick(MathHelper.hashCode(var3));
        }

        return var4;
    }

    public BakedModel getModel(BlockState var1, WorldView var2, BlockPos var3) {
        Block var4 = var1.getBlock();
        if (var2.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            try {
                var1 = var4.resolveVirtualProperties(var1, var2, var3);
            } catch (Exception var6) {
            }
        }

        BakedModel var5 = this.modelShaper.getModel(var1);
        if (var3 != null && this.options.allowBlockAlternatives && var5 instanceof WeightedBakedModel) {
            var5 = ((WeightedBakedModel)var5).pick(MathHelper.hashCode(var3));
        }

        return var5;
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        int var4 = var1.getRenderType();
        if (var4 != -1) {
            switch (var4) {
                case 1:
                default:
                    break;
                case 2:
                    this.blockEntityRenderer.render(var1, var3);
                    break;
                case 3:
                    BakedModel var5 = this.getModel(var1, var2, null);
                    this.modelRenderer.render(var5, var1, var2, var3, true);
            }
        }
    }

    public boolean isItem3d(Block var1, int var2) {
        if (var1 == null) {
            return false;
        }

        int var3 = var1.getRenderType();
        return var3 == 3 ? false : var3 == 2;
    }

    @Override
    public void reload(ResourceManager var1) {
        this.liquidRenderer.reload();
    }
}

