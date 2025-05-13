package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.util.ExtraCodecs;

public record MultiActionDialog(CommonDialogData common, List<ClickAction> actions, Optional<ClickEvent> onCancel, int columns) implements ButtonListDialog {
    public static final MapCodec<MultiActionDialog> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonDialogData.MAP_CODEC.forGetter(MultiActionDialog::common),
                ExtraCodecs.nonEmptyList(ClickAction.CODEC.listOf()).fieldOf("actions").forGetter(MultiActionDialog::actions),
                ClickEvent.CODEC.optionalFieldOf("on_cancel").forGetter(MultiActionDialog::onCancel),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(MultiActionDialog::columns)
            )
            .apply(instance, MultiActionDialog::new)
    );

    @Override
    public MapCodec<MultiActionDialog> codec() {
        return MAP_CODEC;
    }
}

