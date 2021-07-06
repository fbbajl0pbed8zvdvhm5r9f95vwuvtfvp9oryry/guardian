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
    private Function<Minecraft, CycleButton.TooltipSupplier<T>> tooltip = minecraft -> object -> ImmutableList.of();

    private CycleOption(String captionKey, Function<Options, T> getter, CycleOption.OptionSetter<T> setter, Supplier<CycleButton.Builder<T>> buttonSetup) {
        super(captionKey);
        this.getter = getter;
        this.setter = setter;
        this.buttonSetup = buttonSetup;
    }

    public static <T> CycleOption<T> create(
        String captionKey, List<T> values, Function<T, Component> function, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(function).withValues(values));
    }

    public static <T> CycleOption<T> create(
        String captionKey, Supplier<List<T>> supplier, Function<T, Component> function, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(function).withValues(supplier.get()));
    }

    public static <T> CycleOption<T> create(
        String captionKey,
        List<T> list,
        List<T> list2,
        BooleanSupplier booleanSupplier,
        Function<T, Component> function,
        Function<Options, T> getter,
        CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(function).withValues(booleanSupplier, list, list2));
    }

    public static <T> CycleOption<T> create(
        String captionKey, T[] objects, Function<T, Component> function, Function<Options, T> getter, CycleOption.OptionSetter<T> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.builder(function).withValues(objects));
    }

    public static CycleOption<Boolean> createBinaryOption(
        String captionKey, Component component, Component component2, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter
    ) {
        return new CycleOption<>(captionKey, getter, setter, () -> CycleButton.booleanBuilder(component, component2));
    }

    public static CycleOption<Boolean> createOnOff(String captionKey, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter) {
        return new CycleOption<>(captionKey, getter, setter, CycleButton::onOffBuilder);
    }

    public static CycleOption<Boolean> createOnOff(
        String captionKey, Component component, Function<Options, Boolean> getter, CycleOption.OptionSetter<Boolean> setter
    ) {
        return createOnOff(captionKey, getter, setter).setTooltip(minecraft -> {
            List<FormattedCharSequence> list = minecraft.font.split(component, 200);
            return boolean_ -> list;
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
            .create(x, y, width, 20, this.getCaption(), (cycleButton, object) -> {
                this.setter.accept(options, this, object);
                options.save();
            });
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface OptionSetter<T> {
        void accept(Options options, Option option, T object);
    }
}

