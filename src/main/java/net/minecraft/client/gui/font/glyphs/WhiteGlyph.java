package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.RawGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
public enum WhiteGlyph implements RawGlyph {
    INSTANCE;

    private static final int WIDTH = 5;
    private static final int HEIGHT = 8;
    private static final NativeImage IMAGE_DATA = (NativeImage)Util.make(new NativeImage(NativeImage.Format.RGBA, 5, 8, false), (nativeImage) -> {
        for(int i = 0; i < 8; ++i) {
            for(int j = 0; j < 5; ++j) {
                boolean var10000;
                if (j != 0 && j + 1 != 5 && i != 0 && i + 1 != 8) {
                    var10000 = false;
                } else {
                    var10000 = true;
                }

                nativeImage.setPixelRGBA(j, i, -1);
            }
        }

        nativeImage.untrack();
    });

    public int getPixelWidth() {
        return 5;
    }

    public int getPixelHeight() {
        return 8;
    }

    public float getAdvance() {
        return 6.0F;
    }

    public float getOversample() {
        return 1.0F;
    }

    public void upload(int i, int j) {
        IMAGE_DATA.upload(0, i, j, false);
    }

    public boolean isColored() {
        return true;
    }
}

