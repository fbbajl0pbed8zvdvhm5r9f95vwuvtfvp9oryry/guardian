package net.minecraft.client.render.font;

import java.io.Closeable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;

@Environment(EnvType.CLIENT)
public interface RawGlyph extends Closeable {
    int getPixelWidth();

    int getPixelHeight();

    float m_7423871();

    void upload(NativeImage nativeImage, int i, int j);

    @Override
    default void close() {
    }

    default float getLeft() {
        return this.getPixelWidth();
    }

    default float getUp() {
        return this.getPixelHeight();
    }

    default float m_4192644() {
        return 0.0F;
    }

    default float getRight() {
        return this.getLeft();
    }

    default float m_1020198() {
        return 0.0F;
    }

    default float getDown() {
        return this.getUp();
    }
}

