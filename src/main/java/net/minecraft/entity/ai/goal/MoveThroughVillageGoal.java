package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoor;

public class MoveThroughVillageGoal extends Goal {
    private PathAwareEntity mob;
    private double speed;
    private Path path;
    private VillageDoor target;
    private boolean requiresNighttime;
    private List visitedTargets = Lists.newArrayList();

    public MoveThroughVillageGoal(PathAwareEntity var1, double var2, boolean var4) {
        this.mob = var1;
        this.speed = var2;
        this.requiresNighttime = var4;
        this.setCategoryBits(1);
        if (!(var1.getNavigation() instanceof MobNavigation)) {
            throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
        }
    }

    @Override
    public boolean canStart() {
        this.forgetOldTarget();
        if (this.requiresNighttime && this.mob.world.isDay()) {
            return false;
        }

        Village var1 = this.mob.world.getVillageState().method_11062(new BlockPos(this.mob), 0);
        if (var1 == null) {
            return false;
        }

        this.target = this.method_2761(var1);
        if (this.target == null) {
            return false;
        }

        MobNavigation var2 = (MobNavigation)this.mob.getNavigation();
        boolean var3 = var2.canEnterOpenDoors();
        var2.setCanPathThroughDoors(false);
        this.path = var2.findPathTo(this.target.getPos1());
        var2.setCanPathThroughDoors(var3);
        if (this.path != null) {
            return true;
        }

        Vec3d var4 = RandomVectorGenerator.method_2800(
            this.mob, 10, 7, new Vec3d(this.target.getPos1().getX(), this.target.getPos1().getY(), this.target.getPos1().getZ())
        );
        if (var4 == null) {
            return false;
        }

        var2.setCanPathThroughDoors(false);
        this.path = this.mob.getNavigation().findPathTo(var4.x, var4.y, var4.z);
        var2.setCanPathThroughDoors(var3);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        if (this.mob.getNavigation().isIdle()) {
            return false;
        }

        float var1 = this.mob.width + 4.0F;
        return this.mob.squaredDistanceTo(this.target.getPos1()) > var1 * var1;
    }

    @Override
    public void start() {
        this.mob.getNavigation().startMovingAlong(this.path, this.speed);
    }

    @Override
    public void stop() {
        if (this.mob.getNavigation().isIdle() || this.mob.squaredDistanceTo(this.target.getPos1()) < 16.0) {
            this.visitedTargets.add(this.target);
        }
    }

    private VillageDoor method_2761(Village var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var6 : var1.getDoors()) {
            int var7 = var6.method_2806(MathHelper.floor(this.mob.x), MathHelper.floor(this.mob.y), MathHelper.floor(this.mob.z));
            if (var7 < var3 && !this.method_2760(var6)) {
                var2 = var6;
                var3 = var7;
            }
        }

        return var2;
    }

    private boolean method_2760(VillageDoor var1) {
        for (VillageDoor var3 : this.visitedTargets) {
            if (var1.getPos1().equals(var3.getPos1())) {
                return true;
            }
        }

        return false;
    }

    private void forgetOldTarget() {
        if (this.visitedTargets.size() > 15) {
            this.visitedTargets.remove(0);
        }
    }
}

