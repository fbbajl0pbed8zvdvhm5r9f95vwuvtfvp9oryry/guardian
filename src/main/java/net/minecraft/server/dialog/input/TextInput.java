package net.minecraft.server.dialog.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;

public record TextInput(int width, Component label, boolean labelVisible, String initial) implements InputControl {
    public static final MapCodec<TextInput> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("width", 200).forGetter(TextInput::width),
                ComponentSerialization.CODEC.fieldOf("label").forGetter(TextInput::label),
                Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(TextInput::labelVisible),
                Codec.STRING.optionalFieldOf("initial", "").forGetter(TextInput::initial)
            )
            .apply(instance, TextInput::new)
    );

    @Override
    public MapCodec<TextInput> mapCodec() {
        return MAP_CODEC;
    }
}

