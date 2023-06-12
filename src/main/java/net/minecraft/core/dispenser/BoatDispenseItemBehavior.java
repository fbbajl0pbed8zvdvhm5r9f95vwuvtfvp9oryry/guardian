package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class BoatDispenseItemBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
    private final Boat.Type type;
    private final boolean isChestBoat;

    public BoatDispenseItemBehavior(Boat.Type type) {
        this(type, false);
    }

    public BoatDispenseItemBehavior(Boat.Type type, boolean isChestBoat) {
        this.type = type;
        this.isChestBoat = isChestBoat;
    }

    /**
     * Dispense the specified stack, play the dispense sound, and spawn particles.
     */
    @Override
    public ItemStack execute(BlockSource source, ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Level level = source.getLevel();
        double d = 0.5625 + EntityType.BOAT.getWidth() / 2.0;
        double e = source.x() + direction.getStepX() * d;
        double f = source.y() + direction.getStepY() * 1.125F;
        double g = source.z() + direction.getStepZ() * d;
        BlockPos blockPos = source.getPos().relative(direction);
        double h;
        if (level.getFluidState(blockPos).is(FluidTags.WATER)) {
            h = 1.0;
        } else {
            if (!level.getBlockState(blockPos).isAir() || !level.getFluidState(blockPos.below()).is(FluidTags.WATER)) {
                return this.defaultDispenseItemBehavior.dispense(source, stack);
            }

            h = 0.0;
        }

        Boat boat = this.isChestBoat ? new ChestBoat(level, e, f + h, g) : new Boat(level, e, f + h, g);
        boat.setVariant(this.type);
        boat.setYRot(direction.toYRot());
        level.addFreshEntity(boat);
        stack.shrink(1);
        return stack;
    }

    /**
     * Play the dispense sound from the specified block.
     */
    @Override
    protected void playSound(BlockSource source) {
        source.getLevel().levelEvent(1000, source.getPos(), 0);
    }
}

