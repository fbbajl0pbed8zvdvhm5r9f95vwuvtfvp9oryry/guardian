package net.minecraft.entity.ai.goal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoor;

public class MoveThroughVillageGoal extends Goal {
    private PathAwareEntity mob;
    private float field_3545;
    private Path path;
    private VillageDoor target;
    private boolean requiresNighttime;
    private List visitedTargets = new ArrayList();

    public MoveThroughVillageGoal(PathAwareEntity var1, float var2, boolean var3) {
        this.mob = var1;
        this.field_3545 = var2;
        this.requiresNighttime = var3;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        this.forgetOldTarget();
        if (this.requiresNighttime && this.mob.world.isDay()) {
            return false;
        }

        Village var1 = this.mob.world.villageState.method_2841(MathHelper.floor(this.mob.x), MathHelper.floor(this.mob.y), MathHelper.floor(this.mob.z), 0);
        if (var1 == null) {
            return false;
        }

        this.target = this.method_2761(var1);
        if (this.target == null) {
            return false;
        }

        boolean var2 = this.mob.getNavigation().method_2783();
        this.mob.getNavigation().method_2782(false);
        this.path = this.mob.getNavigation().findPathTo(this.target.field_3661, this.target.field_3662, this.target.field_3663);
        this.mob.getNavigation().method_2782(var2);
        if (this.path != null) {
            return true;
        }

        Vec3d var3 = RandomVectorGenerator.method_2800(
            this.mob, 10, 7, this.mob.world.getVectorPool().getOrCreate(this.target.field_3661, this.target.field_3662, this.target.field_3663)
        );
        if (var3 == null) {
            return false;
        }

        this.mob.getNavigation().method_2782(false);
        this.path = this.mob.getNavigation().findPathTo(var3.x, var3.y, var3.z);
        this.mob.getNavigation().method_2782(var2);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        if (this.mob.getNavigation().isIdle()) {
            return false;
        }

        float var1 = this.mob.width + 4.0F;
        return this.mob.squaredDistanceTo(this.target.field_3661, this.target.field_3662, this.target.field_3663) > var1 * var1;
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2776(this.path, this.field_3545);
    }

    @Override
    public void stop() {
        if (this.mob.getNavigation().isIdle() || this.mob.squaredDistanceTo(this.target.field_3661, this.target.field_3662, this.target.field_3663) < 16.0) {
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
            if (var1.field_3661 == var3.field_3661 && var1.field_3662 == var3.field_3662 && var1.field_3663 == var3.field_3663) {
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

