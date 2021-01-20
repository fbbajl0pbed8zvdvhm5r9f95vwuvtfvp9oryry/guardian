package net.minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.TextureTickListener;

@Environment(EnvType.CLIENT)
class class_1058$class_5790 implements TextureTickListener, AutoCloseable {
    private int field_28470;
    private int field_28471;
    private final List<class_1058$class_5791> field_28472;
    private final int field_28473;
    @Nullable
    private final Sprite.Interpolation field_28474;

    private class_1058$class_5790(Sprite var1, List list, int i, @Nullable Sprite.Interpolation interpolation) {
        this.field_28469 = var1;
        this.field_28472 = list;
        this.field_28473 = i;
        this.field_28474 = interpolation;
    }

    private int method_33446(int i) {
        return i % this.field_28473;
    }

    private int method_33451(int i) {
        return i / this.field_28473;
    }

    private void method_33455(int i) {
        int j = this.method_33446(i) * Sprite.method_33438(this.field_28469);
        int k = this.method_33451(i) * Sprite.method_33441(this.field_28469);
        Sprite.method_24111(this.field_28469, j, k, this.field_28469.images);
    }

    @Override
    public void close() {
        if (this.field_28474 != null) {
            this.field_28474.close();
        }
    }

    @Override
    public void tick() {
        this.field_28471++;
        class_1058$class_5791 lvt1 = this.field_28472.get(this.field_28470);
        if (this.field_28471 >= class_1058$class_5791.method_33457(lvt1)) {
            int i = class_1058$class_5791.method_33458(lvt1);
            this.field_28470 = (this.field_28470 + 1) % this.field_28472.size();
            this.field_28471 = 0;
            int j = class_1058$class_5791.method_33458(this.field_28472.get(this.field_28470));
            if (i != j) {
                this.method_33455(j);
            }
        } else if (this.field_28474 != null) {
            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> Sprite.Interpolation.method_33459(this.field_28474, this));
            } else {
                Sprite.Interpolation.method_33459(this.field_28474, this);
            }
        }
    }

    public void method_33445() {
        this.method_33455(class_1058$class_5791.method_33458(this.field_28472.get(0)));
    }

    public IntStream method_33450() {
        return this.field_28472.stream().mapToInt(lvt0 -> class_1058$class_5791.method_33458(lvt0)).distinct();
    }
}

