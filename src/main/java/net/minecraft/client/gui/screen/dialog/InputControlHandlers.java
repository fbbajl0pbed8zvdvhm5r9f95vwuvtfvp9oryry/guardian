package net.minecraft.client.gui.screen.dialog;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.LayoutWidgets;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.dialog.input.BooleanInputControl;
import net.minecraft.dialog.input.InputControl;
import net.minecraft.dialog.input.NumberRangeInputControl;
import net.minecraft.dialog.input.SingleOptionInputControl;
import net.minecraft.dialog.input.TextInputControl;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class InputControlHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends InputControl>, InputControlHandler<?>> INPUT_CONTROL_HANDLERS = new HashMap<>();

    private static <T extends InputControl> void register(MapCodec<T> inputControlCodec, InputControlHandler<? super T> inputControlHandler) {
        INPUT_CONTROL_HANDLERS.put(inputControlCodec, inputControlHandler);
    }

    @Nullable
    private static <T extends InputControl> InputControlHandler<T> getHandler(T inputControl) {
        return (InputControlHandler<T>)INPUT_CONTROL_HANDLERS.get(inputControl.getCodec());
    }

    public static <T extends InputControl> void addControl(T inputControl, Screen screen, InputControlHandler.Output output) {
        InputControlHandler<T> inputControlHandler = getHandler(inputControl);
        if (inputControlHandler == null) {
            LOGGER.warn("Unrecognized input control {}", inputControl);
        } else {
            inputControlHandler.addControl(inputControl, screen, output);
        }
    }

    public static void bootstrap() {
        register(TextInputControl.CODEC, new InputControlHandlers.TextInputControlHandler());
        register(SingleOptionInputControl.CODEC, new InputControlHandlers.SimpleOptionInputControlHandler());
        register(BooleanInputControl.CODEC, new InputControlHandlers.BooleanInputControlHandler());
        register(NumberRangeInputControl.CODEC, new InputControlHandlers.NumberRangeInputControlHandler());
    }

    @Environment(EnvType.CLIENT)
    static class BooleanInputControlHandler implements InputControlHandler<BooleanInputControl> {
        public void addControl(BooleanInputControl booleanInputControl, Screen screen, InputControlHandler.Output output) {
            TextRenderer textRenderer = screen.getTextRenderer();
            CheckboxWidget checkboxWidget = CheckboxWidget.builder(booleanInputControl.label(), textRenderer).checked(booleanInputControl.initial()).build();
            output.accept(checkboxWidget, () -> checkboxWidget.isChecked() ? booleanInputControl.onTrue() : booleanInputControl.onFalse());
        }
    }

    @Environment(EnvType.CLIENT)
    static class NumberRangeInputControlHandler implements InputControlHandler<NumberRangeInputControl> {
        public void addControl(NumberRangeInputControl numberRangeInputControl, Screen screen, InputControlHandler.Output output) {
            float f = numberRangeInputControl.rangeInfo().getInitialSliderProgress();
            InputControlHandlers.NumberRangeInputControlHandler.RangeSliderWidget rangeSliderWidget = new InputControlHandlers.NumberRangeInputControlHandler.RangeSliderWidget(
                numberRangeInputControl, f
            );
            output.accept(rangeSliderWidget, rangeSliderWidget::getValueForLabel);
        }

        @Environment(EnvType.CLIENT)
        static class RangeSliderWidget extends SliderWidget {
            private final NumberRangeInputControl inputControl;

            RangeSliderWidget(NumberRangeInputControl inputControl, double value) {
                super(0, 0, inputControl.width(), 20, getFormattedLabel(inputControl, value), value);
                this.inputControl = inputControl;
            }

            @Override
            protected void updateMessage() {
                this.setMessage(getFormattedLabel(this.inputControl, this.value));
            }

            @Override
            protected void applyValue() {
            }

            public String getValueForLabel() {
                return lerpValueForLabel(this.inputControl, this.value);
            }

            private static String lerpValueForLabel(NumberRangeInputControl inputControl, double value) {
                return valueToString(inputControl.rangeInfo().sliderProgressToValue((float)value));
            }

            private static Text getFormattedLabel(NumberRangeInputControl inputControl, double value) {
                return inputControl.getFormattedLabel(lerpValueForLabel(inputControl, value));
            }

            private static String valueToString(float value) {
                int i = (int)value;
                return i == value ? Integer.toString(i) : Float.toString(value);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class SimpleOptionInputControlHandler implements InputControlHandler<SingleOptionInputControl> {
        public void addControl(SingleOptionInputControl singleOptionInputControl, Screen screen, InputControlHandler.Output output) {
            CyclingButtonWidget.Builder<SingleOptionInputControl.Entry> builder = CyclingButtonWidget.builder(SingleOptionInputControl.Entry::getDisplay)
                .values(singleOptionInputControl.entries())
                .optionTextOmitted(!singleOptionInputControl.labelVisible());
            Optional<SingleOptionInputControl.Entry> optional = singleOptionInputControl.getInitialEntry();
            if (optional.isPresent()) {
                builder = builder.initially(optional.get());
            }

            CyclingButtonWidget<SingleOptionInputControl.Entry> cyclingButtonWidget = builder.build(
                0, 0, singleOptionInputControl.width(), 20, singleOptionInputControl.label()
            );
            output.accept(cyclingButtonWidget, () -> cyclingButtonWidget.getValue().id());
        }
    }

    @Environment(EnvType.CLIENT)
    static class TextInputControlHandler implements InputControlHandler<TextInputControl> {
        public void addControl(TextInputControl textInputControl, Screen screen, InputControlHandler.Output output) {
            TextRenderer textRenderer = screen.getTextRenderer();
            Widget widget;
            Supplier<String> supplier;
            if (textInputControl.multiline().isPresent()) {
                TextInputControl.Multiline multiline = textInputControl.multiline().get();
                int i = multiline.height().orElseGet(() -> {
                    int ix = multiline.maxLines().orElse(4);
                    return 9 * ix + 8;
                });
                EditBoxWidget editBoxWidget = EditBoxWidget.builder().build(textRenderer, textInputControl.width(), i, ScreenTexts.EMPTY);
                editBoxWidget.setText(textInputControl.initial());
                editBoxWidget.setMaxLength(textInputControl.maxLength());
                multiline.maxLines().ifPresent(editBoxWidget::setMaxLines);
                widget = editBoxWidget;
                supplier = editBoxWidget::getText;
            } else {
                TextFieldWidget textFieldWidget = new TextFieldWidget(textRenderer, textInputControl.width(), 20, textInputControl.label());
                textFieldWidget.setText(textInputControl.initial());
                textFieldWidget.setMaxLength(textInputControl.maxLength());
                widget = textFieldWidget;
                supplier = textFieldWidget::getText;
            }

            Widget widget3 = textInputControl.labelVisible() ? LayoutWidgets.createLabeledWidget(textRenderer, widget, textInputControl.label()) : widget;
            output.accept(widget3, supplier);
        }
    }
}

