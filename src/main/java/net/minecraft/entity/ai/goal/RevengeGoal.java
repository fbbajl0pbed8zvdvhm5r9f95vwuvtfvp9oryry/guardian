package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_8688443;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    private static final C_8688443 f_7187073 = new C_8688443().m_4720291().m_8555275();
    private boolean callOthersForRevenge;
    private int lastAttackedTime;
    private final Class<?>[] ignoredTypes;
    private Class<?>[] f_7230441;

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

            return this.canTarget(livingEntity, f_7187073);
        } else {
            return false;
        }
    }

    public RevengeGoal m_0133861(Class<?>... classs) {
        this.callOthersForRevenge = true;
        this.f_7230441 = classs;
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

        for (MobEntity mobEntity : this.mob
            .world
            .m_8025410(this.mob.getClass(), new Box(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).grown(d, 10.0, d))) {
            if (this.mob != mobEntity
                && mobEntity.getAttackTarget() == null
                && (!(this.mob instanceof TameableEntity) || ((TameableEntity)this.mob).getOwner() == ((TameableEntity)mobEntity).getOwner())
                && !mobEntity.isAlliedTo(this.mob.getAttacker())) {
                boolean bl = false;

                for (Class<?> class_ : this.f_7230441) {
                    if (mobEntity.getClass() == class_) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    this.setMobEntityTarget(mobEntity, this.mob.getAttacker());
                }
            }
        }
    }

    protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
        mobEntity.setAttackTarget(livingEntity);
    }
}

