package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractOptionSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.OptionEnum;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public final class OptionInstance<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Enum<Boolean> BOOLEAN_VALUES;
    public static final CaptionBasedToString<Boolean> BOOLEAN_TO_STRING;
    private final TooltipSupplier<T> tooltip;
    final Function<T, Component> toString;
    private final ValueSet<T> values;
    private final Codec<T> codec;
    private final T initialValue;
    private final Consumer<T> onValueUpdate;
    final Component caption;
    T value;

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl, Consumer<Boolean> consumer) {
        return createBoolean(string, noTooltip(), bl, consumer);
    }

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl) {
        return createBoolean(string, noTooltip(), bl, (boolean_) -> {
        });
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, boolean bl) {
        return createBoolean(string, tooltipSupplier, bl, (boolean_) -> {
        });
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, boolean bl, Consumer<Boolean> consumer) {
        return createBoolean(string, tooltipSupplier, BOOLEAN_TO_STRING, bl, consumer);
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, CaptionBasedToString<Boolean> captionBasedToString, boolean bl, Consumer<Boolean> consumer) {
        return new OptionInstance(string, tooltipSupplier, captionBasedToString, BOOLEAN_VALUES, bl, consumer);
    }

    public OptionInstance(String string, TooltipSupplier<T> tooltipSupplier, CaptionBasedToString<T> captionBasedToString, ValueSet<T> valueSet, T object, Consumer<T> consumer) {
        this(string, tooltipSupplier, captionBasedToString, valueSet, valueSet.codec(), object, consumer);
    }

    public OptionInstance(String string, TooltipSupplier<T> tooltipSupplier, CaptionBasedToString<T> captionBasedToString, ValueSet<T> valueSet, Codec<T> codec, T object, Consumer<T> consumer) {
        this.caption = Component.translatable(string);
        this.tooltip = tooltipSupplier;
        this.toString = (objectx) -> {
            return captionBasedToString.toString(this.caption, objectx);
        };
        this.values = valueSet;
        this.codec = codec;
        this.initialValue = object;
        this.onValueUpdate = consumer;
        this.value = this.initialValue;
    }

    public static <T> TooltipSupplier<T> noTooltip() {
        return (object) -> {
            return null;
        };
    }

    public static <T> TooltipSupplier<T> cachedConstantTooltip(Component component) {
        return (object) -> {
            return Tooltip.create(component);
        };
    }

    public static <T extends OptionEnum> CaptionBasedToString<T> forOptionEnum() {
        return (component, optionEnum) -> {
            return optionEnum.getCaption();
        };
    }

    public AbstractWidget createButton(Options options, int i, int j, int k) {
        return this.createButton(options, i, j, k, (object) -> {
        });
    }

    public AbstractWidget createButton(Options options, int i, int j, int k, Consumer<T> consumer) {
        return (AbstractWidget)this.values.createButton(this.tooltip, options, i, j, k, consumer).apply(this);
    }

    public T get() {
        return this.value;
    }

    public Codec<T> codec() {
        return this.codec;
    }

    public String toString() {
        return this.caption.getString();
    }

    public void set(T object) {
        T object2 = this.values.validateValue(object).orElseGet(() -> {
            LOGGER.error("Illegal option value " + object + " for " + this.caption);
            return this.initialValue;
        });
        if (!Minecraft.getInstance().isRunning()) {
            this.value = object2;
        } else {
            if (!Objects.equals(this.value, object2)) {
                this.value = object2;
                this.onValueUpdate.accept(this.value);
            }

        }
    }

    public ValueSet<T> values() {
        return this.values;
    }

    static {
        BOOLEAN_VALUES = new Enum(ImmutableList.of(Boolean.TRUE, Boolean.FALSE), Codec.BOOL);
        BOOLEAN_TO_STRING = (component, boolean_) -> {
            return boolean_ ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        };
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface TooltipSupplier<T> {
        @Nullable
        Tooltip apply(T var1);
    }

    @Environment(EnvType.CLIENT)
    public interface CaptionBasedToString<T> {
        Component toString(Component var1, T var2);
    }

    @Environment(EnvType.CLIENT)
    public static record Enum<T>(List<T> values, Codec<T> codec) implements CycleableValueSet<T> {
        public Enum(List<T> list, Codec<T> codec) {
            this.values = list;
            this.codec = codec;
        }

        public Optional<T> validateValue(T object) {
            return this.values.contains(object) ? Optional.of(object) : Optional.empty();
        }

        public CycleButton.ValueListSupplier<T> valueListSupplier() {
            return CycleButton.ValueListSupplier.create(this.values);
        }

        public List<T> values() {
            return this.values;
        }

        public Codec<T> codec() {
            return this.codec;
        }
    }

    @Environment(EnvType.CLIENT)
    interface ValueSet<T> {
        Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> var1, Options var2, int var3, int var4, int var5, Consumer<T> var6);

        Optional<T> validateValue(T var1);

        Codec<T> codec();
    }

    @Environment(EnvType.CLIENT)
    public static enum UnitDouble implements SliderableValueSet<Double> {
        INSTANCE;

        public Optional<Double> validateValue(Double double_) {
            return double_ >= 0.0 && double_ <= 1.0 ? Optional.of(double_) : Optional.empty();
        }

        public double toSliderValue(Double double_) {
            return double_;
        }

        public Double fromSliderValue(double d) {
            return d;
        }

        public <R> SliderableValueSet<R> xmap(final DoubleFunction<? extends R> doubleFunction, final ToDoubleFunction<? super R> toDoubleFunction) {
            return new SliderableValueSet<R>() {
                public Optional<R> validateValue(R object) {
                    Optional var10000 = UnitDouble.this.validateValue(toDoubleFunction.applyAsDouble(object));
                    DoubleFunction var10001 = doubleFunction;
                    Objects.requireNonNull(var10001);
                    return var10000.map(var10001::apply);
                }

                public double toSliderValue(R object) {
                    return UnitDouble.this.toSliderValue(toDoubleFunction.applyAsDouble(object));
                }

                public R fromSliderValue(double d) {
                    return doubleFunction.apply(UnitDouble.this.fromSliderValue(d));
                }

                public Codec<R> codec() {
                    Codec var10000 = UnitDouble.this.codec();
                    DoubleFunction var10001 = doubleFunction;
                    Objects.requireNonNull(var10001);
                    Function var1 = var10001::apply;
                    ToDoubleFunction var10002 = toDoubleFunction;
                    Objects.requireNonNull(var10002);
                    return var10000.xmap(var1, var10002::applyAsDouble);
                }
            };
        }

        public Codec<Double> codec() {
            return Codec.either(Codec.doubleRange(0.0, 1.0), Codec.BOOL).xmap((either) -> {
                return (Double)either.map((double_) -> {
                    return double_;
                }, (boolean_) -> {
                    return boolean_ ? 1.0 : 0.0;
                });
            }, Either::left);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record ClampingLazyMaxIntRange(int minInclusive, IntSupplier maxSupplier, int encodableMaxInclusive) implements IntRangeBase, SliderableOrCyclableValueSet<Integer> {
        public ClampingLazyMaxIntRange(int i, IntSupplier intSupplier, int j) {
            this.minInclusive = i;
            this.maxSupplier = intSupplier;
            this.encodableMaxInclusive = j;
        }

        public Optional<Integer> validateValue(Integer integer) {
            return Optional.of(Mth.clamp(integer, this.minInclusive(), this.maxInclusive()));
        }

        public int maxInclusive() {
            return this.maxSupplier.getAsInt();
        }

        public Codec<Integer> codec() {
            return ExtraCodecs.validate((Codec)Codec.INT, (integer) -> {
                int i = this.encodableMaxInclusive + 1;
                return integer.compareTo(this.minInclusive) >= 0 && integer.compareTo(i) <= 0 ? DataResult.success(integer) : DataResult.error(() -> {
                    return "Value " + integer + " outside of range [" + this.minInclusive + ":" + i + "]";
                }, (Object)integer);
            });
        }

        public boolean createCycleButton() {
            return true;
        }

        public CycleButton.ValueListSupplier<Integer> valueListSupplier() {
            return CycleButton.ValueListSupplier.create(IntStream.range(this.minInclusive, this.maxInclusive() + 1).boxed().toList());
        }

        public int minInclusive() {
            return this.minInclusive;
        }

        public IntSupplier maxSupplier() {
            return this.maxSupplier;
        }

        public int encodableMaxInclusive() {
            return this.encodableMaxInclusive;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record IntRange(int minInclusive, int maxInclusive) implements IntRangeBase {
        public IntRange(int i, int j) {
            this.minInclusive = i;
            this.maxInclusive = j;
        }

        public Optional<Integer> validateValue(Integer integer) {
            return integer.compareTo(this.minInclusive()) >= 0 && integer.compareTo(this.maxInclusive()) <= 0 ? Optional.of(integer) : Optional.empty();
        }

        public Codec<Integer> codec() {
            return Codec.intRange(this.minInclusive, this.maxInclusive + 1);
        }

        public int minInclusive() {
            return this.minInclusive;
        }

        public int maxInclusive() {
            return this.maxInclusive;
        }
    }

    @Environment(EnvType.CLIENT)
    interface IntRangeBase extends SliderableValueSet<Integer> {
        int minInclusive();

        int maxInclusive();

        default double toSliderValue(Integer integer) {
            return (double)Mth.map((float)integer, (float)this.minInclusive(), (float)this.maxInclusive(), 0.0F, 1.0F);
        }

        default Integer fromSliderValue(double d) {
            return Mth.floor(Mth.map(d, 0.0, 1.0, (double)this.minInclusive(), (double)this.maxInclusive()));
        }

        default <R> SliderableValueSet<R> xmap(final IntFunction<? extends R> intFunction, final ToIntFunction<? super R> toIntFunction) {
            return new SliderableValueSet<R>() {
                public Optional<R> validateValue(R object) {
                    Optional var10000 = IntRangeBase.this.validateValue(toIntFunction.applyAsInt(object));
                    IntFunction var10001 = intFunction;
                    Objects.requireNonNull(var10001);
                    return var10000.map(var10001::apply);
                }

                public double toSliderValue(R object) {
                    return IntRangeBase.this.toSliderValue(toIntFunction.applyAsInt(object));
                }

                public R fromSliderValue(double d) {
                    return intFunction.apply(IntRangeBase.this.fromSliderValue(d));
                }

                public Codec<R> codec() {
                    Codec var10000 = IntRangeBase.this.codec();
                    IntFunction var10001 = intFunction;
                    Objects.requireNonNull(var10001);
                    Function var1 = var10001::apply;
                    ToIntFunction var10002 = toIntFunction;
                    Objects.requireNonNull(var10002);
                    return var10000.xmap(var1, var10002::applyAsInt);
                }
            };
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class OptionInstanceSliderButton<N> extends AbstractOptionSliderButton {
        private final OptionInstance<N> instance;
        private final SliderableValueSet<N> values;
        private final TooltipSupplier<N> tooltipSupplier;
        private final Consumer<N> onValueChanged;

        OptionInstanceSliderButton(Options options, int i, int j, int k, int l, OptionInstance<N> optionInstance, SliderableValueSet<N> sliderableValueSet, TooltipSupplier<N> tooltipSupplier, Consumer<N> consumer) {
            super(options, i, j, k, l, sliderableValueSet.toSliderValue(optionInstance.get()));
            this.instance = optionInstance;
            this.values = sliderableValueSet;
            this.tooltipSupplier = tooltipSupplier;
            this.onValueChanged = consumer;
            this.updateMessage();
        }

        protected void updateMessage() {
            this.setMessage((Component)this.instance.toString.apply(this.instance.get()));
            this.setTooltip(this.tooltipSupplier.apply(this.values.fromSliderValue(this.value)));
        }

        protected void applyValue() {
            this.instance.set(this.values.fromSliderValue(this.value));
            this.options.save();
            this.onValueChanged.accept(this.instance.get());
        }
    }

    @Environment(EnvType.CLIENT)
    public static record LazyEnum<T>(Supplier<List<T>> values, Function<T, Optional<T>> validateValue, Codec<T> codec) implements CycleableValueSet<T> {
        public LazyEnum(Supplier<List<T>> supplier, Function<T, Optional<T>> function, Codec<T> codec) {
            this.values = supplier;
            this.validateValue = function;
            this.codec = codec;
        }

        public Optional<T> validateValue(T object) {
            return (Optional)this.validateValue.apply(object);
        }

        public CycleButton.ValueListSupplier<T> valueListSupplier() {
            return CycleButton.ValueListSupplier.create((Collection)this.values.get());
        }

        public Supplier<List<T>> values() {
            return this.values;
        }

        public Function<T, Optional<T>> validateValue() {
            return this.validateValue;
        }

        public Codec<T> codec() {
            return this.codec;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record AltEnum<T>(List<T> values, List<T> altValues, BooleanSupplier altCondition, CycleableValueSet.ValueSetter<T> valueSetter, Codec<T> codec) implements CycleableValueSet<T> {
        public AltEnum(List<T> list, List<T> list2, BooleanSupplier booleanSupplier, CycleableValueSet.ValueSetter<T> valueSetter, Codec<T> codec) {
            this.values = list;
            this.altValues = list2;
            this.altCondition = booleanSupplier;
            this.valueSetter = valueSetter;
            this.codec = codec;
        }

        public CycleButton.ValueListSupplier<T> valueListSupplier() {
            return CycleButton.ValueListSupplier.create(this.altCondition, this.values, this.altValues);
        }

        public Optional<T> validateValue(T object) {
            return (this.altCondition.getAsBoolean() ? this.altValues : this.values).contains(object) ? Optional.of(object) : Optional.empty();
        }

        public List<T> values() {
            return this.values;
        }

        public List<T> altValues() {
            return this.altValues;
        }

        public BooleanSupplier altCondition() {
            return this.altCondition;
        }

        public CycleableValueSet.ValueSetter<T> valueSetter() {
            return this.valueSetter;
        }

        public Codec<T> codec() {
            return this.codec;
        }
    }

    @Environment(EnvType.CLIENT)
    interface SliderableOrCyclableValueSet<T> extends CycleableValueSet<T>, SliderableValueSet<T> {
        boolean createCycleButton();

        default Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k, Consumer<T> consumer) {
            return this.createCycleButton() ? OptionInstance.CycleableValueSet.super.createButton(tooltipSupplier, options, i, j, k, consumer) : OptionInstance.SliderableValueSet.super.createButton(tooltipSupplier, options, i, j, k, consumer);
        }
    }

    @Environment(EnvType.CLIENT)
    interface CycleableValueSet<T> extends ValueSet<T> {
        CycleButton.ValueListSupplier<T> valueListSupplier();

        default ValueSetter<T> valueSetter() {
            return OptionInstance::set;
        }

        default Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k, Consumer<T> consumer) {
            return (optionInstance) -> {
                return CycleButton.builder(optionInstance.toString).withValues(this.valueListSupplier()).withTooltip(tooltipSupplier).withInitialValue(optionInstance.value).create(i, j, k, 20, optionInstance.caption, (cycleButton, object) -> {
                    this.valueSetter().set(optionInstance, object);
                    options.save();
                    consumer.accept(object);
                });
            };
        }

        @Environment(EnvType.CLIENT)
        public interface ValueSetter<T> {
            void set(OptionInstance<T> var1, T var2);
        }
    }

    @Environment(EnvType.CLIENT)
    interface SliderableValueSet<T> extends ValueSet<T> {
        double toSliderValue(T var1);

        T fromSliderValue(double var1);

        default Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k, Consumer<T> consumer) {
            return (optionInstance) -> {
                return new OptionInstanceSliderButton(options, i, j, k, 20, optionInstance, this, tooltipSupplier, consumer);
            };
        }
    }
}

