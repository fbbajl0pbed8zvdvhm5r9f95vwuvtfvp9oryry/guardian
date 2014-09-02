package net.minecraft;

import java.util.Random;
import net.minecraft.util.Pair;

class class_2669 extends Pair {
    public class_2669(int var1, int var2) {
        super(var1, var2);
    }

    public int method_11231(Random var1) {
        return this.getLeft() >= this.getRight()
            ? (Integer)this.getLeft()
            : (Integer)this.getLeft() + var1.nextInt((Integer)this.getRight() - (Integer)this.getLeft() + 1);
    }
}

