package net.minecraft.world.biome.layer;

import net.minecraft.class_4035;
import net.minecraft.class_4036;
import net.minecraft.class_4039;
import net.minecraft.class_4052;

public enum class_84 implements class_4052 {
    NORMAL,
    FUZZY {
        @Override
        protected int method_17876(class_4039<?> lvt1, int i, int j, int k, int l) {
            return lvt1.method_17848(i, j, k, l);
        }
    };

    class_84() {
    }

    @Override
    public class_4036 method_17893(class_4036 lvt1) {
        int i = lvt1.method_17838() >> 1;
        int j = lvt1.method_17839() >> 1;
        int k = (lvt1.method_17840() >> 1) + 3;
        int l = (lvt1.method_17841() >> 1) + 3;
        return new class_4036(i, j, k, l);
    }

    @Override
    public int method_17882(class_4039<?> lvt1, class_4036 lvt2, class_4035 lvt3, int i, int j) {
        int k = lvt2.method_17838() >> 1;
        int l = lvt2.method_17839() >> 1;
        int m = i + lvt2.method_17838();
        int n = j + lvt2.method_17839();
        int o = (m >> 1) - k;
        int p = o + 1;
        int q = (n >> 1) - l;
        int r = q + 1;
        int s = lvt3.method_17837(o, q);
        lvt1.method_17844(m >> 1 << 1, n >> 1 << 1);
        int t = m & 1;
        int u = n & 1;
        if (t == 0 && u == 0) {
            return s;
        }

        int v = lvt3.method_17837(o, r);
        int w = lvt1.method_17848(s, v);
        if (t == 0 && u == 1) {
            return w;
        }

        int x = lvt3.method_17837(p, q);
        int y = lvt1.method_17848(s, x);
        if (t == 1 && u == 0) {
            return y;
        }

        int z = lvt3.method_17837(p, r);
        return this.method_17876(lvt1, s, x, v, z);
    }

    protected int method_17876(class_4039<?> lvt1, int i, int j, int k, int l) {
        if (j == k && k == l) {
            return j;
        } else if (i == j && i == k) {
            return i;
        } else if (i == j && i == l) {
            return i;
        } else if (i == k && i == l) {
            return i;
        } else if (i == j && k != l) {
            return i;
        } else if (i == k && j != l) {
            return i;
        } else if (i == l && j != k) {
            return i;
        } else if (j == k && i != l) {
            return j;
        } else if (j == l && i != k) {
            return j;
        } else {
            return k == l && i != j ? k : lvt1.method_17848(i, j, k, l);
        }
    }
}

