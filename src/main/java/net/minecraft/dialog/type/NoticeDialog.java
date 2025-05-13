package net.minecraft.dialog.type;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.ClickEvent;

public record NoticeDialog(DialogCommonData common, DialogButton button) implements SimpleDialog {
    public static final DialogButton OK_BUTTON = new DialogButton(new DialogButtonData(ScreenTexts.OK, 150), Optional.empty());
    public static final MapCodec<NoticeDialog> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                DialogCommonData.CODEC.forGetter(NoticeDialog::common), DialogButton.CODEC.optionalFieldOf("action", OK_BUTTON).forGetter(NoticeDialog::button)
            )
            .apply(instance, NoticeDialog::new)
    );

    @Override
    public MapCodec<NoticeDialog> getCodec() {
        return CODEC;
    }

    @Override
    public Optional<ClickEvent> onCancel() {
        return this.button.onClick();
    }

    @Override
    public List<DialogButton> getButtons() {
        return List.of(this.button);
    }
}

