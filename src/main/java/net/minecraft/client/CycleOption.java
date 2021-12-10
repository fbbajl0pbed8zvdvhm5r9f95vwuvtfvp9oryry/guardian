package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class CycleOption<T> extends Option {
    private final CycleOption.OptionSetter<T> setter;
    private final Function<Options, T> getter;
    private final Supplier<CycleButton.Builder<T>> buttonSetup;
    private Function<Minecraft, CycleButton.TooltipSupplier<T>> tooltip = minecraft -> value -> ImmutableList.of();

    private CycleOption(String captionKey, Function<Options, T> getter, CycleOption.OptionSetter<T> setter, Supplier<CycleButton.Builder<T>> buttonSetup) {
        super(captionKey);
        this.getter = getter;
        this.setter = setter;
        this.buttonSetup = buttonSetup;
    }

    public static <T> CycleOption<T> create(
        String captionKey, List<T> values, Function<T, Component> valueStringifier, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(valueStringifier).withValues(values));
    }

    public static <T> CycleOption<T> create(
        String captionKey, Supplier<List<T>> values, Function<T, Component> valueStringifier, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(valueStringifier).withValues(values.get()));
    }

    public static <T> CycleOption<T> create(
        String captionKey,
        List<T> defaultList,
        List<T> selectedList,
        BooleanSupplier altListSelector,
        Function<T, Component> valueStringifier,
        Function<Options, T> getter,
        CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(valueStringifier).withValues(altListSelector, defaultList, selectedList));
    }

    public static <T> CycleOption<T> create(
        String captionKey, T[] values, Function<T, Component> valueStringifier, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(valueStringifier).withValues(values));
    }

    public static CycleOption<Boolean> createBinaryOption(
        String captionKey, Component defaultValue, Component selectedValue, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.booleanBuilder(defaultValue, selectedValue));
    }

    public static CycleOption<Boolean> createOnOff(String captionKey, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter) {
        return new CycleOption<>(captionKey, getter, setter, CycleButton::onOffBuilder);
    }

    public static CycleOption<Boolean> createOnOff(
        String captionKey, Component defaultValue, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter
    ) {
        return createOnOff(captionKey, getter, setter).setTooltip(minecraft -> {
            List<FormattedCharSequence> list = minecraft.font.split(defaultValue, 200);
            return bool -> list;
        });
    }

    public CycleOption<T> setTooltip(Function<Minecraft, CycleButton.TooltipSupplier<T>> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    public AbstractWidget createButton(Options options, int x, int y, int width) {
        CycleButton.TooltipSupplier<T> tooltipSupplier = this.tooltip.apply(Minecraft.getInstance());
        return this.buttonSetup
            .get()
            .withTooltip(tooltipSupplier)
            .withInitialValue(this.getter.apply(options))
            .create(x, y, width, 20, this.getCaption(), (button, value) -> {
                this.setter.accept(options, this, value);
                options.save();
            });
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface OptionSetter<T> {
        void accept(Options options, Option option, T value);
    }
}

