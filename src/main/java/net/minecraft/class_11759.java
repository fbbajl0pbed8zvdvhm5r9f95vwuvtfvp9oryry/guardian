package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.RenderableGlyph;

@Environment(EnvType.CLIENT)
public interface class_11759 {
    Glyph method_73331();

    class_11768 method_73332(class_11759.class_11760 var1);

    @Environment(EnvType.CLIENT)
    interface class_11760 {
        class_11768 method_73334(Glyph glyph, RenderableGlyph renderableGlyph);

        class_11768 method_73333();
    }
}

