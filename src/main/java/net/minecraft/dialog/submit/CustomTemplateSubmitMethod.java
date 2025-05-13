package net.minecraft.dialog.submit;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.util.Identifier;

public record CustomTemplateSubmitMethod(Identifier id, ParsedTemplate template) implements CustomSubmitMethod {
    public static final MapCodec<CustomTemplateSubmitMethod> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Identifier.CODEC.fieldOf("id").forGetter(CustomTemplateSubmitMethod::id),
                ParsedTemplate.CODEC.fieldOf("template").forGetter(CustomTemplateSubmitMethod::template)
            )
            .apply(instance, CustomTemplateSubmitMethod::new)
    );

    @Override
    public MapCodec<CustomTemplateSubmitMethod> getCodec() {
        return CODEC;
    }

    @Override
    public String getSentValue(Map<String, String> data) {
        return this.template.apply(data);
    }
}

