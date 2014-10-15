package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;

public class HayBlock extends AxisBlock {
    public HayBlock() {
        super(Material.GRASS, MapColor.YELLOW);
        this.setDefaultState(this.stateDefinition.any().set(AXIS, Direction__Axis.Y));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction__Axis var2 = Direction__Axis.Y;
        int var3 = var1 & 12;
        if (var3 == 4) {
            var2 = Direction__Axis.X;
        } else if (var3 == 8) {
            var2 = Direction__Axis.Z;
        }

        return this.defaultState().set(AXIS, var2);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        Direction__Axis var3 = (Direction__Axis)var1.get(AXIS);
        if (var3 == Direction__Axis.X) {
            var2 |= 4;
        } else if (var3 == Direction__Axis.Z) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, 0);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(AXIS, var3.getAxis());
    }
}

