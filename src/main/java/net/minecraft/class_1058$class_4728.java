package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
final class class_1058$class_4728 implements AutoCloseable {
    private final NativeImage[] field_21758;

    private class_1058$class_4728(Sprite var1, class_1058$class_4727 lvt2, int i) {
        this.field_21757 = var1;
        this.field_21758 = new NativeImage[i + 1];

        for (int j = 0; j < this.field_21758.length; j++) {
            int k = class_1058$class_4727.method_24124(lvt2) >> j;
            int l = class_1058$class_4727.method_24126(lvt2) >> j;
            if (this.field_21758[j] == null) {
                this.field_21758[j] = new NativeImage(k, l, false);
            }
        }
    }

    private void method_24128() {
        double d = 1.0
            - (double)Sprite.method_24110(this.field_21757) / Sprite.method_24115(this.field_21757).getFrameTime(Sprite.method_24113(this.field_21757));
        int i = Sprite.method_24115(this.field_21757).getFrameIndex(Sprite.method_24113(this.field_21757));
        int j = Sprite.method_24115(this.field_21757).getFrameCount() == 0
            ? this.field_21757.getFrameCount()
            : Sprite.method_24115(this.field_21757).getFrameCount();
        int k = Sprite.method_24115(this.field_21757).getFrameIndex((Sprite.method_24113(this.field_21757) + 1) % j);
        if (i != k && k >= 0 && k < this.field_21757.getFrameCount()) {
            for (int l = 0; l < this.field_21758.length; l++) {
                int m = class_1058$class_4727.method_24124(Sprite.method_24116(this.field_21757)) >> l;
                int n = class_1058$class_4727.method_24126(Sprite.method_24116(this.field_21757)) >> l;

                for (int o = 0; o < n; o++) {
                    for (int p = 0; p < m; p++) {
                        int q = this.method_24130(i, l, p, o);
                        int r = this.method_24130(k, l, p, o);
                        int s = this.method_24129(d, q >> 16 & 0xFF, r >> 16 & 0xFF);
                        int t = this.method_24129(d, q >> 8 & 0xFF, r >> 8 & 0xFF);
                        int u = this.method_24129(d, q & 0xFF, r & 0xFF);
                        this.field_21758[l].setPixelRgba(p, o, q & 0xFF000000 | s << 16 | t << 8 | u);
                    }
                }
            }

            Sprite.method_24111(this.field_21757, 0, 0, this.field_21758);
        }
    }

    private int method_24130(int i, int j, int k, int l) {
        return this.field_21757.images[j]
            .getPixelRgba(
                k + (Sprite.method_24117(this.field_21757)[i] * class_1058$class_4727.method_24124(Sprite.method_24116(this.field_21757)) >> j),
                l + (Sprite.method_24118(this.field_21757)[i] * class_1058$class_4727.method_24126(Sprite.method_24116(this.field_21757)) >> j)
            );
    }

    private int method_24129(double d, int i, int j) {
        return (int)(d * i + (1.0 - d) * j);
    }

    @Override
    public void close() {
        for (NativeImage nativeImage : this.field_21758) {
            if (nativeImage != null) {
                nativeImage.close();
            }
        }
    }
}

