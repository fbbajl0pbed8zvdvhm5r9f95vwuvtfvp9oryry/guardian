package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LilyPadBlock extends PlantBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("rot0", "rot1", "rot2", "rot3");

    protected LilyPadBlock() {
        float var1 = 0.5F;
        float var2 = 0.015625F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        if (var5 == null || !(var5 instanceof BoatEntity)) {
            super.addCollisions(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
        );
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        return 2129968;
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.WATER;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        return var2.getY() >= 0 && var2.getY() < 256
            ? var1.getBlock(var2.down()).getMaterial() == Material.WATER && var1.getBlockMetadata(var2.down()) == 0
            : false;
    }
}

