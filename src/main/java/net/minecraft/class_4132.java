package net.minecraft;

import java.io.Closeable;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class class_4132 extends AbstractTexture implements Closeable {
    private final Identifier field_20114;
    private final boolean field_20115;
    private final class_4132.class_4133 field_20116;

    public class_4132(Identifier identifier, boolean bl) {
        this.field_20114 = identifier;
        this.field_20115 = bl;
        this.field_20116 = new class_4132.class_4133(0, 0, 256, 256);
        TextureUtil.method_19531(bl ? class_4277.class_4279.RGBA : class_4277.class_4279.INTENSITY, this.getGlId(), 256, 256);
    }

    @Override
    public void load(ResourceManager manager) {
    }

    @Override
    public void close() {
        this.clearGlId();
    }

    @Nullable
    public class_4136 method_18470(class_4135 lvt1) {
        if (lvt1.method_18475() != this.field_20115) {
            return null;
        } else {
            class_4132.class_4133 lvt2 = this.field_20116.method_18471(lvt1);
            if (lvt2 != null) {
                this.method_19530();
                lvt1.method_18473(lvt2.field_20117, lvt2.field_20118);
                float f = 256.0F;
                float g = 256.0F;
                float h = 0.01F;
                return new class_4136(
                    this.field_20114,
                    (lvt2.field_20117 + 0.01F) / 256.0F,
                    (lvt2.field_20117 - 0.01F + lvt1.method_18472()) / 256.0F,
                    (lvt2.field_20118 + 0.01F) / 256.0F,
                    (lvt2.field_20118 - 0.01F + lvt1.method_18474()) / 256.0F,
                    lvt1.method_18477(),
                    lvt1.method_18478(),
                    lvt1.method_18479(),
                    lvt1.method_18480()
                );
            } else {
                return null;
            }
        }
    }

    public Identifier method_18469() {
        return this.field_20114;
    }

    @Environment(EnvType.CLIENT)
    static class class_4133 {
        final int field_20117;
        final int field_20118;
        final int field_20119;
        final int field_20120;
        class_4132.class_4133 field_20121;
        class_4132.class_4133 field_20122;
        boolean field_20123;

        private class_4133(int i, int j, int k, int l) {
            this.field_20117 = i;
            this.field_20118 = j;
            this.field_20119 = k;
            this.field_20120 = l;
        }

        @Nullable
        class_4132.class_4133 method_18471(class_4135 lvt1) {
            if (this.field_20121 != null && this.field_20122 != null) {
                class_4132.class_4133 lvt2 = this.field_20121.method_18471(lvt1);
                if (lvt2 == null) {
                    lvt2 = this.field_20122.method_18471(lvt1);
                }

                return lvt2;
            } else {
                if (this.field_20123) {
                    return null;
                }

                int i = lvt1.method_18472();
                int j = lvt1.method_18474();
                if (i > this.field_20119 || j > this.field_20120) {
                    return null;
                }

                if (i == this.field_20119 && j == this.field_20120) {
                    this.field_20123 = true;
                    return this;
                }

                int k = this.field_20119 - i;
                int l = this.field_20120 - j;
                if (k > l) {
                    this.field_20121 = new class_4132.class_4133(this.field_20117, this.field_20118, i, this.field_20120);
                    this.field_20122 = new class_4132.class_4133(this.field_20117 + i + 1, this.field_20118, this.field_20119 - i - 1, this.field_20120);
                } else {
                    this.field_20121 = new class_4132.class_4133(this.field_20117, this.field_20118, this.field_20119, j);
                    this.field_20122 = new class_4132.class_4133(this.field_20117, this.field_20118 + j + 1, this.field_20119, this.field_20120 - j - 1);
                }

                return this.field_20121.method_18471(lvt1);
            }
        }
    }
}

