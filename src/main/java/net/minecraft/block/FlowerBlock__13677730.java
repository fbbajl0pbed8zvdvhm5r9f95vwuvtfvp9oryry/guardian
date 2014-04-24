package net.minecraft.block;

import com.google.common.base.Predicate;

class FlowerBlock__13677730 implements Predicate {
    FlowerBlock__13677730(FlowerBlock var1) {
        this.f_54194946 = var1;
    }

    public boolean apply(FlowerBlock__Type var1) {
        return var1.getGroup() == this.f_54194946.getFlowerGroup();
    }
}

