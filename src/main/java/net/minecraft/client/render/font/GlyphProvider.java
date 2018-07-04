package net.minecraft.client.render.font;

import java.io.Closeable;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface GlyphProvider extends Closeable {
    @Override
    default void close() {
    }

    @Nullable
    default RawGlyph getGlyph(char c) {
        return null;
    }
}

