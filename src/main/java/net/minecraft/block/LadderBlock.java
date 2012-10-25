package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LadderBlock extends Block {
    protected LadderBlock(int var1, int var2) {
        super(var1, var2, Material.DECORATION);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.125F;
        if (var5 == 2) {
            this.setBoundingBox(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        }

        if (var5 == 3) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        }

        if (var5 == 4) {
            this.setBoundingBox(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var5 == 5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        }

        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.125F;
        if (var5 == 2) {
            this.setBoundingBox(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        }

        if (var5 == 3) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        }

        if (var5 == 4) {
            this.setBoundingBox(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var5 == 5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        }

        return super.getRenderBoundingBox(var1, var2, var3, var4);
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
        return 8;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        if (var1.isBlockSolid(var2 - 1, var3, var4)) {
            return true;
        } else if (var1.isBlockSolid(var2 + 1, var3, var4)) {
            return true;
        } else {
            return var1.isBlockSolid(var2, var3, var4 - 1) ? true : var1.isBlockSolid(var2, var3, var4 + 1);
        }
    }

    @Override
    public void method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        int var9 = var1.getBlockData(var2, var3, var4);
        if ((var9 == 0 || var5 == 2) && var1.isBlockSolid(var2, var3, var4 + 1)) {
            var9 = 2;
        }

        if ((var9 == 0 || var5 == 3) && var1.isBlockSolid(var2, var3, var4 - 1)) {
            var9 = 3;
        }

        if ((var9 == 0 || var5 == 4) && var1.isBlockSolid(var2 + 1, var3, var4)) {
            var9 = 4;
        }

        if ((var9 == 0 || var5 == 5) && var1.isBlockSolid(var2 - 1, var3, var4)) {
            var9 = 5;
        }

        var1.method_3672(var2, var3, var4, var9);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        boolean var7 = false;
        if (var6 == 2 && var1.isBlockSolid(var2, var3, var4 + 1)) {
            var7 = true;
        }

        if (var6 == 3 && var1.isBlockSolid(var2, var3, var4 - 1)) {
            var7 = true;
        }

        if (var6 == 4 && var1.isBlockSolid(var2 + 1, var3, var4)) {
            var7 = true;
        }

        if (var6 == 5 && var1.isBlockSolid(var2 - 1, var3, var4)) {
            var7 = true;
        }

        if (!var7) {
            this.canStayPlaced(var1, var2, var3, var4, var6, 0);
            var1.method_3690(var2, var3, var4, 0);
        }

        super.onNeighborUpdate(var1, var2, var3, var4, var5);
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }
}

