package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_15209839<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private int f_85667212 = 0;

    public C_15209839(C_53420757 c_53420757, Class<T> class_, boolean bl, @Nullable Predicate<LivingEntity> predicate) {
        super(c_53420757, class_, 500, bl, false, predicate);
    }

    public int m_95522843() {
        return this.f_85667212;
    }

    public void m_74454476() {
        this.f_85667212--;
    }

    @Override
    public boolean canStart() {
        if (this.f_85667212 > 0 || !this.mob.getRandom().nextBoolean()) {
            return false;
        }

        if (!((C_53420757)this.mob).m_68664768()) {
            return false;
        }

        this.m_81497804();
        return this.target != null;
    }

    @Override
    public void start() {
        this.f_85667212 = 200;
        super.start();
    }
}

