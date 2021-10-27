package net.minecraft.world.entity.ai.goal;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;

public class TryFindWaterGoal extends Goal {
    private final PathfinderMob mob;

    public TryFindWaterGoal(PathfinderMob pathfinderMob) {
        this.mob = pathfinderMob;
    }

    public boolean canUse() {
        return this.mob.isOnGround() && !this.mob.level.getFluidState(this.mob.blockPosition()).is((Tag)FluidTags.WATER);
    }

    public void start() {
        BlockPos blockPos = null;
        Iterable<BlockPos> iterable = BlockPos.betweenClosed(Mth.floor(this.mob.getX() - 2.0), Mth.floor(this.mob.getY() - 2.0), Mth.floor(this.mob.getZ() - 2.0), Mth.floor(this.mob.getX() + 2.0), this.mob.getBlockY(), Mth.floor(this.mob.getZ() + 2.0));
        Iterator var3 = iterable.iterator();

        while(var3.hasNext()) {
            BlockPos blockPos2 = (BlockPos)var3.next();
            if (this.mob.level.getFluidState(blockPos2).is((Tag)FluidTags.WATER)) {
                blockPos = blockPos2;
                break;
            }
        }

        if (blockPos != null) {
            this.mob.getMoveControl().setWantedPosition((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ(), 1.0);
        }

    }
}

