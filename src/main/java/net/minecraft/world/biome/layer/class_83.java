package net.minecraft.world.biome.layer;

import net.minecraft.class_4035;
import net.minecraft.class_4036;
import net.minecraft.class_4039;
import net.minecraft.class_4052;

public enum class_83 implements class_4052 {
    INSTANCE;

    @Override
    public int method_17882(class_4039<?> lvt1, class_4036 lvt2, class_4035 lvt3, int i, int j) {
        int k = i + lvt2.method_17838() - 2;
        int l = j + lvt2.method_17839() - 2;
        int m = lvt2.method_17838() >> 2;
        int n = lvt2.method_17839() >> 2;
        int o = (k >> 2) - m;
        int p = (l >> 2) - n;
        lvt1.method_17844(o + m << 2, p + n << 2);
        double d = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6;
        double e = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6;
        lvt1.method_17844(o + m + 1 << 2, p + n << 2);
        double f = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6;
        lvt1.method_17844(o + m << 2, p + n + 1 << 2);
        double h = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6;
        double q = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        lvt1.method_17844(o + m + 1 << 2, p + n + 1 << 2);
        double r = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double s = (lvt1.method_17850(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int t = k & 3;
        int u = l & 3;
        double v = (u - e) * (u - e) + (t - d) * (t - d);
        double w = (u - g) * (u - g) + (t - f) * (t - f);
        double x = (u - q) * (u - q) + (t - h) * (t - h);
        double y = (u - s) * (u - s) + (t - r) * (t - r);
        if (v < w && v < x && v < y) {
            return lvt3.method_17837(o + 0, p + 0);
        } else if (w < v && w < x && w < y) {
            return lvt3.method_17837(o + 1, p + 0) & 0xFF;
        } else {
            return x < v && x < w && x < y ? lvt3.method_17837(o + 0, p + 1) : lvt3.method_17837(o + 1, p + 1) & 0xFF;
        }
    }

    @Override
    public class_4036 method_17893(class_4036 lvt1) {
        int i = lvt1.method_17838() >> 2;
        int j = lvt1.method_17839() >> 2;
        int k = (lvt1.method_17840() >> 2) + 2;
        int l = (lvt1.method_17841() >> 2) + 2;
        return new class_4036(i, j, k, l);
    }
}

