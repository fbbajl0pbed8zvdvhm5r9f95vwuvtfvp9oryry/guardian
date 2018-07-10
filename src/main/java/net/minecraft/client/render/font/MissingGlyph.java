package net.minecraft.client.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public enum MissingGlyph implements RawGlyph {
    INSTANCE;

    private static final NativeImage IMAGE_DATA = Utils.make(new NativeImage(NativeImage.Format.LUMINANCE, 5, 8, false), nativeImage -> {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 5; j++) {
                boolean bl = j == 0 || j + 1 == 5 || i == 0 || i + 1 == 8;
                nativeImage.m_38414216(j, i, (byte)(bl ? 255 : 0));
            }
        }

        nativeImage.untrack();
    });

    @Override
    public int getPixelWidth() {
        return 5;
    }

    @Override
    public int getPixelHeight() {
        return 8;
    }

    @Override
    public float m_92263145() {
        return 6.0F;
    }

    @Override
    public float getOversample() {
        return 1.0F;
    }

    @Override
    public void upload(int i, int j) {
        IMAGE_DATA.upload(0, i, j, false);
    }

    @Override
    public boolean isColored() {
        return false;
    }
}

