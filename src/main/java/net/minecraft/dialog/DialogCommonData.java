package net.minecraft.dialog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.dialog.body.DialogBody;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;

public record DialogCommonData(Text title, Optional<Text> externalTitle, boolean canCloseWithEscape, List<DialogBody> body) {
    public static final MapCodec<DialogCommonData> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                TextCodecs.CODEC.fieldOf("title").forGetter(DialogCommonData::title),
                TextCodecs.CODEC.optionalFieldOf("external_title").forGetter(DialogCommonData::externalTitle),
                Codec.BOOL.optionalFieldOf("can_close_with_escape", true).forGetter(DialogCommonData::canCloseWithEscape),
                DialogBody.LIST_CODEC.optionalFieldOf("body", List.of()).forGetter(DialogCommonData::body)
            )
            .apply(instance, DialogCommonData::new)
    );

    public Text getExternalTitle() {
        return this.externalTitle.orElse(this.title);
    }
}

