package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class BoatDispenseItemBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultDispenseItemBehavior;
    private final Boat.Type type;
    private final boolean isChestBoat;

    public BoatDispenseItemBehavior(Boat.Type type) {
        this(type, false);
    }

    public BoatDispenseItemBehavior(Boat.Type type, boolean bl) {
        this.defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
        this.type = type;
        this.isChestBoat = bl;
    }

    public ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
        Direction direction = (Direction)blockSource.getBlockState().getValue(DispenserBlock.FACING);
        Level level = blockSource.getLevel();
        double d = blockSource.x() + (double)((float)direction.getStepX() * 1.125F);
        double e = blockSource.y() + (double)((float)direction.getStepY() * 1.125F);
        double f = blockSource.z() + (double)((float)direction.getStepZ() * 1.125F);
        BlockPos blockPos = blockSource.getPos().relative(direction);
        double i;
        if (level.getFluidState(blockPos).is(FluidTags.WATER)) {
            i = 1.0;
        } else {
            if (!level.getBlockState(blockPos).isAir() || !level.getFluidState(blockPos.below()).is(FluidTags.WATER)) {
                return this.defaultDispenseItemBehavior.dispense(blockSource, itemStack);
            }

            i = 0.0;
        }

        Boat boat = this.isChestBoat ? new ChestBoat(level, d, e + i, f) : new Boat(level, d, e + i, f);
        ((Boat)boat).setVariant(this.type);
        ((Boat)boat).setYRot(direction.toYRot());
        level.addFreshEntity((Entity)boat);
        itemStack.shrink(1);
        return itemStack;
    }

    protected void playSound(BlockSource blockSource) {
        blockSource.getLevel().levelEvent(1000, blockSource.getPos(), 0);
    }
}

