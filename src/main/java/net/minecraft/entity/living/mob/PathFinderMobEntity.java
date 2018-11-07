package net.minecraft.entity.living.mob;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class PathFinderMobEntity extends MobEntity {
    private BlockPos pos = BlockPos.ORIGIN;
    private float villageRadius = -1.0F;

    protected PathFinderMobEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    public float m_52479375(BlockPos blockPos) {
        return this.getPathfindingFavor(blockPos, this.world);
    }

    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return 0.0F;
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return super.canSpawn(worldAccess, c_31453009) && this.getPathfindingFavor(new BlockPos(this.x, this.getShape().minY, this.z), worldAccess) >= 0.0F;
    }

    public boolean isNavigating() {
        return !this.getNavigation().isDone();
    }

    public boolean isInVillage() {
        return this.isValidGoalTarget(new BlockPos(this));
    }

    public boolean isValidGoalTarget(BlockPos blockPos) {
        return this.villageRadius == -1.0F ? true : this.pos.squaredDistanceTo(blockPos) < this.villageRadius * this.villageRadius;
    }

    public void setVillagePosAndRadius(BlockPos blockPos, int i) {
        this.pos = blockPos;
        this.villageRadius = i;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public float getVillageRadius() {
        return this.villageRadius;
    }

    public void resetVillageRadius() {
        this.villageRadius = -1.0F;
    }

    public boolean inVillage() {
        return this.villageRadius != -1.0F;
    }

    @Override
    protected void updateLeashStatus() {
        super.updateLeashStatus();
        if (this.isLeashed() && this.getLeashHolder() != null && this.getLeashHolder().world == this.world) {
            Entity entity = this.getLeashHolder();
            this.setVillagePosAndRadius(new BlockPos((int)entity.x, (int)entity.y, (int)entity.z), 5);
            float f = this.distanceTo(entity);
            if (this instanceof TameableEntity && ((TameableEntity)this).isSitting()) {
                if (f > 10.0F) {
                    this.detachLeash(true, true);
                }

                return;
            }

            this.updateForLeashLength(f);
            if (f > 10.0F) {
                this.detachLeash(true, true);
                this.goalSelector.disableControlFlag(1);
            } else if (f > 6.0F) {
                double d = (entity.x - this.x) / f;
                double e = (entity.y - this.y) / f;
                double g = (entity.z - this.z) / f;
                this.velocityX = this.velocityX + d * Math.abs(d) * 0.4;
                this.velocityY = this.velocityY + e * Math.abs(e) * 0.4;
                this.velocityZ = this.velocityZ + g * Math.abs(g) * 0.4;
            } else {
                this.goalSelector.enableControlFlag(1);
                float h = 2.0F;
                Vec3d vec3d = new Vec3d(entity.x - this.x, entity.y - this.y, entity.z - this.z).normalize().scale(Math.max(f - 2.0F, 0.0F));
                this.getNavigation().moveTo(this.x + vec3d.x, this.y + vec3d.y, this.z + vec3d.z, this.getFollowLeashSpeed());
            }
        }
    }

    protected double getFollowLeashSpeed() {
        return 1.0;
    }

    protected void updateForLeashLength(float f) {
    }
}

