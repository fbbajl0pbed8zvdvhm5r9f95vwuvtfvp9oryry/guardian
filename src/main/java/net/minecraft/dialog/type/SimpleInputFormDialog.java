package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.util.dynamic.Codecs;

public record SimpleInputFormDialog(DialogCommonData common, List<InputFormDialog.DialogInput> inputs, InputFormDialog.DialogAction action)
    implements InputFormDialog {
    public static final MapCodec<SimpleInputFormDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(SimpleInputFormDialog::common),
                Codecs.nonEmptyList(InputFormDialog.DialogInput.CODEC.listOf()).fieldOf("inputs").forGetter(SimpleInputFormDialog::inputs),
                InputFormDialog.DialogAction.CODEC.fieldOf("action").forGetter(SimpleInputFormDialog::action)
            )
            .apply(instance, SimpleInputFormDialog::new)
    );

    @Override
    public MapCodec<SimpleInputFormDialog> getCodec() {
        return CODEC;
    }
}

