package net.minecraft.server.dialog.submit;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public record CustomTemplate(ResourceLocation id, ParsedTemplate template) implements CustomSubmitMethod {
    public static final MapCodec<CustomTemplate> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(CustomTemplate::id),
                ParsedTemplate.CODEC.fieldOf("template").forGetter(CustomTemplate::template)
            )
            .apply(instance, CustomTemplate::new)
    );

    @Override
    public MapCodec<CustomTemplate> mapCodec() {
        return MAP_CODEC;
    }

    @Override
    public String payload(Map<String, String> map) {
        return this.template.instantiate(map);
    }
}

