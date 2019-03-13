package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_8688443;

public class LookAtEntityGoal extends Goal {
    protected final MobEntity mob;
    protected Entity targetEntity;
    protected final float range;
    private int lookTime;
    private final float chance;
    protected final Class<? extends LivingEntity> tagetType;
    protected final C_8688443 f_3178469;

    public LookAtEntityGoal(MobEntity mobEntity, Class<? extends LivingEntity> class_, float f) {
        this(mobEntity, class_, f, 0.02F);
    }

    public LookAtEntityGoal(MobEntity mobEntity, Class<? extends LivingEntity> class_, float f, float g) {
        this.mob = mobEntity;
        this.tagetType = class_;
        this.range = f;
        this.chance = g;
        this.setControls(EnumSet.of(Goal.C_6614172.f_7007310));
        if (class_ == PlayerEntity.class) {
            this.f_3178469 = new C_8688443()
                .m_6070274(f)
                .m_0961017()
                .m_4883603()
                .m_5465426()
                .m_9525494(livingEntity -> EntityFilter.isNotMounting(mobEntity).test(livingEntity));
        } else {
            this.f_3178469 = new C_8688443().m_6070274(f).m_0961017().m_4883603().m_5465426();
        }
    }

    @Override
    public boolean canStart() {
        if (this.mob.getRandom().nextFloat() >= this.chance) {
            return false;
        }

        if (this.mob.getAttackTarget() != null) {
            this.targetEntity = this.mob.getAttackTarget();
        }

        if (this.tagetType == PlayerEntity.class) {
            this.targetEntity = this.mob.world.m_2295041(this.f_3178469, this.mob, this.mob.x, this.mob.y + this.mob.getEyeHeight(), this.mob.z);
        } else {
            this.targetEntity = this.mob
                .world
                .m_0229661(
                    this.tagetType,
                    this.f_3178469,
                    this.mob,
                    this.mob.x,
                    this.mob.y + this.mob.getEyeHeight(),
                    this.mob.z,
                    this.mob.getShape().grown(this.range, 3.0, this.range)
                );
        }

        return this.targetEntity != null;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.targetEntity.isAlive()) {
            return false;
        } else {
            return this.mob.squaredDistanceTo(this.targetEntity) > this.range * this.range ? false : this.lookTime > 0;
        }
    }

    @Override
    public void start() {
        this.lookTime = 40 + this.mob.getRandom().nextInt(40);
    }

    @Override
    public void stop() {
        this.targetEntity = null;
    }

    @Override
    public void tick() {
        this.mob
            .getLookControl()
            .lookAt(
                this.targetEntity.x,
                this.targetEntity.y + this.targetEntity.getEyeHeight(),
                this.targetEntity.z,
                this.mob.getMaxHeadRotation(),
                this.mob.getLookPitchSpeed()
            );
        this.lookTime--;
    }
}

