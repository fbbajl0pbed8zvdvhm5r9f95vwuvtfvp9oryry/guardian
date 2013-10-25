package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.BigTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class SaplingBlock extends PlantBlock implements Growable {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "roofed_oak"};
    private static final Texture[] TEXTURES = new Texture[VARIANTS.length];

    protected SaplingBlock() {
        float var1 = 0.4F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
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
        var2 &= 7;
        return TEXTURES[MathHelper.clamp(var2, 0, 5)];
    }

    public void method_4785(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            var1.method_4718(var2, var3, var4, var6 | 8, 4);
        } else {
            this.method_6509(var1, var2, var3, var4, var5);
        }
    }

    public void method_6509(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4) & 7;
        FoliageFeature var7 = var5.nextInt(10) == 0 ? new BigTreeFeature(true) : new JungleTreeFeature(true);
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
                        if (this.method_6508(var1, var2 + var8, var3, var4 + var9, 1)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9, 1)
                            && this.method_6508(var1, var2 + var8, var3, var4 + var9 + 1, 1)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 1)) {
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
                        if (this.method_6508(var1, var2 + var8, var3, var4 + var9, 3)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9, 3)
                            && this.method_6508(var1, var2 + var8, var3, var4 + var9 + 1, 3)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 3)) {
                            var7 = new GiantJungleTreeFeature(true, 10, 20, 3, 3);
                            var10 = true;
                            break label97;
                        }
                    }
                }

                if (!var10) {
                    var9 = 0;
                    var8 = 0;
                    var7 = new JungleTreeFeature(true, 4 + var5.nextInt(7), 3, 3, false);
                }
                break;
            case 4:
                var7 = new AcaciaTreeFeature(true);
                break;
            case 5:
                label114:
                for (var8 = 0; var8 >= -1; var8--) {
                    for (var9 = 0; var9 >= -1; var9--) {
                        if (this.method_6508(var1, var2 + var8, var3, var4 + var9, 5)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9, 5)
                            && this.method_6508(var1, var2 + var8, var3, var4 + var9 + 1, 5)
                            && this.method_6508(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 5)) {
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
            var1.setBlock(var2 + var8, var3, var4 + var9, var11, 0, 4);
            var1.setBlock(var2 + var8 + 1, var3, var4 + var9, var11, 0, 4);
            var1.setBlock(var2 + var8, var3, var4 + var9 + 1, var11, 0, 4);
            var1.setBlock(var2 + var8 + 1, var3, var4 + var9 + 1, var11, 0, 4);
        } else {
            var1.setBlock(var2, var3, var4, var11, 0, 4);
        }

        if (!var7.method_4028(var1, var5, var2 + var8, var3, var4 + var9)) {
            if (var10) {
                var1.setBlock(var2 + var8, var3, var4 + var9, this, var6, 4);
                var1.setBlock(var2 + var8 + 1, var3, var4 + var9, this, var6, 4);
                var1.setBlock(var2 + var8, var3, var4 + var9 + 1, this, var6, 4);
                var1.setBlock(var2 + var8 + 1, var3, var4 + var9 + 1, this, var6, 4);
            } else {
                var1.setBlock(var2, var3, var4, this, var6, 4);
            }
        }
    }

    public boolean method_6508(World var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this && (var1.getBlockData(var2, var3, var4) & 7) == var5;
    }

    @Override
    public int method_431(int var1) {
        return MathHelper.clamp(var1 & 7, 0, 5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
        var3.add(new ItemStack(var1, 1, 4));
        var3.add(new ItemStack(var1, 1, 5));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (int var2 = 0; var2 < TEXTURES.length; var2++) {
            TEXTURES[var2] = var1.registerTexture(this.getTextureName() + "_" + VARIANTS[var2]);
        }
    }

    @Override
    public boolean method_6460(World var1, int var2, int var3, int var4, boolean var5) {
        return true;
    }

    @Override
    public boolean method_6461(World var1, Random var2, int var3, int var4, int var5) {
        return var1.random.nextFloat() < 0.45;
    }

    @Override
    public void method_6462(World var1, Random var2, int var3, int var4, int var5) {
        this.method_4785(var1, var3, var4, var5, var2);
    }
}

