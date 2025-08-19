package net.minecraft.client.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public interface GlyphProvider {
    net.minecraft.client.info.BakedGlyph get(int codePoint);

    net.minecraft.client.info.BakedGlyph getObfuscated(Random random, int width);
}

