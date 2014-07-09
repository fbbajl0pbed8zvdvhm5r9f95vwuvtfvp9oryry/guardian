package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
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
    private final List renderers = Lists.newArrayList();
    private final LiquidRenderer liquidRenderer = new LiquidRenderer();
    private final BlockModelRenderer modelRenderer = new BlockModelRenderer();
    private BlockModelShaper modelShaper;
    private final GameOptions options;

    public BlockRenderDispatcher(BlockModelShaper var1, GameOptions var2) {
        this.modelShaper = var1;
        this.options = var2;
        this.register(2, new AnimatedBlockEntityRenderer());
        this.register(1, this.liquidRenderer);
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }

    public void register(int var1, BlockRenderer var2) {
        if (var1 >= this.renderers.size()) {
            for (int var3 = this.renderers.size(); var3 <= var1; var3++) {
                this.renderers.add(null);
            }
        }

        this.renderers.set(var1, var2);
    }

    public void renderMiningProgress(BlockState var1, BlockPos var2, TextureAtlasSprite var3, WorldView var4) {
        Block var5 = var1.getBlock();
        int var6 = var5.getRenderType();
        if (var6 == 3) {
            var1 = var5.resolveVirtualProperties(var1, var4, var2);
            BakedModel var7 = this.modelShaper.getModel(var1);
            BakedModel var8 = new BasicBakedModel__Builder(var7, var3).build();
            this.modelRenderer.setModel(var8);
            this.modelRenderer.setWorld(var4);
            this.modelRenderer.tesselateInWorld(var1, var2, Tesselator.getInstance().getBuffer());
        }
    }

    public boolean render(BlockState var1, BlockPos var2, WorldView var3, BufferBuilder var4) {
        try {
            BlockRenderer var5 = this.getRenderer(var1, var3, var2);
            var5.setWorld(var3);
            return var5.tesselateInWorld(var1, var2, var4);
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

    public BlockRenderer getRenderer(Block var1, int var2, WorldView var3, BlockPos var4) {
        return this.getRenderer(var1.getStateFromMetadata(var2), var3, var4);
    }

    public BlockRenderer getRenderer(BlockState var1, WorldView var2, BlockPos var3) {
        Block var4 = var1.getBlock();
        int var5 = var4.getRenderType();
        if (var5 == 3) {
            if (var2 != null && var3 != null && var2.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
                try {
                    var1 = var4.resolveVirtualProperties(var1, var2, var3);
                } catch (Exception var7) {
                }
            }

            BakedModel var6 = this.modelShaper.getModel(var1);
            if (var3 != null && this.options.allowBlockAlternatives && var6 instanceof WeightedBakedModel) {
                var6 = ((WeightedBakedModel)var6).pick(MathHelper.hashCode(var3));
            }

            this.modelRenderer.setModel(var6);
            return this.modelRenderer;
        } else {
            return (BlockRenderer)this.renderers.get(var4.getRenderType());
        }
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        int var4 = var1.getRenderType();
        if (var4 != -1 && (var4 < this.renderers.size() || var4 == 3)) {
            BlockRenderer var5 = this.getRenderer(var1, var2, null, null);
            var5.tesselateAsItem(var1, var2, var3);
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

