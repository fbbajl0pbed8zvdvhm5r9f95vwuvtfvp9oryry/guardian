package net.minecraft.client.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface OnceBakedGlyph {
    Glyph glyph();

    BakedGlyph bakedGlyph();
}

