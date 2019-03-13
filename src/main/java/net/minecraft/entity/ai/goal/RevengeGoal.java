package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    private static final C_33411697 f_84501707 = new C_33411697().m_64308598().m_04264265();
    private boolean callOthersForRevenge;
    private int lastAttackedTime;
    private final Class<?>[] ignoredTypes;
    private Class<?>[] f_37167106;

    public RevengeGoal(PathFinderMobEntity pathFinderMobEntity, Class<?>... classs) {
        super(pathFinderMobEntity, true);
        this.ignoredTypes = classs;
        this.setControls(EnumSet.of(Goal.C_33472295.TARGET));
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

            return this.canTarget(livingEntity, f_84501707);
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
        List<MobEntity> list = this.mob
            .world
            .m_64906942(
                (Class<? extends MobEntity>)this.mob.getClass(),
                new Box(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).grown(d, 10.0, d)
            );
        Iterator var4 = list.iterator();

        while (true) {
            MobEntity mobEntity;
            while (true) {
                if (!var4.hasNext()) {
                    return;
                }

                mobEntity = (MobEntity)var4.next();
                if (this.mob != mobEntity
                    && mobEntity.getAttackTarget() == null
                    && (!(this.mob instanceof TameableEntity) || ((TameableEntity)this.mob).getOwner() == ((TameableEntity)mobEntity).getOwner())
                    && !mobEntity.isAlliedTo(this.mob.getAttacker())) {
                    if (this.f_37167106 == null) {
                        break;
                    }

                    boolean bl = false;

                    for (Class<?> class_ : this.f_37167106) {
                        if (mobEntity.getClass() == class_) {
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        break;
                    }
                }
            }

            this.setMobEntityTarget(mobEntity, this.mob.getAttacker());
        }
    }

    protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
        mobEntity.setAttackTarget(livingEntity);
    }
}

