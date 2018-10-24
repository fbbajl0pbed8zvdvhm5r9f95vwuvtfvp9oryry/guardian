package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    private boolean callOthersForRevenge;
    private int lastAttackedTime;
    private final Class<?>[] ignoredTypes;
    private Class<?>[] f_37167106;

    public RevengeGoal(PathFinderMobEntity pathFinderMobEntity, Class<?>... classs) {
        super(pathFinderMobEntity, true);
        this.ignoredTypes = classs;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        int i = this.mob.getLastAttackedTime();
        LivingEntity livingEntity = this.mob.getAttacker();
        if (i != this.lastAttackedTime && livingEntity != null) {
            for (Class<?> class_ : this.ignoredTypes) {
                if (class_.isAssignableFrom(livingEntity.getClass())) {
                    return false;
                }
            }

            return this.canTarget(livingEntity, false);
        } else {
            return false;
        }
    }

    public RevengeGoal m_30474081(Class<?>... classs) {
        this.callOthersForRevenge = true;
        this.f_37167106 = classs;
        return this;
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.mob.getAttacker());
        this.target = this.mob.getAttackTarget();
        this.lastAttackedTime = this.mob.getLastAttackedTime();
        this.maxTimeWithoutVisibility = 300;
        if (this.callOthersForRevenge) {
            this.callSameTypeForRevenge();
        }

        super.start();
    }

    protected void callSameTypeForRevenge() {
        double d = this.getFollowRange();

        for (PathFinderMobEntity pathFinderMobEntity : this.mob
            .world
            .getEntities(
                this.mob.getClass(), new Box(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).grown(d, 10.0, d)
            )) {
            if (this.mob != pathFinderMobEntity
                && pathFinderMobEntity.getAttackTarget() == null
                && (!(this.mob instanceof TameableEntity) || ((TameableEntity)this.mob).getOwner() == ((TameableEntity)pathFinderMobEntity).getOwner())
                && !pathFinderMobEntity.isAlliedTo(this.mob.getAttacker())) {
                boolean bl = false;

                for (Class<?> class_ : this.f_37167106) {
                    if (pathFinderMobEntity.getClass() == class_) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    this.setMobEntityTarget(pathFinderMobEntity, this.mob.getAttacker());
                }
            }
        }
    }

    protected void setMobEntityTarget(PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
        pathFinderMobEntity.setAttackTarget(livingEntity);
    }
}

