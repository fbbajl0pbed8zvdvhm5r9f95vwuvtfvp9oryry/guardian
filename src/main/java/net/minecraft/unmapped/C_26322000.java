package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_26322000<T extends LivingEntity> extends ActiveTargetGoal<T> {
    public C_26322000(C_53420757 c_53420757, Class<T> class_, boolean bl) {
        super(c_53420757, class_, bl);
    }

    @Override
    public boolean canStart() {
        return ((C_53420757)this.mob).m_68664768() && this.targetType.isAssignableFrom(C_53420757.class);
    }
}

