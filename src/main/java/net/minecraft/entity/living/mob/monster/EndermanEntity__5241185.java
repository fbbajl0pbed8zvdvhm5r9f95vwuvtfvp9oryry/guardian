package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;

class EndermanEntity__5241185 implements Predicate {
    EndermanEntity__5241185(EndermanEntity var1) {
        this.f_9228933 = var1;
    }

    public boolean apply(EndermiteEntity var1) {
        return var1.isPlayerSpawned();
    }
}

