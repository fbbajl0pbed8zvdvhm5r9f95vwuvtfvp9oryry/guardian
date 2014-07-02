package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LilyPadBlock extends PlantBlock {
    protected static final DirectionProperty f_41447956 = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    protected LilyPadBlock() {
        float var1 = 0.5F;
        float var2 = 0.015625F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        int var4 = var3.getX();
        int var5 = var3.getY();
        int var6 = var3.getZ();
        long var7 = var4 * 3129871 ^ var6 * 116129781L ^ var5;
        var7 = var7 * var7 * 42317861L + var7 * 11L;
        return var1.set(f_41447956, Direction.byIdHorizontal((int)(var7 >> 16 & 3L)));
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        if (var6 == null || !(var6 instanceof BoatEntity)) {
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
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
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return 2129968;
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.WATER;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        if (var2.getY() >= 0 && var2.getY() < 256) {
            BlockState var4 = var1.getBlockState(var2.down());
            return var4.getBlock().getMaterial() == Material.WATER && (Integer)var4.get(LiquidBlock.LEVEL) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, f_41447956);
    }
}

