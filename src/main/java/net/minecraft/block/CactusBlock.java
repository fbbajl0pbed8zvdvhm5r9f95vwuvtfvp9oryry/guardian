package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CactusBlock extends Block {
    protected CactusBlock(int var1, int var2) {
        super(var1, var2, Material.CACTUS);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isAir(var2, var3 + 1, var4)) {
            int var6 = 1;

            while (var1.getBlock(var2, var3 - var6, var4) == this.id) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = var1.getBlockData(var2, var3, var4);
                if (var7 == 15) {
                    var1.method_3690(var2, var3 + 1, var4, this.id);
                    var1.method_3672(var2, var3, var4, 0);
                } else {
                    var1.method_3672(var2, var3, var4, var7 + 1);
                }
            }
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.getLocalPool().getOrCreate(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1 - var5, var4 + 1 - var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.getLocalPool().getOrCreate(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1, var4 + 1 - var5);
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439 - 1;
        } else {
            return var1 == 0 ? this.field_439 + 1 : this.field_439;
        }
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 13;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return !super.canPlaceBlockAt(var1, var2, var3, var4) ? false : this.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        if (var1.getMaterial(var2 - 1, var3, var4).isSolid()) {
            return false;
        }

        if (var1.getMaterial(var2 + 1, var3, var4).isSolid()) {
            return false;
        }

        if (var1.getMaterial(var2, var3, var4 - 1).isSolid()) {
            return false;
        }

        if (var1.getMaterial(var2, var3, var4 + 1).isSolid()) {
            return false;
        }

        int var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 == Block.CACTUS.id || var5 == Block.SAND_BLOCK.id;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.damage(DamageSource.CACTUS, 1);
    }
}

