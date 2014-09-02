package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2535;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.block.entity.ChestOpeningRenderHelper;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.WeightedBakedModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.level.LevelGeneratorType;

@Environment(EnvType.CLIENT)
public class BlockRenderManager implements ResourceReloadListener {
    private BlockModelShapes models;
    private final GameOptions options;
    private final BlockModelRenderer blockModelRenderer = new BlockModelRenderer();
    private final ChestOpeningRenderHelper field_10858 = new ChestOpeningRenderHelper();
    private final FluidRenderer fluidRenderer = new FluidRenderer();

    public BlockRenderManager(BlockModelShapes var1, GameOptions var2) {
        this.models = var1;
        this.options = var2;
    }

    public BlockModelShapes getModels() {
        return this.models;
    }

    public void renderDamage(BlockState var1, BlockPos var2, Sprite var3, BlockView var4) {
        Block var5 = var1.getBlock();
        int var6 = var5.getBlockType();
        if (var6 == 3) {
            var1 = var5.getBlockState(var1, var4, var2);
            BakedModel var7 = this.models.getBakedModel(var1);
            BakedModel var8 = new class_2535(var7, var3).method_10424();
            this.blockModelRenderer.render(var4, var8, var1, var2, Tessellator.getInstance().getBuffer());
        }
    }

    public boolean renderBlock(BlockState var1, BlockPos var2, BlockView var3, BufferBuilder var4) {
        try {
            int var5 = var1.getBlock().getBlockType();
            if (var5 == -1) {
                return false;
            }

            switch (var5) {
                case 1:
                    return this.fluidRenderer.render(var3, var1, var2, var4);
                case 2:
                    return false;
                case 3:
                    BakedModel var9 = this.getModel(var1, var3, var2);
                    return this.blockModelRenderer.render(var3, var9, var1, var2, var4);
                default:
                    return false;
            }
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.create(var8, "Tesselating block in world");
            CrashReportSection var7 = var6.addElement("Block being tesselated");
            CrashReportSection.addBlockData(var7, var2, var1.getBlock(), var1.getBlock().getData(var1));
            throw new CrashException(var6);
        }
    }

    public BlockModelRenderer getModelRenderer() {
        return this.blockModelRenderer;
    }

    private BakedModel getModel(BlockState var1, BlockPos var2) {
        BakedModel var3 = this.models.getBakedModel(var1);
        if (var2 != null && this.options.alternativeBlocks && var3 instanceof WeightedBakedModel) {
            var3 = ((WeightedBakedModel)var3).method_10425(MathHelper.hashCode(var2));
        }

        return var3;
    }

    public BakedModel getModel(BlockState var1, BlockView var2, BlockPos var3) {
        Block var4 = var1.getBlock();
        if (var2.getGeneratorType() != LevelGeneratorType.DEBUG) {
            try {
                var1 = var4.getBlockState(var1, var2, var3);
            } catch (Exception var6) {
            }
        }

        BakedModel var5 = this.models.getBakedModel(var1);
        if (var3 != null && this.options.alternativeBlocks && var5 instanceof WeightedBakedModel) {
            var5 = ((WeightedBakedModel)var5).method_10425(MathHelper.hashCode(var3));
        }

        return var5;
    }

    public void renderBlockEntity(BlockState var1, float var2) {
        int var3 = var1.getBlock().getBlockType();
        if (var3 != -1) {
            switch (var3) {
                case 1:
                default:
                    break;
                case 2:
                    this.field_10858.render(var1.getBlock(), var2);
                    break;
                case 3:
                    BakedModel var4 = this.getModel(var1, null);
                    this.blockModelRenderer.render(var4, var1, var2, true);
            }
        }
    }

    public boolean method_9948(Block var1, int var2) {
        if (var1 == null) {
            return false;
        }

        int var3 = var1.getBlockType();
        return var3 == 3 ? false : var3 == 2;
    }

    @Override
    public void reload(ResourceManager var1) {
        this.fluidRenderer.onResourceReload();
    }
}

