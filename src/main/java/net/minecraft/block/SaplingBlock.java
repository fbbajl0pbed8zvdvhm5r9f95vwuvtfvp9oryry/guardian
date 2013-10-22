package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "roofed_oak"};
    private static final Sprite[] SPRITES = new Sprite[VARIANTS.length];

    protected SaplingBlock() {
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            super.tick(var1, var2, var3, var4, var5);
            if (var1.getRawBrightness(var2, var3 + 1, var4) >= 9 && var5.nextInt(7) == 0) {
                this.tryGrow(var1, var2, var3, var4, var5);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        var2 &= 7;
        return SPRITES[MathHelper.clamp(var2, 0, 5)];
    }

    public void tryGrow(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if ((var6 & 8) == 0) {
            var1.setBlockMetadata(var2, var3, var4, var6 | 8, 4);
        } else {
            this.grow(var1, var2, var3, var4, var5);
        }
    }

    public void grow(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4) & 7;
        AbstractTreeFeature var7 = var5.nextInt(10) == 0 ? new LargeOakTreeFeature(true) : new TreeFeature(true);
        int var8 = 0;
        int var9 = 0;
        boolean var10 = false;
        switch (var6) {
            case 0:
            default:
                break;
            case 1:
                label80:
                for (var8 = 0; var8 >= -1; var8--) {
                    for (var9 = 0; var9 >= -1; var9--) {
                        if (this.isSapling(var1, var2 + var8, var3, var4 + var9, 1)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9, 1)
                            && this.isSapling(var1, var2 + var8, var3, var4 + var9 + 1, 1)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 1)) {
                            var7 = new GiantSpruceTreeFeature(false, var5.nextBoolean());
                            var10 = true;
                            break label80;
                        }
                    }
                }

                if (!var10) {
                    var9 = 0;
                    var8 = 0;
                    var7 = new SpruceTreeFeature(true);
                }
                break;
            case 2:
                var7 = new BirchTreeFeature(true, false);
                break;
            case 3:
                label97:
                for (var8 = 0; var8 >= -1; var8--) {
                    for (var9 = 0; var9 >= -1; var9--) {
                        if (this.isSapling(var1, var2 + var8, var3, var4 + var9, 3)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9, 3)
                            && this.isSapling(var1, var2 + var8, var3, var4 + var9 + 1, 3)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 3)) {
                            var7 = new GiantJungleTreeFeature(true, 10, 20, 3, 3);
                            var10 = true;
                            break label97;
                        }
                    }
                }

                if (!var10) {
                    var9 = 0;
                    var8 = 0;
                    var7 = new TreeFeature(true, 4 + var5.nextInt(7), 3, 3, false);
                }
                break;
            case 4:
                var7 = new AcaciaTreeFeature(true);
                break;
            case 5:
                label114:
                for (var8 = 0; var8 >= -1; var8--) {
                    for (var9 = 0; var9 >= -1; var9--) {
                        if (this.isSapling(var1, var2 + var8, var3, var4 + var9, 5)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9, 5)
                            && this.isSapling(var1, var2 + var8, var3, var4 + var9 + 1, 5)
                            && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 5)) {
                            var7 = new DarkOakTreeFeature(true);
                            var10 = true;
                            break label114;
                        }
                    }
                }

                if (!var10) {
                    return;
                }
        }

        Block var11 = Blocks.AIR;
        if (var10) {
            var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9, var11, 0, 4);
            var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9, var11, 0, 4);
            var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9 + 1, var11, 0, 4);
            var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9 + 1, var11, 0, 4);
        } else {
            var1.setBlockWithMetadata(var2, var3, var4, var11, 0, 4);
        }

        if (!var7.place(var1, var5, var2 + var8, var3, var4 + var9)) {
            if (var10) {
                var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9, this, var6, 4);
                var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9, this, var6, 4);
                var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9 + 1, this, var6, 4);
                var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9 + 1, this, var6, 4);
            } else {
                var1.setBlockWithMetadata(var2, var3, var4, this, var6, 4);
            }
        }
    }

    public boolean isSapling(World var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this && (var1.getBlockMetadata(var2, var3, var4) & 7) == var5;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return MathHelper.clamp(var1 & 7, 0, 5);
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
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return var1.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        this.tryGrow(var1, var3, var4, var5, var2);
    }
}

