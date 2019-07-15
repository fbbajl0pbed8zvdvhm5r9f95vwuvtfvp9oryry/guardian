package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.Box;

public class ActiveTargetGoal<T extends LivingEntity> extends TrackTargetGoal {
    protected final Class<T> targetType;
    protected final int chanceToStartGoal;
    protected LivingEntity target;
    protected C_33411697 targetFilter;

    public ActiveTargetGoal(MobEntity mobEntity, Class<T> class_, boolean bl) {
        this(mobEntity, class_, bl, false);
    }

    public ActiveTargetGoal(MobEntity mobEntity, Class<T> class_, boolean bl, boolean bl2) {
        this(mobEntity, class_, 10, bl, bl2, null);
    }

    public ActiveTargetGoal(MobEntity mobEntity, Class<T> class_, int i, boolean bl, boolean bl2, @Nullable Predicate<LivingEntity> predicate) {
        super(mobEntity, bl, bl2);
        this.targetType = class_;
        this.chanceToStartGoal = i;
        this.setControls(EnumSet.of(Goal.C_33472295.TARGET));
        this.targetFilter = new C_33411697().m_19840068(this.getFollowRange()).m_83486930(predicate);
    }

    @Override
    public boolean canStart() {
        if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
            return false;
        }

        this.m_81497804();
        return this.target != null;
    }

    protected Box getSearchBox(double d) {
        return this.mob.getShape().grown(d, 4.0, d);
    }

    protected void m_81497804() {
        if (this.targetType != PlayerEntity.class && this.targetType != ServerPlayerEntity.class) {
            this.target = this.mob
                .world
                .m_12722414(
                    this.targetType,
                    this.targetFilter,
                    this.mob,
                    this.mob.x,
                    this.mob.y + this.mob.getEyeHeight(),
                    this.mob.z,
                    this.getSearchBox(this.getFollowRange())
                );
        } else {
            this.target = this.mob.world.m_36344344(this.targetFilter, this.mob, this.mob.x, this.mob.y + this.mob.getEyeHeight(), this.mob.z);
        }
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }
}

