package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WheatBlock extends PlantBlock {
    @Environment(EnvType.CLIENT)
    private Sprite[] blockSprite;

    protected WheatBlock(int var1) {
        super(var1);
        this.setTicksRandomly(true);
        float var2 = 0.5F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.disableStats();
    }

    @Override
    protected boolean canBePlacedOn(int var1) {
        return var1 == Block.FARMLAND.id;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        super.tick(var1, var2, var3, var4, var5);
        if (var1.getRawBrightness(var2, var3 + 1, var4) >= 9) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if (var6 < 7) {
                float var7 = this.getGrowthSpeed(var1, var2, var3, var4);
                if (var5.nextInt((int)(25.0F / var7) + 1) == 0) {
                    var1.setBlockMetadata(var2, var3, var4, ++var6, 2);
                }
            }
        }
    }

    public void growFully(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) + MathHelper.nextInt(var1.random, 2, 5);
        if (var5 > 7) {
            var5 = 7;
        }

        var1.setBlockMetadata(var2, var3, var4, var5, 2);
    }

    private float getGrowthSpeed(World var1, int var2, int var3, int var4) {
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
                    if (var1.getBlockMetadata(var17, var3 - 1, var18) > 0) {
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
    public Sprite getSprite(int var1, int var2) {
        if (var2 < 0 || var2 > 7) {
            var2 = 7;
        }

        return this.blockSprite[var2];
    }

    @Override
    public int getRenderType() {
        return 6;
    }

    protected int getSeedItem() {
        return Item.WHEAT_SEEDS.id;
    }

    protected int getPlantItem() {
        return Item.WHEAT.id;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, 0);
        if (!var1.isMultiplayer) {
            if (var5 >= 7) {
                int var8 = 3 + var7;

                for (int var9 = 0; var9 < var8; var9++) {
                    if (var1.random.nextInt(15) <= var5) {
                        this.dropItem(var1, var2, var3, var4, new ItemStack(this.getSeedItem(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return var1 == 7 ? this.getPlantItem() : this.getSeedItem();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return this.getSeedItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.blockSprite = new Sprite[8];

        for (int var2 = 0; var2 < this.blockSprite.length; var2++) {
            this.blockSprite[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }
}

