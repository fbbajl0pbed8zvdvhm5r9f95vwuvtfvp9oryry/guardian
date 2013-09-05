package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WheatBlock extends PlantBlock implements Fertilizable {
    @Environment(EnvType.CLIENT)
    private Sprite[] blockSprite;

    protected WheatBlock() {
        this.setTicksRandomly(true);
        float var1 = 0.5F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.disableStats();
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.FARMLAND;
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
                    if (var1.getBlockMetadata(var17, var3 - 1, var18) > 0) {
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

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getPlantItem() {
        return Items.WHEAT;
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
    public Item getDropItem(int var1, Random var2, int var3) {
        return var1 == 7 ? this.getPlantItem() : this.getSeedItem();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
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

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        return var1.getBlockMetadata(var2, var3, var4) != 7;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        this.growFully(var1, var3, var4, var5);
    }
}

