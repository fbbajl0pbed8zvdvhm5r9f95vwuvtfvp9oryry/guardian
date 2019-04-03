package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public abstract class DispenseProjectileBehavior extends DispenseItemBehavior {
    @Override
    public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
        World world = iBlockSource.getWorld();
        IPosition iPosition = DispenserBlock.getDispensePos(iBlockSource);
        Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
        Dispensable dispensable = this.createProjectile(world, iPosition, itemStack);
        dispensable.dispense(direction.getOffsetX(), direction.getOffsetY() + 0.1F, direction.getOffsetZ(), this.getForce(), this.getVariation());
        world.addEntity((Entity)dispensable);
        itemStack.decrease(1);
        return itemStack;
    }

    @Override
    protected void playSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().m_19194712(1002, iBlockSource.getPos(), 0);
    }

    protected abstract Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack);

    protected float getVariation() {
        return 6.0F;
    }

    protected float getForce() {
        return 1.1F;
    }
}

