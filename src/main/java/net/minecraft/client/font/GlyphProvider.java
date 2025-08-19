package net.minecraft.client.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11768;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public interface GlyphProvider {
    class_11768 get(int codePoint);

    class_11768 getObfuscated(Random random, int width);
}

