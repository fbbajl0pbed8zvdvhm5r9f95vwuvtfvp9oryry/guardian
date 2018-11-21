package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_4147749<T extends LivingEntity> extends ActiveTargetGoal<T> {
    public C_4147749(C_3095931 c_3095931, Class<T> class_, boolean bl) {
        super(c_3095931, class_, bl);
    }

    @Override
    public boolean canStart() {
        return ((C_3095931)this.mob).m_7319228() && this.targetType.isAssignableFrom(C_3095931.class);
    }
}

