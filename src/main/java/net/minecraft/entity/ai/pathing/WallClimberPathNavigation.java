package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WallClimberPathNavigation extends GroundPathNavigation {
    private BlockPos target;

    public WallClimberPathNavigation(MobEntity mobEntity, World world) {
        super(mobEntity, world);
    }

    @Override
    public Path findPath(BlockPos blockPos) {
        this.target = blockPos;
        return super.findPath(blockPos);
    }

    @Override
    public Path findPath(Entity entity) {
        this.target = new BlockPos(entity);
        return super.findPath(entity);
    }

    @Override
    public boolean moveTo(Entity entity, double d) {
        Path path = this.findPath(entity);
        if (path != null) {
            return this.moveAlong(path, d);
        }

        this.target = new BlockPos(entity);
        this.speed = d;
        return true;
    }

    @Override
    public void tick() {
        if (!this.isDone()) {
            super.tick();
        } else {
            if (this.target != null) {
                if (!this.target.m_69706092(this.mob.m_91583273(), this.mob.m_64705399())
                    && (
                        !(this.mob.y > this.target.getY())
                            || !new BlockPos(this.target.getX(), MathHelper.floor(this.mob.y), this.target.getZ())
                                .m_69706092(this.mob.m_91583273(), this.mob.m_64705399())
                    )) {
                    this.mob.getMovementControl().update(this.target.getX(), this.target.getY(), this.target.getZ(), this.speed);
                } else {
                    this.target = null;
                }
            }
        }
    }
}

