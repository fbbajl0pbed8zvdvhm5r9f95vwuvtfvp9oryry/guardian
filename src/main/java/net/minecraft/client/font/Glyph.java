package net.minecraft.client.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Glyph {
    float getAdvance();

    default float getAdvance(boolean bold) {
        return this.getAdvance() + (bold ? this.getBoldOffset() : 0.0F);
    }

    default float getBoldOffset() {
        return 1.0F;
    }

    default float getShadowOffset() {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    interface BakeableGlyph extends Glyph {
        @Nullable
        BakedGlyph bake(GlyphBaker baker);
    }

    @Environment(EnvType.CLIENT)
    interface EmptyGlyph extends Glyph.BakeableGlyph {
        @Override
        default BakedGlyph bake(GlyphBaker baker) {
            return EmptyBakedGlyph.INSTANCE;
        }
    }
}

