package net.minecraft.dialog.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.dynamic.Codecs;

public record TextInputControl(int width, Text label, boolean labelVisible, String initial) implements InputControl {
    public static final MapCodec<TextInputControl> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codecs.POSITIVE_INT.optionalFieldOf("width", 200).forGetter(TextInputControl::width),
                TextCodecs.CODEC.fieldOf("label").forGetter(TextInputControl::label),
                Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(TextInputControl::labelVisible),
                Codec.STRING.optionalFieldOf("initial", "").forGetter(TextInputControl::initial)
            )
            .apply(instance, TextInputControl::new)
    );

    @Override
    public MapCodec<TextInputControl> getCodec() {
        return CODEC;
    }
}

