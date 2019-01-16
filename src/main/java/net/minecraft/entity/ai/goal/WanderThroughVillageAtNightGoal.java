package net.minecraft.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class WanderThroughVillageAtNightGoal extends Goal {
    protected final PathFinderMobEntity entity;
    private final double speed;
    private Path path;
    protected VillageDoor villageDoor;
    private final boolean friendly;
    protected final List<VillageDoor> doors = Lists.newArrayList();

    public WanderThroughVillageAtNightGoal(PathFinderMobEntity pathFinderMobEntity, double d, boolean bl) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.friendly = bl;
        this.setControls(1);
        if (!(pathFinderMobEntity.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
        }
    }

    @Override
    public boolean canStart() {
        this.clampDoorsListSize();
        if (this.friendly && this.entity.world.isSunny()) {
            return false;
        }

        Village village = this.entity.world.getVillages().getNearestVillage(new BlockPos(this.entity), 0);
        if (village == null) {
            return false;
        }

        this.villageDoor = this.findDoor(village);
        if (this.villageDoor == null) {
            return false;
        }

        GroundPathNavigation groundPathNavigation = (GroundPathNavigation)this.entity.getNavigation();
        boolean bl = groundPathNavigation.canPassThroughDoors();
        groundPathNavigation.setCanOpenDoors(false);
        this.path = groundPathNavigation.findPath(this.villageDoor.getPos());
        groundPathNavigation.setCanOpenDoors(bl);
        if (this.path != null) {
            return true;
        }

        Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(
            this.entity, 10, 7, new Vec3d(this.villageDoor.getPos().getX(), this.villageDoor.getPos().getY(), this.villageDoor.getPos().getZ())
        );
        if (vec3d == null) {
            return false;
        }

        groundPathNavigation.setCanOpenDoors(false);
        this.path = this.entity.getNavigation().findPath(vec3d.x, vec3d.y, vec3d.z);
        groundPathNavigation.setCanOpenDoors(bl);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        if (this.entity.getNavigation().isDone()) {
            return false;
        }

        float f = this.entity.m_64705399() + 4.0F;
        return this.entity.getSquaredDistanceTo(this.villageDoor.getPos()) > f * f;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
    }

    @Override
    public void stop() {
        if (this.entity.getNavigation().isDone() || this.entity.getSquaredDistanceTo(this.villageDoor.getPos()) < 16.0) {
            this.doors.add(this.villageDoor);
        }
    }

    private VillageDoor findDoor(Village village) {
        VillageDoor villageDoor = null;
        int i = Integer.MAX_VALUE;

        for (VillageDoor villageDoor2 : village.getDoors()) {
            int j = villageDoor2.squaredDistanceTo(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z));
            if (j < i && !this.isDoorInRange(villageDoor2)) {
                villageDoor = villageDoor2;
                i = j;
            }
        }

        return villageDoor;
    }

    private boolean isDoorInRange(VillageDoor villageDoor) {
        for (VillageDoor villageDoor2 : this.doors) {
            if (villageDoor.getPos().equals(villageDoor2.getPos())) {
                return true;
            }
        }

        return false;
    }

    private void clampDoorsListSize() {
        if (this.doors.size() > 15) {
            this.doors.remove(0);
        }
    }
}

