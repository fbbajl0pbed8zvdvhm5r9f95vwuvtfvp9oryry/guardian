package net.minecraft.unmapped;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.RawGlyph;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.MissingGlyph;

@Environment(EnvType.CLIENT)
public class C_93207446 implements GlyphProvider {
    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        return MissingGlyph.INSTANCE;
    }
}

