package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextureStitcher;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
public class class_1531 implements Comparable {
    private final Sprite field_6005;
    private final int field_6006;
    private final int field_6007;
    private final int field_8086;
    private boolean field_6008;
    private float field_6009 = 1.0F;

    public class_1531(Sprite var1, int var2) {
        this.field_6005 = var1;
        this.field_6006 = var1.getWidth();
        this.field_6007 = var1.getHeight();
        this.field_8086 = var2;
        this.field_6008 = TextureStitcher.method_6998(this.field_6007, var2) > TextureStitcher.method_6998(this.field_6006, var2);
    }

    public Sprite method_5218() {
        return this.field_6005;
    }

    public int method_7000() {
        return this.field_6008
            ? TextureStitcher.method_6998((int)(this.field_6007 * this.field_6009), this.field_8086)
            : TextureStitcher.method_6998((int)(this.field_6006 * this.field_6009), this.field_8086);
    }

    public int method_7001() {
        return this.field_6008
            ? TextureStitcher.method_6998((int)(this.field_6006 * this.field_6009), this.field_8086)
            : TextureStitcher.method_6998((int)(this.field_6007 * this.field_6009), this.field_8086);
    }

    public void method_5224() {
        this.field_6008 = !this.field_6008;
    }

    public boolean method_5225() {
        return this.field_6008;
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
        if (this.method_7001() == var1.method_7001()) {
            if (this.method_7000() == var1.method_7000()) {
                if (this.field_6005.getName() == null) {
                    return var1.field_6005.getName() == null ? 0 : -1;
                }

                return this.field_6005.getName().compareTo(var1.field_6005.getName());
            }

            var2 = this.method_7000() < var1.method_7000() ? 1 : -1;
        } else {
            var2 = this.method_7001() < var1.method_7001() ? 1 : -1;
        }

        return var2;
    }
}

