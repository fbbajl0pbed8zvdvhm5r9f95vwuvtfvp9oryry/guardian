package net.minecraft.server.dialog.submit;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;

public record CustomForm(ResourceLocation id) implements CustomSubmitMethod {
    private static final char ENTRY_SEPARATOR = '\n';
    private static final char KEY_VALUE_SEPARATOR = '\t';
    private static final Escaper ESCAPER = Escapers.builder().addEscape('\n', "\\n").addEscape('\t', "\\t").build();
    public static final MapCodec<CustomForm> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ResourceLocation.CODEC.fieldOf("id").forGetter(CustomForm::id)).apply(instance, CustomForm::new)
    );

    @Override
    public MapCodec<CustomForm> mapCodec() {
        return MAP_CODEC;
    }

    @Override
    public String payload(Map<String, String> map) {
        return map.entrySet().stream().map(entry -> entry.getKey() + "\t" + ESCAPER.escape(entry.getValue())).collect(Collectors.joining(String.valueOf('\n')));
    }
}

