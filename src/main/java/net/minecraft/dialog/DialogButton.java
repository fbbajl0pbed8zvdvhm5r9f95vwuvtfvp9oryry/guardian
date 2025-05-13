package net.minecraft.dialog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.text.ClickEvent;

public record DialogButton(DialogButtonData buttonData, Optional<ClickEvent> onClick) {
    public static final MapCodec<DialogButton> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogButtonData.CODEC.forGetter(DialogButton::buttonData), ClickEvent.CODEC.optionalFieldOf("on_click").forGetter(DialogButton::onClick)
            )
            .apply(instance, DialogButton::new)
    );
    public static final Codec<DialogButton> CODEC = MAP_CODEC.codec();
}

