package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LadderBlock extends Block {
    protected LadderBlock() {
        super(Material.DECORATION);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.method_4175(var1.getBlockData(var2, var3, var4));
    }

    public void method_4175(int var1) {
        int var2 = var1;
        float var3 = 0.125F;
        if (var2 == 2) {
            this.setBoundingBox(0.0F, 0.0F, 1.0F - var3, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 3) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var3);
        }

        if (var2 == 4) {
            this.setBoundingBox(1.0F - var3, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, var3, 1.0F, 1.0F);
        }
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
        if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            return true;
        } else {
            return var1.getBlock(var2, var3, var4 - 1).isFullCube() ? true : var1.getBlock(var2, var3, var4 + 1).isFullCube();
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9;
        if ((var10 == 0 || var5 == 2) && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            var10 = 2;
        }

        if ((var10 == 0 || var5 == 3) && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            var10 = 3;
        }

        if ((var10 == 0 || var5 == 4) && var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            var10 = 4;
        }

        if ((var10 == 0 || var5 == 5) && var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            var10 = 5;
        }

        return var10;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        boolean var7 = false;
        if (var6 == 2 && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            var7 = true;
        }

        if (var6 == 3 && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            var7 = true;
        }

        if (var6 == 4 && var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            var7 = true;
        }

        if (var6 == 5 && var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            var7 = true;
        }

        if (!var7) {
            this.canStayPlaced(var1, var2, var3, var4, var6, 0);
            var1.method_4722(var2, var3, var4);
        }

        super.onNeighborUpdate(var1, var2, var3, var4, var5);
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }
}

