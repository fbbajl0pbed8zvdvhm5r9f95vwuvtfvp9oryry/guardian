package net.minecraft;

import net.minecraft.util.math.Direction;

class class_3366$class_3388 {
    private final int field_14486;
    private final class_3366$class_3388[] field_14487 = new class_3366$class_3388[6];
    private final boolean[] field_14482 = new boolean[6];
    private boolean field_14485;
    private boolean field_14484;
    private int field_14483;

    public class_3366$class_3388(int i) {
        this.field_14486 = i;
    }

    public void method_14786(Direction direction, class_3366$class_3388 lvt2) {
        this.field_14487[direction.getId()] = lvt2;
        lvt2.field_14487[direction.getOpposite().getId()] = this;
    }

    public void method_14780() {
        for (int i = 0; i < 6; i++) {
            this.field_14482[i] = this.field_14487[i] != null;
        }
    }

    public boolean method_14783(int i) {
        if (this.field_14484) {
            return true;
        }

        this.field_14483 = i;

        for (int j = 0; j < 6; j++) {
            if (this.field_14487[j] != null && this.field_14482[j] && this.field_14487[j].field_14483 != i && this.field_14487[j].method_14783(i)) {
                return true;
            }
        }

        return false;
    }

    public boolean method_14785() {
        return this.field_14486 >= 75;
    }

    public int method_14781() {
        int i = 0;

        for (int j = 0; j < 6; j++) {
            if (this.field_14482[j]) {
                i++;
            }
        }

        return i;
    }
}

