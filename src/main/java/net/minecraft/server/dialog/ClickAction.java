package net.minecraft.server.dialog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.chat.ClickEvent;

public record ClickAction(CommonButtonData buttonData, Optional<ClickEvent> onClick) {
    public static final MapCodec<ClickAction> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonButtonData.MAP_CODEC.forGetter(ClickAction::buttonData), ClickEvent.CODEC.optionalFieldOf("on_click").forGetter(ClickAction::onClick)
            )
            .apply(instance, ClickAction::new)
    );
    public static final Codec<ClickAction> CODEC = MAP_CODEC.codec();
}

