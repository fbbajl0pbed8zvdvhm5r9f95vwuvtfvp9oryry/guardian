package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SugarCaneBlock extends Block {
    protected SugarCaneBlock() {
        super(Material.PLANT);
        float var1 = 0.375F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 1.0F, 0.5F + var1);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getBlock(var2, var3 - 1, var4) == Blocks.REEDS || this.tryBreak(var1, var2, var3, var4)) {
            if (var1.isAir(var2, var3 + 1, var4)) {
                int var6 = 1;

                while (var1.getBlock(var2, var3 - var6, var4) == this) {
                    var6++;
                }

                if (var6 < 3) {
                    int var7 = var1.getBlockMetadata(var2, var3, var4);
                    if (var7 == 15) {
                        var1.setBlock(var2, var3 + 1, var4, this);
                        var1.setBlockMetadata(var2, var3, var4, 0, 4);
                    } else {
                        var1.setBlockMetadata(var2, var3, var4, var7 + 1, 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        if (var5 == this) {
            return true;
        } else if (var5 != Blocks.GRASS && var5 != Blocks.DIRT && var5 != Blocks.SAND) {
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
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        this.tryBreak(var1, var2, var3, var4);
    }

    protected final boolean tryBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return this.canBePlaced(var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.REEDS;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.REEDS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return var1.getBiome(var2, var4).getGrassColor(var2, var3, var4);
    }
}

