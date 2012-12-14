package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    protected LadderBlock(int var1, int var2) {
        super(var1, var2, Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(var1.getBlockMetadata(var2, var3, var4));
    }

    public void updateShape(int var1) {
        int var2 = var1;
        float var3 = 0.125F;
        if (var2 == 2) {
            this.setShape(0.0F, 0.0F, 1.0F - var3, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 3) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var3);
        }

        if (var2 == 4) {
            this.setShape(1.0F - var3, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 5) {
            this.setShape(0.0F, 0.0F, 0.0F, var3, 1.0F, 1.0F);
        }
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
        return 8;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        if (var1.isSolidBlock(var2 - 1, var3, var4)) {
            return true;
        } else if (var1.isSolidBlock(var2 + 1, var3, var4)) {
            return true;
        } else {
            return var1.isSolidBlock(var2, var3, var4 - 1) ? true : var1.isSolidBlock(var2, var3, var4 + 1);
        }
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9;
        if ((var10 == 0 || var5 == 2) && var1.isSolidBlock(var2, var3, var4 + 1)) {
            var10 = 2;
        }

        if ((var10 == 0 || var5 == 3) && var1.isSolidBlock(var2, var3, var4 - 1)) {
            var10 = 3;
        }

        if ((var10 == 0 || var5 == 4) && var1.isSolidBlock(var2 + 1, var3, var4)) {
            var10 = 4;
        }

        if ((var10 == 0 || var5 == 5) && var1.isSolidBlock(var2 - 1, var3, var4)) {
            var10 = 5;
        }

        return var10;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        boolean var7 = false;
        if (var6 == 2 && var1.isSolidBlock(var2, var3, var4 + 1)) {
            var7 = true;
        }

        if (var6 == 3 && var1.isSolidBlock(var2, var3, var4 - 1)) {
            var7 = true;
        }

        if (var6 == 4 && var1.isSolidBlock(var2 + 1, var3, var4)) {
            var7 = true;
        }

        if (var6 == 5 && var1.isSolidBlock(var2 - 1, var3, var4)) {
            var7 = true;
        }

        if (!var7) {
            this.dropItems(var1, var2, var3, var4, var6, 0);
            var1.setBlock(var2, var3, var4, 0);
        }

        super.neighborChanged(var1, var2, var3, var4, var5);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }
}

