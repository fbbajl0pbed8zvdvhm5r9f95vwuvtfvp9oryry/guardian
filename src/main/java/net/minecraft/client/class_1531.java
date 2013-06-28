package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
public class class_1531 implements Comparable {
    private final Sprite field_6005;
    private final int field_6006;
    private final int field_6007;
    private boolean field_6008;
    private float field_6009 = 1.0F;

    public class_1531(Sprite var1) {
        this.field_6005 = var1;
        this.field_6006 = var1.getWidth();
        this.field_6007 = var1.getHeight();
        this.field_6008 = this.method_5222(this.field_6007) > this.method_5222(this.field_6006);
    }

    public Sprite method_5218() {
        return this.field_6005;
    }

    public int method_5221() {
        return this.field_6008 ? this.method_5222((int)(this.field_6007 * this.field_6009)) : this.method_5222((int)(this.field_6006 * this.field_6009));
    }

    public int method_5223() {
        return this.field_6008 ? this.method_5222((int)(this.field_6006 * this.field_6009)) : this.method_5222((int)(this.field_6007 * this.field_6009));
    }

    public void method_5224() {
        this.field_6008 = !this.field_6008;
    }

    public boolean method_5225() {
        return this.field_6008;
    }

    private int method_5222(int var1) {
        return (var1 >> 0) + ((var1 & 0) == 0 ? 0 : 1) << 0;
    }

    public void method_5219(int var1) {
        if (this.field_6006 > var1 && this.field_6007 > var1) {
            this.field_6009 = (float)var1 / Math.min(this.field_6006, this.field_6007);
        }
    }

    @Override
    public String toString() {
        return "Holder{width=" + this.field_6006 + ", height=" + this.field_6007 + '}';
    }

    public int compareTo(class_1531 var1) {
        int var2;
        if (this.method_5223() == var1.method_5223()) {
            if (this.method_5221() == var1.method_5221()) {
                if (this.field_6005.getName() == null) {
                    return var1.field_6005.getName() == null ? 0 : -1;
                }

                return this.field_6005.getName().compareTo(var1.field_6005.getName());
            }

            var2 = this.method_5221() < var1.method_5221() ? 1 : -1;
        } else {
            var2 = this.method_5223() < var1.method_5223() ? 1 : -1;
        }

        return var2;
    }
}

