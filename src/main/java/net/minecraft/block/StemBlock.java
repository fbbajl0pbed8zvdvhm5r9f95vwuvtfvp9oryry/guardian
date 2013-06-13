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
import net.minecraft.world.WorldView;

public class StemBlock extends PlantBlock {
    private final Block plant;
    @Environment(EnvType.CLIENT)
    private Sprite connectedSprite;

    protected StemBlock(int var1, Block var2) {
        super(var1);
        this.plant = var2;
        this.setTicksRandomly(true);
        float var3 = 0.125F;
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
            float var6 = this.getGrowthChance(var1, var2, var3, var4);
            if (var5.nextInt((int)(25.0F / var6) + 1) == 0) {
                int var7 = var1.getBlockMetadata(var2, var3, var4);
                if (var7 < 7) {
                    var1.setBlockMetadata(var2, var3, var4, ++var7, 2);
                } else {
                    if (var1.getBlock(var2 - 1, var3, var4) == this.plant.id) {
                        return;
                    }

                    if (var1.getBlock(var2 + 1, var3, var4) == this.plant.id) {
                        return;
                    }

                    if (var1.getBlock(var2, var3, var4 - 1) == this.plant.id) {
                        return;
                    }

                    if (var1.getBlock(var2, var3, var4 + 1) == this.plant.id) {
                        return;
                    }

                    int var8 = var5.nextInt(4);
                    int var9 = var2;
                    int var10 = var4;
                    if (var8 == 0) {
                        var9--;
                    }

                    if (var8 == 1) {
                        var9++;
                    }

                    if (var8 == 2) {
                        var10--;
                    }

                    if (var8 == 3) {
                        var10++;
                    }

                    int var11 = var1.getBlock(var9, var3 - 1, var10);
                    if (var1.getBlock(var9, var3, var10) == 0 && (var11 == Block.FARMLAND.id || var11 == Block.DIRT.id || var11 == Block.GRASS.id)) {
                        var1.setBlock(var9, var3, var10, this.plant.id);
                    }
                }
            }
        }
    }

    public void grow(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) + MathHelper.nextInt(var1.random, 2, 5);
        if (var5 > 7) {
            var5 = 7;
        }

        var1.setBlockMetadata(var2, var3, var4, var5, 2);
    }

    private float getGrowthChance(World var1, int var2, int var3, int var4) {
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
    public int getColor(int var1) {
        int var2 = var1 * 32;
        int var3 = 255 - var1 * 8;
        int var4 = var1 * 4;
        return var2 << 16 | var3 << 8 | var4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return this.getColor(var1.getBlockMetadata(var2, var3, var4));
    }

    @Override
    public void resetShape() {
        float var1 = 0.125F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.maxY = (var1.getBlockMetadata(var2, var3, var4) * 2 + 2) / 16.0F;
        float var5 = 0.125F;
        this.setShape(0.5F - var5, 0.0F, 0.5F - var5, 0.5F + var5, (float)this.maxY, 0.5F + var5);
    }

    @Override
    public int getRenderType() {
        return 19;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, var7);
        if (!var1.isMultiplayer) {
            Item var8 = null;
            if (this.plant == Block.PUMPKIN) {
                var8 = Item.PUMPKIN_SEEDS;
            }

            if (this.plant == Block.MELON_BLOCK) {
                var8 = Item.MELON_SEEDS;
            }

            for (int var9 = 0; var9 < 3; var9++) {
                if (var1.random.nextInt(15) <= var5) {
                    this.dropItem(var1, var2, var3, var4, new ItemStack(var8));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public int getConnectDirection(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (var5 < 7) {
            return -1;
        } else if (var1.getBlock(var2 - 1, var3, var4) == this.plant.id) {
            return 0;
        } else if (var1.getBlock(var2 + 1, var3, var4) == this.plant.id) {
            return 1;
        } else if (var1.getBlock(var2, var3, var4 - 1) == this.plant.id) {
            return 2;
        } else {
            return var1.getBlock(var2, var3, var4 + 1) == this.plant.id ? 3 : -1;
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return -1;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        if (this.plant == Block.PUMPKIN) {
            return Item.PUMPKIN_SEEDS.id;
        } else {
            return this.plant == Block.MELON_BLOCK ? Item.MELON_SEEDS.id : 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_disconnected");
        this.connectedSprite = var1.registerSprite(this.getSpriteName() + "_connected");
    }

    @Environment(EnvType.CLIENT)
    public Sprite getConnectedSprite() {
        return this.connectedSprite;
    }
}

