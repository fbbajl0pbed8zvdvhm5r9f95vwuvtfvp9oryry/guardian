package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.ExtraCodecs;

public record SimpleInputFormDialog(CommonDialogData common, List<InputFormDialog.Input> inputs, InputFormDialog.SubmitAction action) implements InputFormDialog {
    public static final MapCodec<SimpleInputFormDialog> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonDialogData.MAP_CODEC.forGetter(SimpleInputFormDialog::common),
                ExtraCodecs.nonEmptyList(InputFormDialog.Input.CODEC.listOf()).fieldOf("inputs").forGetter(SimpleInputFormDialog::inputs),
                InputFormDialog.SubmitAction.CODEC.fieldOf("action").forGetter(SimpleInputFormDialog::action)
            )
            .apply(instance, SimpleInputFormDialog::new)
    );

    @Override
    public MapCodec<SimpleInputFormDialog> codec() {
        return MAP_CODEC;
    }
}

