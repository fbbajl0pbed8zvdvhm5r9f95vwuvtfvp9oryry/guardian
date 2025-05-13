package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.util.ExtraCodecs;

public record DialogListDialog(CommonDialogData common, HolderSet<Dialog> dialogs, Optional<ClickEvent> onCancel, int columns, int buttonWidth)
    implements ButtonListDialog {
    public static final MapCodec<DialogListDialog> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonDialogData.MAP_CODEC.forGetter(DialogListDialog::common),
                Dialog.LIST_CODEC.fieldOf("dialogs").forGetter(DialogListDialog::dialogs),
                ClickEvent.CODEC.optionalFieldOf("on_cancel").forGetter(DialogListDialog::onCancel),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(DialogListDialog::columns),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("button_width", 150).forGetter(DialogListDialog::buttonWidth)
            )
            .apply(instance, DialogListDialog::new)
    );

    @Override
    public MapCodec<DialogListDialog> codec() {
        return MAP_CODEC;
    }
}

