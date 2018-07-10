package net.minecraft.client.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RawGlyph {
    int getPixelWidth();

    int getPixelHeight();

    float m_92263145();

    default float m_96805892() {
        return 1.0F;
    }

    default float m_32954847() {
        return 1.0F;
    }

    void upload(int i, int j);

    boolean isColored();

    float getOversample();

    default float getLeft() {
        return this.m_60181920();
    }

    default float getRight() {
        return this.getLeft() + this.getPixelWidth() / this.getOversample();
    }

    default float getUp() {
        return this.getBearingY();
    }

    default float getDown() {
        return this.getUp() + this.getPixelHeight() / this.getOversample();
    }

    default float m_60181920() {
        return 0.0F;
    }

    default float getBearingY() {
        return 3.0F;
    }
}

