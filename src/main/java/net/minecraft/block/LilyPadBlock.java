package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LilyPadBlock extends PlantBlock {
    protected LilyPadBlock() {
        float var1 = 0.5F;
        float var2 = 0.015625F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        if (var6 == null || !(var6 instanceof BoatEntity)) {
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return new Box(
            var2.getX() + this.boundingBoxMinX,
            var2.getY() + this.boundingBoxMinY,
            var2.getZ() + this.boundingBoxMinZ,
            var2.getX() + this.boundingBoxMaxX,
            var2.getY() + this.boundingBoxMaxY,
            var2.getZ() + this.boundingBoxMaxZ
        );
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return 2129968;
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.WATER;
    }

    @Override
    public boolean canPlantAt(World var1, BlockPos var2, BlockState var3) {
        if (var2.getY() >= 0 && var2.getY() < 256) {
            BlockState var4 = var1.getBlockState(var2.down());
            return var4.getBlock().getMaterial() == Material.WATER && (Integer)var4.get(AbstractFluidBlock.LEVEL) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int getData(BlockState var1) {
        return 0;
    }
}

