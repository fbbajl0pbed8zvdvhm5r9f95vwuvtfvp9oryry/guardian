package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LilyPadBlock extends FlowerBlock {
    protected LilyPadBlock(int var1, int var2) {
        super(var1, var2);
        float var3 = 0.5F;
        float var4 = 0.015625F;
        this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public int getBlockType() {
        return 23;
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        if (var7 == null || !(var7 instanceof BoatEntity)) {
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return Box.getLocalPool()
            .getOrCreate(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + this.boundingBoxMaxY,
                var4 + this.boundingBoxMaxZ
            );
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return 2129968;
    }

    @Override
    protected boolean method_283(int var1) {
        return var1 == Block.WATER.id;
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return var3 >= 0 && var3 < 256 ? var1.getMaterial(var2, var3 - 1, var4) == Material.WATER && var1.getBlockData(var2, var3 - 1, var4) == 0 : false;
    }
}

