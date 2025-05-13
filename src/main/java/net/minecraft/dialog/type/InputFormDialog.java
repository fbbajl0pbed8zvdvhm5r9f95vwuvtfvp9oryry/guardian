package net.minecraft.dialog.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.input.InputControl;
import net.minecraft.dialog.submit.ParsedTemplate;
import net.minecraft.dialog.submit.SubmitMethod;
import net.minecraft.text.ClickEvent;

public interface InputFormDialog extends Dialog {
    @Override
    MapCodec<? extends InputFormDialog> getCodec();

    @Override
    default Optional<ClickEvent> onCancel() {
        return Optional.empty();
    }

    record DialogAction(String id, DialogButtonData buttonData, SubmitMethod method) {
        public static final Codec<InputFormDialog.DialogAction> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.fieldOf("id").forGetter(InputFormDialog.DialogAction::id),
                    DialogButtonData.CODEC.forGetter(InputFormDialog.DialogAction::buttonData),
                    SubmitMethod.CODEC.fieldOf("on_submit").forGetter(InputFormDialog.DialogAction::method)
                )
                .apply(instance, InputFormDialog.DialogAction::new)
        );
    }

    record DialogInput(String key, InputControl control) {
        public static final Codec<InputFormDialog.DialogInput> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ParsedTemplate.NAME_CODEC.fieldOf("key").forGetter(InputFormDialog.DialogInput::key),
                    InputControl.CODEC.forGetter(InputFormDialog.DialogInput::control)
                )
                .apply(instance, InputFormDialog.DialogInput::new)
        );
    }
}

