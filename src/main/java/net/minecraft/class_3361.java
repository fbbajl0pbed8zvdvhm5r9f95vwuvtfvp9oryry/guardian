package net.minecraft;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancement.SimpleAdvancement;

public class class_3361 {
    private final SimpleAdvancement advancement;
    private final class_3361 field_16493;
    private final class_3361 field_16494;
    private final int field_16495;
    private final List<class_3361> field_16496 = Lists.newArrayList();
    private class_3361 field_16497;
    private class_3361 field_16498;
    private int field_16499;
    private float field_16500;
    private float field_16501;
    private float field_16502;
    private float field_16503;

    public class_3361(SimpleAdvancement simpleAdvancement, @Nullable class_3361 lvt2, @Nullable class_3361 lvt3, int i, int j) {
        if (simpleAdvancement.getDisplay() == null) {
            throw new IllegalArgumentException("Can't position an invisible advancement!");
        }

        this.advancement = simpleAdvancement;
        this.field_16493 = lvt2;
        this.field_16494 = lvt3;
        this.field_16495 = i;
        this.field_16497 = this;
        this.field_16499 = j;
        this.field_16500 = -1.0F;
        class_3361 lvt6 = null;

        for (SimpleAdvancement simpleAdvancement2 : simpleAdvancement.getChildren()) {
            lvt6 = this.method_15032(simpleAdvancement2, lvt6);
        }
    }

    @Nullable
    private class_3361 method_15032(SimpleAdvancement simpleAdvancement, @Nullable class_3361 lvt2) {
        if (simpleAdvancement.getDisplay() != null) {
            lvt2 = new class_3361(simpleAdvancement, this, lvt2, this.field_16496.size() + 1, this.field_16499 + 1);
            this.field_16496.add(lvt2);
        } else {
            for (SimpleAdvancement simpleAdvancement2 : simpleAdvancement.getChildren()) {
                lvt2 = this.method_15032(simpleAdvancement2, lvt2);
            }
        }

        return lvt2;
    }

    private void method_15028() {
        if (this.field_16496.isEmpty()) {
            if (this.field_16494 != null) {
                this.field_16500 = this.field_16494.field_16500 + 1.0F;
            } else {
                this.field_16500 = 0.0F;
            }
        } else {
            class_3361 lvt1 = null;

            for (class_3361 lvt3 : this.field_16496) {
                lvt3.method_15028();
                lvt1 = lvt3.method_15033(lvt1 == null ? lvt3 : lvt1);
            }

            this.method_15036();
            float f = (this.field_16496.get(0).field_16500 + this.field_16496.get(this.field_16496.size() - 1).field_16500) / 2.0F;
            if (this.field_16494 != null) {
                this.field_16500 = this.field_16494.field_16500 + 1.0F;
                this.field_16501 = this.field_16500 - f;
            } else {
                this.field_16500 = f;
            }
        }
    }

    private float method_15030(float f, int i, float g) {
        this.field_16500 += f;
        this.field_16499 = i;
        if (this.field_16500 < g) {
            g = this.field_16500;
        }

        for (class_3361 lvt5 : this.field_16496) {
            g = lvt5.method_15030(f + this.field_16501, i + 1, g);
        }

        return g;
    }

    private void method_15029(float f) {
        this.field_16500 += f;

        for (class_3361 lvt3 : this.field_16496) {
            lvt3.method_15029(f);
        }
    }

    private void method_15036() {
        float f = 0.0F;
        float g = 0.0F;

        for (int i = this.field_16496.size() - 1; i >= 0; i--) {
            class_3361 lvt4 = this.field_16496.get(i);
            lvt4.field_16500 += f;
            lvt4.field_16501 += f;
            g += lvt4.field_16502;
            f += lvt4.field_16503 + g;
        }
    }

    @Nullable
    private class_3361 method_15037() {
        if (this.field_16498 != null) {
            return this.field_16498;
        } else {
            return !this.field_16496.isEmpty() ? this.field_16496.get(0) : null;
        }
    }

    @Nullable
    private class_3361 method_15038() {
        if (this.field_16498 != null) {
            return this.field_16498;
        } else {
            return !this.field_16496.isEmpty() ? this.field_16496.get(this.field_16496.size() - 1) : null;
        }
    }

    private class_3361 method_15033(class_3361 lvt1) {
        if (this.field_16494 == null) {
            return lvt1;
        }

        class_3361 lvt2 = this;
        class_3361 lvt3 = this;
        class_3361 lvt4 = this.field_16494;
        class_3361 lvt5 = this.field_16493.field_16496.get(0);
        float f = this.field_16501;
        float g = this.field_16501;
        float h = lvt4.field_16501;
        float i = lvt5.field_16501;

        while (lvt4.method_15038() != null && lvt2.method_15037() != null) {
            lvt4 = lvt4.method_15038();
            lvt2 = lvt2.method_15037();
            lvt5 = lvt5.method_15037();
            lvt3 = lvt3.method_15038();
            lvt3.field_16497 = this;
            float j = lvt4.field_16500 + h - (lvt2.field_16500 + f) + 1.0F;
            if (j > 0.0F) {
                lvt4.method_15035(this, lvt1).method_15034(this, j);
                f += j;
                g += j;
            }

            h += lvt4.field_16501;
            f += lvt2.field_16501;
            i += lvt5.field_16501;
            g += lvt3.field_16501;
        }

        if (lvt4.method_15038() != null && lvt3.method_15038() == null) {
            lvt3.field_16498 = lvt4.method_15038();
            lvt3.field_16501 += h - g;
        } else {
            if (lvt2.method_15037() != null && lvt5.method_15037() == null) {
                lvt5.field_16498 = lvt2.method_15037();
                lvt5.field_16501 += f - i;
            }

            lvt1 = this;
        }

        return lvt1;
    }

    private void method_15034(class_3361 lvt1, float f) {
        float g = lvt1.field_16495 - this.field_16495;
        if (g != 0.0F) {
            lvt1.field_16502 -= f / g;
            this.field_16502 += f / g;
        }

        lvt1.field_16503 += f;
        lvt1.field_16500 += f;
        lvt1.field_16501 += f;
    }

    private class_3361 method_15035(class_3361 lvt1, class_3361 lvt2) {
        return this.field_16497 != null && lvt1.field_16493.field_16496.contains(this.field_16497) ? this.field_16497 : lvt2;
    }

    private void method_15039() {
        if (this.advancement.getDisplay() != null) {
            this.advancement.getDisplay().method_15003(this.field_16499, this.field_16500);
        }

        if (!this.field_16496.isEmpty()) {
            for (class_3361 lvt2 : this.field_16496) {
                lvt2.method_15039();
            }
        }
    }

    public static void positionChildren(SimpleAdvancement advancement) {
        if (advancement.getDisplay() == null) {
            throw new IllegalArgumentException("Can't position children of an invisible root!");
        }

        class_3361 lvt1 = new class_3361(advancement, null, null, 1, 0);
        lvt1.method_15028();
        float f = lvt1.method_15030(0.0F, 0, lvt1.field_16500);
        if (f < 0.0F) {
            lvt1.method_15029(-f);
        }

        lvt1.method_15039();
    }
}

