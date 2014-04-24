package net.minecraft.block;

import com.google.common.base.Predicate;

final class FlowerBlock__Type__51245163 implements Predicate {
    FlowerBlock__Type__51245163(FlowerBlock__Group var1) {
        this.f_40406130 = var1;
    }

    public boolean apply(FlowerBlock__Type var1) {
        return var1.getGroup() == this.f_40406130;
    }
}

