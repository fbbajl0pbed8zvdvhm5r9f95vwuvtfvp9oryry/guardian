package net.minecraft.server.dialog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.input.InputControl;
import net.minecraft.server.dialog.submit.ParsedTemplate;
import net.minecraft.server.dialog.submit.SubmitMethod;

public interface InputFormDialog extends Dialog {
    @Override
    MapCodec<? extends InputFormDialog> codec();

    @Override
    default Optional<ClickEvent> onCancel() {
        return Optional.empty();
    }

    record Input(String key, InputControl control) {
        public static final Codec<InputFormDialog.Input> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(InputFormDialog.Input::key),
                    InputControl.MAP_CODEC.forGetter(InputFormDialog.Input::control)
                )
                .apply(instance, InputFormDialog.Input::new)
        );
    }

    record SubmitAction(String id, CommonButtonData buttonData, SubmitMethod method) {
        public static final Codec<InputFormDialog.SubmitAction> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.fieldOf("id").forGetter(InputFormDialog.SubmitAction::id),
                    CommonButtonData.MAP_CODEC.forGetter(InputFormDialog.SubmitAction::buttonData),
                    SubmitMethod.CODEC.fieldOf("on_submit").forGetter(InputFormDialog.SubmitAction::method)
                )
                .apply(instance, InputFormDialog.SubmitAction::new)
        );
    }
}

