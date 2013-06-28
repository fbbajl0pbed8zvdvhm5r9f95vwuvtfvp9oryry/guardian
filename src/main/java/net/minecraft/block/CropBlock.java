package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CropBlock extends FlowerBlock {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5536;

    protected CropBlock(int var1) {
        super(var1);
        this.setTickRandomly(true);
        float var2 = 0.5F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setItemGroup(null);
        this.setStrength(0.0F);
        this.setBlockSoundGroup(GRASS_SOUND_GROUP);
        this.disableStats();
    }

    @Override
    protected boolean method_283(int var1) {
        return var1 == Block.FARMLAND.id;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        super.onTick(var1, var2, var3, var4, var5);
        if (var1.method_3720(var2, var3 + 1, var4) >= 9) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if (var6 < 7) {
                float var7 = this.method_294(var1, var2, var3, var4);
                if (var5.nextInt((int)(25.0F / var7) + 1) == 0) {
                    var1.method_4718(var2, var3, var4, ++var6, 2);
                }
            }
        }
    }

    public void method_293(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) + MathHelper.nextInt(var1.random, 2, 5);
        if (var5 > 7) {
            var5 = 7;
        }

        var1.method_4718(var2, var3, var4, var5, 2);
    }

    private float method_294(World var1, int var2, int var3, int var4) {
        float var5 = 1.0F;
        int var6 = var1.getBlock(var2, var3, var4 - 1);
        int var7 = var1.getBlock(var2, var3, var4 + 1);
        int var8 = var1.getBlock(var2 - 1, var3, var4);
        int var9 = var1.getBlock(var2 + 1, var3, var4);
        int var10 = var1.getBlock(var2 - 1, var3, var4 - 1);
        int var11 = var1.getBlock(var2 + 1, var3, var4 - 1);
        int var12 = var1.getBlock(var2 + 1, var3, var4 + 1);
        int var13 = var1.getBlock(var2 - 1, var3, var4 + 1);
        boolean var14 = var8 == this.id || var9 == this.id;
        boolean var15 = var6 == this.id || var7 == this.id;
        boolean var16 = var10 == this.id || var11 == this.id || var12 == this.id || var13 == this.id;

        for (int var17 = var2 - 1; var17 <= var2 + 1; var17++) {
            for (int var18 = var4 - 1; var18 <= var4 + 1; var18++) {
                int var19 = var1.getBlock(var17, var3 - 1, var18);
                float var20 = 0.0F;
                if (var19 == Block.FARMLAND.id) {
                    var20 = 1.0F;
                    if (var1.getBlockData(var17, var3 - 1, var18) > 0) {
                        var20 = 3.0F;
                    }
                }

                if (var17 != var2 || var18 != var4) {
                    var20 /= 4.0F;
                }

                var5 += var20;
            }
        }

        if (var16 || var14 && var15) {
            var5 /= 2.0F;
        }

        return var5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 < 0 || var2 > 7) {
            var2 = 7;
        }

        return this.field_5536[var2];
    }

    @Override
    public int getBlockType() {
        return 6;
    }

    protected int method_4164() {
        return Item.WHEAT_SEEDS.id;
    }

    protected int method_4165() {
        return Item.WHEAT.id;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, 0);
        if (!var1.isClient) {
            if (var5 >= 7) {
                int var8 = 3 + var7;

                for (int var9 = 0; var9 < var8; var9++) {
                    if (var1.random.nextInt(15) <= var5) {
                        this.method_422(var1, var2, var3, var4, new ItemStack(this.method_4164(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return var1 == 7 ? this.method_4165() : this.method_4164();
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return this.method_4164();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5536 = new Texture[8];

        for (int var2 = 0; var2 < this.field_5536.length; var2++) {
            this.field_5536[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }
}

