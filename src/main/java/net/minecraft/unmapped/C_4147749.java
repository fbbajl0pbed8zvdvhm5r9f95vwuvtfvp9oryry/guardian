package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_4147749<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private boolean f_4612983 = true;

    public C_4147749(C_3095931 c_3095931, Class<T> class_, int i, boolean bl, boolean bl2, @Nullable Predicate<LivingEntity> predicate) {
        super(c_3095931, class_, i, bl, bl2, predicate);
    }

    public void m_1797359(boolean bl) {
        this.f_4612983 = bl;
    }

    @Override
    public boolean canStart() {
        return this.f_4612983 && super.canStart();
    }
}

