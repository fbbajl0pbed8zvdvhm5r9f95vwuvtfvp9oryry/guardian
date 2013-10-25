package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class StemBlock extends PlantBlock implements Growable {
    private final Block mainBlock;
    @Environment(EnvType.CLIENT)
    private Texture field_5602;

    protected StemBlock(Block var1) {
        this.mainBlock = var1;
        this.setTickRandomly(true);
        float var2 = 0.125F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setItemGroup(null);
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.FARMLAND;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        super.onTick(var1, var2, var3, var4, var5);
        if (var1.method_3720(var2, var3 + 1, var4) >= 9) {
            float var6 = this.method_386(var1, var2, var3, var4);
            if (var5.nextInt((int)(25.0F / var6) + 1) == 0) {
                int var7 = var1.getBlockData(var2, var3, var4);
                if (var7 < 7) {
                    var1.method_4718(var2, var3, var4, ++var7, 2);
                } else {
                    if (var1.getBlock(var2 - 1, var3, var4) == this.mainBlock) {
                        return;
                    }

                    if (var1.getBlock(var2 + 1, var3, var4) == this.mainBlock) {
                        return;
                    }

                    if (var1.getBlock(var2, var3, var4 - 1) == this.mainBlock) {
                        return;
                    }

                    if (var1.getBlock(var2, var3, var4 + 1) == this.mainBlock) {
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

                    Block var11 = var1.getBlock(var9, var3 - 1, var10);
                    if (var1.getBlock(var9, var3, var10).material == Material.AIR
                        && (var11 == Blocks.FARMLAND || var11 == Blocks.DIRT || var11 == Blocks.GRASS)) {
                        var1.method_4719(var9, var3, var10, this.mainBlock);
                    }
                }
            }
        }
    }

    public void method_385(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) + MathHelper.nextInt(var1.random, 2, 5);
        if (var5 > 7) {
            var5 = 7;
        }

        var1.method_4718(var2, var3, var4, var5, 2);
    }

    private float method_386(World var1, int var2, int var3, int var4) {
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
                Block var19 = var1.getBlock(var17, var3 - 1, var18);
                float var20 = 0.0F;
                if (var19 == Blocks.FARMLAND) {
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
    public int method_459(int var1) {
        int var2 = var1 * 32;
        int var3 = 255 - var1 * 8;
        int var4 = var1 * 4;
        return var2 << 16 | var3 << 8 | var4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return this.method_459(var1.getBlockData(var2, var3, var4));
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.125F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.boundingBoxMaxY = (var1.getBlockData(var2, var3, var4) * 2 + 2) / 16.0F;
        float var5 = 0.125F;
        this.setBoundingBox(0.5F - var5, 0.0F, 0.5F - var5, 0.5F + var5, (float)this.boundingBoxMaxY, 0.5F + var5);
    }

    @Override
    public int getBlockType() {
        return 19;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        if (!var1.isClient) {
            Item var8 = null;
            if (this.mainBlock == Blocks.PUMPKIN) {
                var8 = Items.PUMPKIN_SEEDS;
            }

            if (this.mainBlock == Blocks.MELON_BLOCK) {
                var8 = Items.MELON_SEEDS;
            }

            for (int var9 = 0; var9 < 3; var9++) {
                if (var1.random.nextInt(15) <= var5) {
                    this.method_422(var1, var2, var3, var4, new ItemStack(var8));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public int method_384(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 < 7) {
            return -1;
        } else if (var1.getBlock(var2 - 1, var3, var4) == this.mainBlock) {
            return 0;
        } else if (var1.getBlock(var2 + 1, var3, var4) == this.mainBlock) {
            return 1;
        } else if (var1.getBlock(var2, var3, var4 - 1) == this.mainBlock) {
            return 2;
        } else {
            return var1.getBlock(var2, var3, var4 + 1) == this.mainBlock ? 3 : -1;
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        if (this.mainBlock == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.mainBlock == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : Item.byRawId(0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_disconnected");
        this.field_5602 = var1.registerTexture(this.getTextureName() + "_connected");
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4786() {
        return this.field_5602;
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
        this.method_385(var1, var3, var4, var5);
    }
}

