package net.minecraft.block;

import com.google.common.base.Predicate;

final class FlowerBlock__Type__0190361 implements Predicate {
    FlowerBlock__Type__0190361(FlowerBlock__Group var1) {
        this.f_5015968 = var1;
    }

    public boolean apply(FlowerBlock__Type var1) {
        return var1.getGroup() == this.f_5015968;
    }
}

