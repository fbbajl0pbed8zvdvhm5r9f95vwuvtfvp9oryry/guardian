package net.minecraft.entity.living.mob;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class PathFinderMobEntity extends MobEntity {
    protected PathFinderMobEntity(EntityType<? extends PathFinderMobEntity> entityType, World world) {
        super(entityType, world);
    }

    public float m_1135392(BlockPos blockPos) {
        return this.getPathfindingFavor(blockPos, this.world);
    }

    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return 0.0F;
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_6558498 c_6558498) {
        return super.canSpawn(worldAccess, c_6558498) && this.getPathfindingFavor(new BlockPos(this.x, this.getShape().minY, this.z), worldAccess) >= 0.0F;
    }

    public boolean isNavigating() {
        return !this.getNavigation().isDone();
    }

    @Override
    protected void updateLeashStatus() {
        super.updateLeashStatus();
        Entity entity = this.getLeashHolder();
        if (entity != null && entity.world == this.world) {
            this.m_0826963(new BlockPos((int)entity.x, (int)entity.y, (int)entity.z), 5);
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
                this.goalSelector.disableControlFlag(Goal.C_6614172.f_0740888);
            } else if (f > 6.0F) {
                double d = (entity.x - this.x) / f;
                double e = (entity.y - this.y) / f;
                double g = (entity.z - this.z) / f;
                this.m_5189207(this.m_9899189().add(Math.copySign(d * d * 0.4, d), Math.copySign(e * e * 0.4, e), Math.copySign(g * g * 0.4, g)));
            } else {
                this.goalSelector.enableControlFlag(Goal.C_6614172.f_0740888);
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

