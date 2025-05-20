package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.util.dynamic.Codecs;

public record MultiActionInputFormDialog(
    DialogCommonData common, List<InputFormDialog.DialogInput> inputs, List<InputFormDialog.DialogAction> actions, int columns
) implements InputFormDialog {
    public static final MapCodec<MultiActionInputFormDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(MultiActionInputFormDialog::common),
                Codecs.nonEmptyList(InputFormDialog.DialogInput.CODEC.listOf()).fieldOf("inputs").forGetter(MultiActionInputFormDialog::inputs),
                Codecs.nonEmptyList(InputFormDialog.DialogAction.CODEC.listOf()).fieldOf("actions").forGetter(MultiActionInputFormDialog::actions),
                Codecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(MultiActionInputFormDialog::columns)
            )
            .apply(instance, MultiActionInputFormDialog::new)
    );

    @Override
    public MapCodec<MultiActionInputFormDialog> getCodec() {
        return CODEC;
    }
}

