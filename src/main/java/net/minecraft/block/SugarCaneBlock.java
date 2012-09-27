package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class SugarCaneBlock extends Block {
    protected SugarCaneBlock(int var1, int var2) {
        super(var1, Material.PLANT);
        this.sprite = var2;
        float var3 = 0.375F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 1.0F, 0.5F + var3);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isAir(var2, var3 + 1, var4)) {
            int var6 = 1;

            while (var1.getBlock(var2, var3 - var6, var4) == this.id) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = var1.getBlockMetadata(var2, var3, var4);
                if (var7 == 15) {
                    var1.setBlock(var2, var3 + 1, var4, this.id);
                    var1.setBlockMetadata(var2, var3, var4, 0);
                } else {
                    var1.setBlockMetadata(var2, var3, var4, var7 + 1);
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3 - 1, var4);
        if (var5 == this.id) {
            return true;
        } else if (var5 != Block.GRASS.id && var5 != Block.DIRT.id && var5 != Block.SAND.id) {
            return false;
        } else if (var1.getMaterial(var2 - 1, var3 - 1, var4) == Material.WATER) {
            return true;
        } else if (var1.getMaterial(var2 + 1, var3 - 1, var4) == Material.WATER) {
            return true;
        } else {
            return var1.getMaterial(var2, var3 - 1, var4 - 1) == Material.WATER ? true : var1.getMaterial(var2, var3 - 1, var4 + 1) == Material.WATER;
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        this.tryBreak(var1, var2, var3, var4);
    }

    protected final void tryBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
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
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.REEDS.id;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.REEDS.id;
    }
}

