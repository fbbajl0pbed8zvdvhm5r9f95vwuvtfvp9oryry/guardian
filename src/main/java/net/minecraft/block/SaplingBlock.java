package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantTreeFeature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class SaplingBlock extends PlantBlock {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};
    private static final String[] SPRITE_NAMES = new String[]{"sapling", "sapling_spruce", "sapling_birch", "sapling_jungle"};
    @Environment(EnvType.CLIENT)
    private Sprite[] SPRITES;

    protected SaplingBlock(int var1) {
        super(var1);
        float var2 = 0.4F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var2 * 2.0F, 0.5F + var2);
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
        var2 &= 3;
        return this.SPRITES[var2];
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
        int var6 = var1.getBlockMetadata(var2, var3, var4) & 3;
        Feature var7 = null;
        int var8 = 0;
        int var9 = 0;
        boolean var10 = false;
        if (var6 == 1) {
            var7 = new SpruceTreeFeature(true);
        } else if (var6 == 2) {
            var7 = new BirchTreeFeature(true);
        } else if (var6 == 3) {
            for (var8 = 0; var8 >= -1; var8--) {
                for (var9 = 0; var9 >= -1; var9--) {
                    if (this.isSapling(var1, var2 + var8, var3, var4 + var9, 3)
                        && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9, 3)
                        && this.isSapling(var1, var2 + var8, var3, var4 + var9 + 1, 3)
                        && this.isSapling(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 3)) {
                        var7 = new GiantTreeFeature(true, 10 + var5.nextInt(20), 3, 3);
                        var10 = true;
                        break;
                    }
                }

                if (var7 != null) {
                    break;
                }
            }

            if (var7 == null) {
                var9 = 0;
                var8 = 0;
                var7 = new TreeFeature(true, 4 + var5.nextInt(7), 3, 3, false);
            }
        } else {
            var7 = new TreeFeature(true);
            if (var5.nextInt(10) == 0) {
                var7 = new LargeOakTreeFeature(true);
            }
        }

        if (var10) {
            var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9, 0, 0, 4);
            var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9, 0, 0, 4);
            var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9 + 1, 0, 0, 4);
            var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9 + 1, 0, 0, 4);
        } else {
            var1.setBlockWithMetadata(var2, var3, var4, 0, 0, 4);
        }

        if (!var7.place(var1, var5, var2 + var8, var3, var4 + var9)) {
            if (var10) {
                var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9, this.id, var6, 4);
                var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9, this.id, var6, 4);
                var1.setBlockWithMetadata(var2 + var8, var3, var4 + var9 + 1, this.id, var6, 4);
                var1.setBlockWithMetadata(var2 + var8 + 1, var3, var4 + var9 + 1, this.id, var6, 4);
            } else {
                var1.setBlockWithMetadata(var2, var3, var4, this.id, var6, 4);
            }
        }
    }

    public boolean isSapling(World var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this.id && (var1.getBlockMetadata(var2, var3, var4) & 3) == var5;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.SPRITES = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.SPRITES.length; var2++) {
            this.SPRITES[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
        }
    }
}

