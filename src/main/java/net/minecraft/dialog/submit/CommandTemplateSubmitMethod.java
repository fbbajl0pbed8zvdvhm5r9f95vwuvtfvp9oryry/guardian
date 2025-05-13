package net.minecraft.dialog.submit;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CommandTemplateSubmitMethod(ParsedTemplate template) implements SubmitMethod {
    public static final MapCodec<CommandTemplateSubmitMethod> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ParsedTemplate.CODEC.fieldOf("template").forGetter(CommandTemplateSubmitMethod::template))
            .apply(instance, CommandTemplateSubmitMethod::new)
    );

    @Override
    public MapCodec<CommandTemplateSubmitMethod> getCodec() {
        return CODEC;
    }
}

