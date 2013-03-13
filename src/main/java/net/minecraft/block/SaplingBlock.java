package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractGiantTreeFeature;
import net.minecraft.world.gen.feature.BigTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class SaplingBlock extends FlowerBlock {
    public static final String[] field_319 = new String[]{"oak", "spruce", "birch", "jungle"};
    private static final String[] field_5598 = new String[]{"sapling", "sapling_spruce", "sapling_birch", "sapling_jungle"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5599;

    protected SaplingBlock(int var1) {
        super(var1);
        float var2 = 0.4F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var2 * 2.0F, 0.5F + var2);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            super.onTick(var1, var2, var3, var4, var5);
            if (var1.method_3720(var2, var3 + 1, var4) >= 9 && var5.nextInt(7) == 0) {
                this.method_4785(var1, var2, var3, var4, var5);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        var2 &= 3;
        return this.field_5599[var2];
    }

    public void method_4785(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            var1.method_4718(var2, var3, var4, var6 | 8, 4);
        } else {
            this.method_382(var1, var2, var3, var4, var5);
        }
    }

    public void method_382(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4) & 3;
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
                    if (this.method_383(var1, var2 + var8, var3, var4 + var9, 3)
                        && this.method_383(var1, var2 + var8 + 1, var3, var4 + var9, 3)
                        && this.method_383(var1, var2 + var8, var3, var4 + var9 + 1, 3)
                        && this.method_383(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 3)) {
                        var7 = new AbstractGiantTreeFeature(true, 10 + var5.nextInt(20), 3, 3);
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
                var7 = new JungleTreeFeature(true, 4 + var5.nextInt(7), 3, 3, false);
            }
        } else {
            var7 = new JungleTreeFeature(true);
            if (var5.nextInt(10) == 0) {
                var7 = new BigTreeFeature(true);
            }
        }

        if (var10) {
            var1.method_4721(var2 + var8, var3, var4 + var9, 0, 0, 4);
            var1.method_4721(var2 + var8 + 1, var3, var4 + var9, 0, 0, 4);
            var1.method_4721(var2 + var8, var3, var4 + var9 + 1, 0, 0, 4);
            var1.method_4721(var2 + var8 + 1, var3, var4 + var9 + 1, 0, 0, 4);
        } else {
            var1.method_4721(var2, var3, var4, 0, 0, 4);
        }

        if (!var7.method_4028(var1, var5, var2 + var8, var3, var4 + var9)) {
            if (var10) {
                var1.method_4721(var2 + var8, var3, var4 + var9, this.id, var6, 4);
                var1.method_4721(var2 + var8 + 1, var3, var4 + var9, this.id, var6, 4);
                var1.method_4721(var2 + var8, var3, var4 + var9 + 1, this.id, var6, 4);
                var1.method_4721(var2 + var8 + 1, var3, var4 + var9 + 1, this.id, var6, 4);
            } else {
                var1.method_4721(var2, var3, var4, this.id, var6, 4);
            }
        }
    }

    public boolean method_383(World var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this.id && (var1.getBlockData(var2, var3, var4) & 3) == var5;
    }

    @Override
    public int method_431(int var1) {
        return var1 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5599 = new Texture[field_5598.length];

        for (int var2 = 0; var2 < this.field_5599.length; var2++) {
            this.field_5599[var2] = var1.registerTexture(field_5598[var2]);
        }
    }
}

