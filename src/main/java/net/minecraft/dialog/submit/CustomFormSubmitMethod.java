package net.minecraft.dialog.submit;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;

public record CustomFormSubmitMethod(Identifier id) implements CustomSubmitMethod {
    private static final char NEW_LINE_CHARACTER = '\n';
    private static final char TAB_CHARACTER = '\t';
    private static final Escaper ESCAPER = Escapers.builder().addEscape('\n', "\\n").addEscape('\t', "\\t").build();
    public static final MapCodec<CustomFormSubmitMethod> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(CustomFormSubmitMethod::id)).apply(instance, CustomFormSubmitMethod::new)
    );

    @Override
    public MapCodec<CustomFormSubmitMethod> getCodec() {
        return CODEC;
    }

    @Override
    public String getSentValue(Map<String, String> data) {
        return data.entrySet()
            .stream()
            .map(entry -> entry.getKey() + "\t" + ESCAPER.escape(entry.getValue()))
            .collect(Collectors.joining(String.valueOf('\n')));
    }
}

