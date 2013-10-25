package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CropBlock extends PlantBlock implements Growable {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5536;

    protected CropBlock() {
        this.setTickRandomly(true);
        float var1 = 0.5F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setItemGroup(null);
        this.setStrength(0.0F);
        this.setBlockSoundGroup(GRASS_SOUND_GROUP);
        this.disableStats();
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.FARMLAND;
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
        Block var6 = var1.getBlock(var2, var3, var4 - 1);
        Block var7 = var1.getBlock(var2, var3, var4 + 1);
        Block var8 = var1.getBlock(var2 - 1, var3, var4);
        Block var9 = var1.getBlock(var2 + 1, var3, var4);
        Block var10 = var1.getBlock(var2 - 1, var3, var4 - 1);
        Block var11 = var1.getBlock(var2 + 1, var3, var4 - 1);
        Block var12 = var1.getBlock(var2 + 1, var3, var4 + 1);
        Block var13 = var1.getBlock(var2 - 1, var3, var4 + 1);
        boolean var14 = var8 == this || var9 == this;
        boolean var15 = var6 == this || var7 == this;
        boolean var16 = var10 == this || var11 == this || var12 == this || var13 == this;

        for (int var17 = var2 - 1; var17 <= var2 + 1; var17++) {
            for (int var18 = var4 - 1; var18 <= var4 + 1; var18++) {
                float var19 = 0.0F;
                if (var1.getBlock(var17, var3 - 1, var18) == Blocks.FARMLAND) {
                    var19 = 1.0F;
                    if (var1.getBlockData(var17, var3 - 1, var18) > 0) {
                        var19 = 3.0F;
                    }
                }

                if (var17 != var2 || var18 != var4) {
                    var19 /= 4.0F;
                }

                var5 += var19;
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

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getHarvestItem() {
        return Items.WHEAT;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, 0);
        if (!var1.isClient) {
            if (var5 >= 7) {
                int var8 = 3 + var7;

                for (int var9 = 0; var9 < var8; var9++) {
                    if (var1.random.nextInt(15) <= var5) {
                        this.method_422(var1, var2, var3, var4, new ItemStack(this.getSeedItem(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return var1 == 7 ? this.getHarvestItem() : this.getSeedItem();
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return this.getSeedItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5536 = new Texture[8];

        for (int var2 = 0; var2 < this.field_5536.length; var2++) {
            this.field_5536[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }

    @Override
    public boolean method_6460(World var1, int var2, int var3, int var4, boolean var5) {
        return var1.getBlockData(var2, var3, var4) != 7;
    }

    @Override
    public boolean method_6461(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void method_6462(World var1, Random var2, int var3, int var4, int var5) {
        this.method_293(var1, var3, var4, var5);
    }
}

