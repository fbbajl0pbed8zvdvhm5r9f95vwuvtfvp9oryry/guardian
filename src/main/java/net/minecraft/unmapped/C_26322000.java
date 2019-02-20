package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.LivingEntity;

public class C_26322000<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private boolean f_00960418 = true;

    public C_26322000(C_53420757 c_53420757, Class<T> class_, int i, boolean bl, boolean bl2, @Nullable Predicate<LivingEntity> predicate) {
        super(c_53420757, class_, i, bl, bl2, predicate);
    }

    public void m_72773051(boolean bl) {
        this.f_00960418 = bl;
    }

    @Override
    public boolean canStart() {
        return this.f_00960418 && super.canStart();
    }
}

