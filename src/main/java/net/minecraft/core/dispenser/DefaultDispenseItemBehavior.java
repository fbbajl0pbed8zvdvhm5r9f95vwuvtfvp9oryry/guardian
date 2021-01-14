package net.minecraft.core.dispenser;

import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class DefaultDispenseItemBehavior implements DispenseItemBehavior {
    @Override
    public final ItemStack dispense(BlockSource source, ItemStack stack) {
        ItemStack itemStack = this.execute(source, stack);
        this.playSound(source);
        this.playAnimation(source, source.getBlockState().getValue(DispenserBlock.FACING));
        return itemStack;
    }

    /**
     * Dispense the specified stack, play the dispense sound and spawn particles.
     */
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Position position = DispenserBlock.getDispensePosition(source);
        ItemStack itemStack = stack.split(1);
        spawnItem(source.getLevel(), itemStack, 6, direction, position);
        return stack;
    }

    public static void spawnItem(Level level, ItemStack stack, int speed, Direction facing, Position position) {
        double d = position.x();
        double e = position.y();
        double f = position.z();
        if (facing.getAxis() == Direction.Axis.Y) {
            e -= 0.125;
        } else {
            e -= 0.15625;
        }

        ItemEntity itemEntity = new ItemEntity(level, d, e, f, stack);
        double g = level.random.nextDouble() * 0.1 + 0.2;
        itemEntity.setDeltaMovement(
            level.random.nextGaussian() * 0.0075F * speed + facing.getStepX() * g,
            level.random.nextGaussian() * 0.0075F * speed + 0.2F,
            level.random.nextGaussian() * 0.0075F * speed + facing.getStepZ() * g
        );
        level.addFreshEntity(itemEntity);
    }

    /**
     * Play the dispense sound from the specified block.
     */
    protected void playSound(BlockSource source) {
        source.getLevel().levelEvent(1000, source.getPos(), 0);
    }

    /**
     * Order clients to display dispense particles from the specified block and facing.
     */
    protected void playAnimation(BlockSource source, Direction facing) {
        source.getLevel().levelEvent(2000, source.getPos(), facing.get3DDataValue());
    }
}

