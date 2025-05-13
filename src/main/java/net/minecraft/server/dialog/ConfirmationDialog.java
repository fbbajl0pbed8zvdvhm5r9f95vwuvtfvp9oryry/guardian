package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.ClickEvent;

public record ConfirmationDialog(CommonDialogData common, ClickAction yesButton, ClickAction noButton) implements SimpleDialog {
    public static final MapCodec<ConfirmationDialog> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                CommonDialogData.MAP_CODEC.forGetter(ConfirmationDialog::common),
                ClickAction.CODEC.fieldOf("yes").forGetter(ConfirmationDialog::yesButton),
                ClickAction.CODEC.fieldOf("no").forGetter(ConfirmationDialog::noButton)
            )
            .apply(instance, ConfirmationDialog::new)
    );

    @Override
    public MapCodec<ConfirmationDialog> codec() {
        return MAP_CODEC;
    }

    @Override
    public Optional<ClickEvent> onCancel() {
        return this.noButton.onClick();
    }

    @Override
    public List<ClickAction> mainActions() {
        return List.of(this.yesButton, this.noButton);
    }
}

