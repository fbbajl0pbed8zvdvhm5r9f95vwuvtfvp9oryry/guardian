package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.text.ClickEvent;

public record ConfirmationDialog(DialogCommonData common, DialogButton yesButton, DialogButton noButton) implements SimpleDialog {
    public static final MapCodec<ConfirmationDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(ConfirmationDialog::common),
                DialogButton.CODEC.fieldOf("yes").forGetter(ConfirmationDialog::yesButton),
                DialogButton.CODEC.fieldOf("no").forGetter(ConfirmationDialog::noButton)
            )
            .apply(instance, ConfirmationDialog::new)
    );

    @Override
    public MapCodec<ConfirmationDialog> getCodec() {
        return CODEC;
    }

    @Override
    public Optional<ClickEvent> onCancel() {
        return this.noButton.onClick();
    }

    @Override
    public List<DialogButton> getButtons() {
        return List.of(this.yesButton, this.noButton);
    }
}

