package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class SaplingBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "oak_stage0",
        "spruce_stage0",
        "birch_stage0",
        "jungle_stage0",
        "acacia_stage0",
        "dark_oak_stage0",
        "oak_stage1",
        "spruce_stage1",
        "birch_stage1",
        "jungle_stage1",
        "acacia_stage1",
        "dark_oak_stage1"
    );
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "roofed_oak"};
    private static final Sprite[] SPRITES = new Sprite[VARIANTS.length];

    protected SaplingBlock() {
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            super.tick(var1, var2, var3);
            if (var1.getRawBrightness(var2.up()) >= 9 && var3.nextInt(7) == 0) {
                this.tryGrow(var1, var2, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        var2 &= 7;
        return SPRITES[MathHelper.clamp(var2, 0, 5)];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public void tryGrow(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            var1.setBlockMetadata(var2, var4 | 8, 4);
        } else {
            this.grow(var1, var2, var3);
        }
    }

    public void grow(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2) & 7;
        AbstractTreeFeature var5 = var3.nextInt(10) == 0 ? new LargeOakTreeFeature(true) : new TreeFeature(true);
        int var6 = 0;
        int var7 = 0;
        boolean var8 = false;
        switch (var4) {
            case 0:
            default:
                break;
            case 1:
                label80:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), 1)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), 1)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), 1)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), 1)) {
                            var5 = new GiantSpruceTreeFeature(false, var3.nextBoolean());
                            var8 = true;
                            break label80;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new SpruceTreeFeature(true);
                }
                break;
            case 2:
                var5 = new BirchTreeFeature(true, false);
                break;
            case 3:
                label97:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), 3)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), 3)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), 3)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), 3)) {
                            var5 = new GiantJungleTreeFeature(true, 10, 20, 3, 3);
                            var8 = true;
                            break label97;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new TreeFeature(true, 4 + var3.nextInt(7), 3, 3, false);
                }
                break;
            case 4:
                var5 = new AcaciaTreeFeature(true);
                break;
            case 5:
                label114:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.isSapling(var1, var2.add(var6, 0, var7), 5)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7), 5)
                            && this.isSapling(var1, var2.add(var6, 0, var7 + 1), 5)
                            && this.isSapling(var1, var2.add(var6 + 1, 0, var7 + 1), 5)) {
                            var5 = new DarkOakTreeFeature(true);
                            var8 = true;
                            break label114;
                        }
                    }
                }

                if (!var8) {
                    return;
                }
        }

        Block var9 = Blocks.AIR;
        if (var8) {
            var1.setBlockWithMetadata(var2.add(var6, 0, var7), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6, 0, var7 + 1), var9, 0, 4);
            var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7 + 1), var9, 0, 4);
        } else {
            var1.setBlockWithMetadata(var2, var9, 0, 4);
        }

        if (!var5.place(var1, var3, var2.add(var6, 0, var7))) {
            if (var8) {
                var1.setBlockWithMetadata(var2.add(var6, 0, var7), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6, 0, var7 + 1), this, var4, 4);
                var1.setBlockWithMetadata(var2.add(var6 + 1, 0, var7 + 1), this, var4, 4);
            } else {
                var1.setBlockWithMetadata(var2, this, var4, 4);
            }
        }
    }

    public boolean isSapling(World var1, BlockPos var2, int var3) {
        return var1.getBlock(var2) == this && (var1.getBlockMetadata(var2) & 7) == var3;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return MathHelper.clamp(var1 & 7, 0, 5);
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
        var3.add(new ItemStack(var1, 1, 4));
        var3.add(new ItemStack(var1, 1, 5));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < SPRITES.length; var2++) {
            SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_" + VARIANTS[var2]);
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return var1.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        this.tryGrow(var1, var3, var2);
    }
}

