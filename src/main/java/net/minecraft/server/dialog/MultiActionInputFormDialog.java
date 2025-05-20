package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.ExtraCodecs;

public record MultiActionInputFormDialog(CommonDialogData common, List<InputFormDialog.Input> inputs, List<InputFormDialog.SubmitAction> actions, int columns)
    implements InputFormDialog {
    public static final MapCodec<MultiActionInputFormDialog> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonDialogData.MAP_CODEC.forGetter(MultiActionInputFormDialog::common),
                ExtraCodecs.nonEmptyList(InputFormDialog.Input.CODEC.listOf()).fieldOf("inputs").forGetter(MultiActionInputFormDialog::inputs),
                ExtraCodecs.nonEmptyList(InputFormDialog.SubmitAction.CODEC.listOf()).fieldOf("actions").forGetter(MultiActionInputFormDialog::actions),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(MultiActionInputFormDialog::columns)
            )
            .apply(instance, MultiActionInputFormDialog::new)
    );

    @Override
    public MapCodec<MultiActionInputFormDialog> codec() {
        return MAP_CODEC;
    }
}

