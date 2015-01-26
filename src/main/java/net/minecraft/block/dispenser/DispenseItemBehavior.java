package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class DispenseItemBehavior implements DispenseBehavior {
    @Override
    public final ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
        ItemStack itemStack2 = this.dispenseItem(iBlockSource, itemStack);
        this.playSound(iBlockSource);
        this.doWorldEvent(iBlockSource, DispenserBlock.getDirection(iBlockSource.getBlockMetadata()));
        return itemStack2;
    }

    protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
        Direction direction = DispenserBlock.getDirection(iBlockSource.getBlockMetadata());
        IPosition iPosition = DispenserBlock.getDispensePos(iBlockSource);
        ItemStack itemStack2 = itemStack.split(1);
        spawnItem(iBlockSource.getWorld(), itemStack2, 6, direction, iPosition);
        return itemStack;
    }

    public static void spawnItem(World world, ItemStack itemStack, int i, Direction direction, IPosition iPosition) {
        double d = iPosition.getX();
        double e = iPosition.getY();
        double f = iPosition.getZ();
        if (direction.getAxis() == Direction.Axis.Y) {
            e -= 0.125;
        } else {
            e -= 0.15625;
        }

        ItemEntity itemEntity = new ItemEntity(world, d, e, f, itemStack);
        double g = world.random.nextDouble() * 0.1 + 0.2;
        itemEntity.velocityX = direction.getOffsetX() * g;
        itemEntity.velocityY = 0.2F;
        itemEntity.velocityZ = direction.getOffsetZ() * g;
        itemEntity.velocityX = itemEntity.velocityX + world.random.nextGaussian() * 0.0075F * i;
        itemEntity.velocityY = itemEntity.velocityY + world.random.nextGaussian() * 0.0075F * i;
        itemEntity.velocityZ = itemEntity.velocityZ + world.random.nextGaussian() * 0.0075F * i;
        world.addEntity(itemEntity);
    }

    protected void playSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().doEvent(1000, iBlockSource.getPos(), 0);
    }

    protected void doWorldEvent(IBlockSource iBlockSource, Direction direction) {
        iBlockSource.getWorld().doEvent(2000, iBlockSource.getPos(), this.toInt(direction));
    }

    private int toInt(Direction direction) {
        return direction.getOffsetX() + 1 + (direction.getOffsetZ() + 1) * 3;
    }
}

