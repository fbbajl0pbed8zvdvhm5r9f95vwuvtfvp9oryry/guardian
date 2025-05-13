package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.text.ClickEvent;
import net.minecraft.util.dynamic.Codecs;

public record DialogListDialog(DialogCommonData common, RegistryEntryList<Dialog> dialogs, Optional<ClickEvent> onCancel, int columns, int buttonWidth)
    implements ColumnsDialog {
    public static final MapCodec<DialogListDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(DialogListDialog::common),
                Dialog.ENTRY_LIST_CODEC.fieldOf("dialogs").forGetter(DialogListDialog::dialogs),
                ClickEvent.CODEC.optionalFieldOf("on_cancel").forGetter(DialogListDialog::onCancel),
                Codecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(DialogListDialog::columns),
                Codecs.POSITIVE_INT.optionalFieldOf("button_width", 150).forGetter(DialogListDialog::buttonWidth)
            )
            .apply(instance, DialogListDialog::new)
    );

    @Override
    public MapCodec<DialogListDialog> getCodec() {
        return CODEC;
    }
}

