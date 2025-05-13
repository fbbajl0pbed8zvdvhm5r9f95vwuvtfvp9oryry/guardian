package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.text.ClickEvent;
import net.minecraft.util.dynamic.Codecs;

public record MultiActionDialog(DialogCommonData common, List<DialogButton> actions, Optional<ClickEvent> onCancel, int columns) implements ColumnsDialog {
    public static final MapCodec<MultiActionDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(MultiActionDialog::common),
                Codecs.nonEmptyList(DialogButton.CODEC.listOf()).fieldOf("actions").forGetter(MultiActionDialog::actions),
                ClickEvent.CODEC.optionalFieldOf("on_cancel").forGetter(MultiActionDialog::onCancel),
                Codecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(MultiActionDialog::columns)
            )
            .apply(instance, MultiActionDialog::new)
    );

    @Override
    public MapCodec<MultiActionDialog> getCodec() {
        return CODEC;
    }
}

