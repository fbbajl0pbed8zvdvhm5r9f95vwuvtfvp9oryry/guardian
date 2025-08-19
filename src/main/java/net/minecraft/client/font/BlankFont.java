package net.minecraft.client.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11759;
import net.minecraft.class_11768;

@Environment(EnvType.CLIENT)
public class BlankFont implements Font {
    private static final class_11759 field_62129 = new class_11759() {
        @Override
        public Glyph method_73331() {
            return BuiltinEmptyGlyph.MISSING;
        }

        @Override
        public class_11768 method_73332(class_11759.class_11760 lvt1) {
            return lvt1.method_73333();
        }
    };

    @Nullable
    @Override
    public class_11759 getGlyph(int codePoint) {
        return field_62129;
    }

    @Override
    public IntSet getProvidedGlyphs() {
        return IntSets.EMPTY_SET;
    }
}

