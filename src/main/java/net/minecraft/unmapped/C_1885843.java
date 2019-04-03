package net.minecraft.unmapped;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class C_1885843 extends DispenseItemBehavior {
    private final DispenseItemBehavior f_1417639 = new DispenseItemBehavior();
    private final BoatEntity.Type f_7567665;

    public C_1885843(BoatEntity.Type type) {
        this.f_7567665 = type;
    }

    @Override
    public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
        Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
        World world = iBlockSource.getWorld();
        double d = iBlockSource.getX() + direction.getOffsetX() * 1.125F;
        double e = iBlockSource.getY() + direction.getOffsetY() * 1.125F;
        double f = iBlockSource.getZ() + direction.getOffsetZ() * 1.125F;
        BlockPos blockPos = iBlockSource.getPos().offset(direction);
        double g;
        if (world.getFluidState(blockPos).is(FluidTags.WATER)) {
            g = 1.0;
        } else {
            if (!world.getBlockState(blockPos).isAir() || !world.getFluidState(blockPos.down()).is(FluidTags.WATER)) {
                return this.f_1417639.dispense(iBlockSource, itemStack);
            }

            g = 0.0;
        }

        BoatEntity boatEntity = new BoatEntity(world, d, e + g, f);
        boatEntity.setType(this.f_7567665);
        boatEntity.yaw = direction.getRotation();
        world.addEntity(boatEntity);
        itemStack.decrease(1);
        return itemStack;
    }

    @Override
    protected void playSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().m_5097261(1000, iBlockSource.getPos(), 0);
    }
}

