package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.MissingGlyph;
import net.minecraft.client.render.font.RawGlyph;

@Environment(EnvType.CLIENT)
public class C_93207446 implements GlyphProvider {
    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        return MissingGlyph.INSTANCE;
    }
}

