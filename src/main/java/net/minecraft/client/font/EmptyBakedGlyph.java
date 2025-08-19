package net.minecraft.client.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11759;
import net.minecraft.class_11767;
import net.minecraft.class_11768;
import net.minecraft.text.Style;

@Environment(EnvType.CLIENT)
public class EmptyBakedGlyph implements class_11759 {
    final Glyph field_62143;

    public EmptyBakedGlyph(float f) {
        this.field_62143 = Glyph.method_73329(f);
    }

    @Override
    public Glyph method_73331() {
        return this.field_62143;
    }

    @Override
    public class_11768 method_73332(class_11759.class_11760 lvt1) {
        return new class_11768() {
            @Override
            public Glyph method_73398() {
                return EmptyBakedGlyph.this.field_62143;
            }

            @Nullable
            @Override
            public class_11767 method_73399(float f, float g, int i, int j, Style style, float h, float k) {
                return null;
            }
        };
    }
}

