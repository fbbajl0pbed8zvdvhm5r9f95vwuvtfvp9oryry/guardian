package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class WheatBlock extends PlantBlock {
    protected WheatBlock(int var1, int var2) {
        super(var1, var2);
        this.sprite = var2;
        this.setTicksRandomly(true);
        float var3 = 0.5F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 0.25F, 0.5F + var3);
        this.setCreativeModeTab(null);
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
                    var1.setBlockMetadata(var2, var3, var4, ++var6);
                }
            }
        }
    }

    public void growFully(World var1, int var2, int var3, int var4) {
        var1.setBlockMetadata(var2, var3, var4, 7);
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

    @Override
    public int getSprite(int var1, int var2) {
        if (var2 < 0) {
            var2 = 7;
        }

        return this.sprite + var2;
    }

    @Override
    public int getRenderType() {
        return 6;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, 0);
        if (!var1.isMultiplayer) {
            int var8 = 3 + var7;

            for (int var9 = 0; var9 < var8; var9++) {
                if (var1.random.nextInt(15) <= var5) {
                    float var10 = 0.7F;
                    float var11 = var1.random.nextFloat() * var10 + (1.0F - var10) * 0.5F;
                    float var12 = var1.random.nextFloat() * var10 + (1.0F - var10) * 0.5F;
                    float var13 = var1.random.nextFloat() * var10 + (1.0F - var10) * 0.5F;
                    ItemEntity var14 = new ItemEntity(var1, var2 + var11, var3 + var12, var4 + var13, new ItemStack(Item.WHEAT_SEEDS));
                    var14.pickUpDelay = 10;
                    var1.addEntity(var14);
                }
            }
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return var1 == 7 ? Item.WHEAT.id : -1;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.WHEAT_SEEDS.id;
    }
}

