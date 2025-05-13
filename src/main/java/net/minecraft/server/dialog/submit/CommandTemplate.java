package net.minecraft.server.dialog.submit;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CommandTemplate(ParsedTemplate template) implements SubmitMethod {
    public static final MapCodec<CommandTemplate> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ParsedTemplate.CODEC.fieldOf("template").forGetter(CommandTemplate::template)).apply(instance, CommandTemplate::new)
    );

    @Override
    public MapCodec<CommandTemplate> mapCodec() {
        return MAP_CODEC;
    }
}

