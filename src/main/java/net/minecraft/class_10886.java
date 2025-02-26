package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_10886 {
    private boolean field_57910;
    private int field_57911;
    private int field_57912;
    private int field_57913;
    private int field_57914;

    public void method_68453(int i, int j, int k, int l) {
        this.field_57910 = true;
        this.field_57911 = i;
        this.field_57912 = j;
        this.field_57913 = k;
        this.field_57914 = l;
    }

    public void method_68452() {
        this.field_57910 = false;
    }

    public boolean method_68455() {
        return this.field_57910;
    }

    public int method_68456() {
        return this.field_57911;
    }

    public int method_68457() {
        return this.field_57912;
    }

    public int method_68458() {
        return this.field_57913;
    }

    public int method_68459() {
        return this.field_57914;
    }

    public void method_68454(class_10886 lvt1) {
        this.field_57910 = lvt1.field_57910;
        this.field_57911 = lvt1.field_57911;
        this.field_57912 = lvt1.field_57912;
        this.field_57913 = lvt1.field_57913;
        this.field_57914 = lvt1.field_57914;
    }
}

