package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_0920805<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private int f_4061873 = 0;

    public C_0920805(C_3095931 c_3095931, Class<T> class_, boolean bl, @Nullable Predicate<LivingEntity> predicate) {
        super(c_3095931, class_, 500, bl, false, predicate);
    }

    public int m_3693028() {
        return this.f_4061873;
    }

    public void m_3256150() {
        this.f_4061873--;
    }

    @Override
    public boolean canStart() {
        if (this.f_4061873 > 0 || !this.mob.getRandom().nextBoolean()) {
            return false;
        }

        if (!((C_3095931)this.mob).m_7319228()) {
            return false;
        }

        this.m_5799181();
        return this.target != null;
    }

    @Override
    public void start() {
        this.f_4061873 = 200;
        super.start();
    }
}

