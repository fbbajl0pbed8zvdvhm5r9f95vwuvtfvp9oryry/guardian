package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.util.Pair;

class VillagerEntity__RandomAmount extends Pair {
    public VillagerEntity__RandomAmount(int var1, int var2) {
        super(var1, var2);
    }

    public int pick(Random var1) {
        return this.getLeft() >= this.getRight()
            ? (Integer)this.getLeft()
            : (Integer)this.getLeft() + var1.nextInt((Integer)this.getRight() - (Integer)this.getLeft() + 1);
    }
}

