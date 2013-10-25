package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class SugarCaneBlock extends Block {
    protected SugarCaneBlock() {
        super(Material.PLANT);
        float var1 = 0.375F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 1.0F, 0.5F + var1);
        this.setTickRandomly(true);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getBlock(var2, var3 - 1, var4) == Blocks.SUGARCANE || this.method_379(var1, var2, var3, var4)) {
            if (var1.isAir(var2, var3 + 1, var4)) {
                int var6 = 1;

                while (var1.getBlock(var2, var3 - var6, var4) == this) {
                    var6++;
                }

                if (var6 < 3) {
                    int var7 = var1.getBlockData(var2, var3, var4);
                    if (var7 == 15) {
                        var1.method_4719(var2, var3 + 1, var4, this);
                        var1.method_4718(var2, var3, var4, 0, 4);
                    } else {
                        var1.method_4718(var2, var3, var4, var7 + 1, 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        if (var5 == this) {
            return true;
        } else if (var5 != Blocks.GRASS && var5 != Blocks.DIRT && var5 != Blocks.field_7431) {
            return false;
        } else if (var1.getBlock(var2 - 1, var3 - 1, var4).getMaterial() == Material.WATER) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3 - 1, var4).getMaterial() == Material.WATER) {
            return true;
        } else {
            return var1.getBlock(var2, var3 - 1, var4 - 1).getMaterial() == Material.WATER
                ? true
                : var1.getBlock(var2, var3 - 1, var4 + 1).getMaterial() == Material.WATER;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        this.method_379(var1, var2, var3, var4);
    }

    protected final boolean method_379(World var1, int var2, int var3, int var4) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return this.canPlaceBlockAt(var1, var2, var3, var4);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.SUGARCANE;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.SUGARCANE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return var1.getBiome(var2, var4).method_6425(var2, var3, var4);
    }
}

