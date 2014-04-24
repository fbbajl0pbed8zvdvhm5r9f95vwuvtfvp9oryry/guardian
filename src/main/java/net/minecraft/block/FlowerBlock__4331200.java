package net.minecraft.block;

import com.google.common.base.Predicate;

class FlowerBlock__4331200 implements Predicate {
    FlowerBlock__4331200(FlowerBlock var1) {
        this.f_1870985 = var1;
    }

    public boolean apply(FlowerBlock__Type var1) {
        return var1.getGroup() == this.f_1870985.getFlowerGroup();
    }
}

