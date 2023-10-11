package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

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
        Direction direction = (Direction)blockSource.state().getValue(DispenserBlock.FACING);
        ServerLevel serverLevel = blockSource.level();
        Vec3 vec3 = blockSource.center();
        double d = 0.5625 + (double)EntityType.BOAT.getWidth() / 2.0;
        double e = vec3.x() + (double)direction.getStepX() * d;
        double f = vec3.y() + (double)((float)direction.getStepY() * 1.125F);
        double g = vec3.z() + (double)direction.getStepZ() * d;
        BlockPos blockPos = blockSource.pos().relative(direction);
        double j;
        if (serverLevel.getFluidState(blockPos).is(FluidTags.WATER)) {
            j = 1.0;
        } else {
            if (!serverLevel.getBlockState(blockPos).isAir() || !serverLevel.getFluidState(blockPos.below()).is(FluidTags.WATER)) {
                return this.defaultDispenseItemBehavior.dispense(blockSource, itemStack);
            }

            j = 0.0;
        }

        Boat boat = this.isChestBoat ? new ChestBoat(serverLevel, e, f + j, g) : new Boat(serverLevel, e, f + j, g);
        EntityType.createDefaultStackConfig(serverLevel, itemStack, (Player)null).accept(boat);
        ((Boat)boat).setVariant(this.type);
        ((Boat)boat).setYRot(direction.toYRot());
        serverLevel.addFreshEntity((Entity)boat);
        itemStack.shrink(1);
        return itemStack;
    }

    protected void playSound(BlockSource blockSource) {
        blockSource.level().levelEvent(1000, blockSource.pos(), 0);
    }
}

