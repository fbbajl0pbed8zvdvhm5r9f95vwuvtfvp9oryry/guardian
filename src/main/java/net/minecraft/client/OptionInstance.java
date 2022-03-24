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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractOptionSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.TooltipAccessor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public final class OptionInstance<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Enum<Boolean> BOOLEAN_VALUES;
    private final Function<Minecraft, TooltipSupplier<T>> tooltip;
    final Function<T, Component> toString;
    private final ValueSet<T> values;
    private final Codec<T> codec;
    private final T initialValue;
    private final Consumer<T> onValueUpdate;
    private final Component caption;
    T value;

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl, Consumer<Boolean> consumer) {
        return createBoolean(string, noTooltip(), bl, consumer);
    }

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl) {
        return createBoolean(string, noTooltip(), bl, (boolean_) -> {
        });
    }

    public static OptionInstance<Boolean> createBoolean(String string, Function<Minecraft, TooltipSupplier<Boolean>> function, boolean bl) {
        return createBoolean(string, function, bl, (boolean_) -> {
        });
    }

    public static OptionInstance<Boolean> createBoolean(String string, Function<Minecraft, TooltipSupplier<Boolean>> function, boolean bl, Consumer<Boolean> consumer) {
        return new OptionInstance(string, function, (boolean_) -> {
            return boolean_ ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        }, BOOLEAN_VALUES, bl, consumer);
    }

    public OptionInstance(String string, Function<Minecraft, TooltipSupplier<T>> function, Function<T, Component> function2, ValueSet<T> valueSet, T object, Consumer<T> consumer) {
        this(string, function, function2, valueSet, valueSet.codec(), object, consumer);
    }

    public OptionInstance(String string, Function<Minecraft, TooltipSupplier<T>> function, Function<T, Component> function2, ValueSet<T> valueSet, Codec<T> codec, T object, Consumer<T> consumer) {
        this.caption = new TranslatableComponent(string);
        this.tooltip = function;
        this.toString = function2;
        this.values = valueSet;
        this.codec = codec;
        this.initialValue = object;
        this.onValueUpdate = consumer;
        this.value = this.initialValue;
    }

    public static <T> Function<Minecraft, TooltipSupplier<T>> noTooltip() {
        return (minecraft) -> {
            return (object) -> {
                return ImmutableList.of();
            };
        };
    }

    public AbstractWidget createButton(Options options, int i, int j, int k) {
        TooltipSupplier<T> tooltipSupplier = (TooltipSupplier)this.tooltip.apply(Minecraft.getInstance());
        return (AbstractWidget)this.values.createButton(tooltipSupplier, options, i, j, k).apply(this);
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
            LOGGER.error("Illegal option value " + object + " for " + this.getCaption());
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

    protected Component getCaption() {
        return this.caption;
    }

    public static ValueSet<Integer> clampingLazyMax(final int i, final IntSupplier intSupplier) {
        return new IntRangeBase() {
            public Optional<Integer> validateValue(Integer integer) {
                return Optional.of(Mth.clamp(integer, this.minInclusive(), this.maxInclusive()));
            }

            public int minInclusive() {
                return i;
            }

            public int maxInclusive() {
                return intSupplier.getAsInt();
            }

            public Codec<Integer> codec() {
                Function<Integer, DataResult<Integer>> function = (integer) -> {
                    int j = intSupplier.getAsInt() + 1;
                    return integer.compareTo(i) >= 0 && integer.compareTo(j) <= 0 ? DataResult.success(integer) : DataResult.error("Value " + integer + " outside of range [" + i + ":" + j + "]", (Object)integer);
                };
                return Codec.INT.flatXmap(function, function);
            }
        };
    }

    static {
        BOOLEAN_VALUES = new Enum(ImmutableList.of(Boolean.TRUE, Boolean.FALSE), Codec.BOOL);
    }

    @Environment(EnvType.CLIENT)
    public static record Enum<T>(List<T> values, Codec<T> codec) implements ValueSet<T> {
        public Enum(List<T> list, Codec<T> codec) {
            this.values = list;
            this.codec = codec;
        }

        public Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k) {
            return (optionInstance) -> {
                return CycleButton.builder(optionInstance.toString).withValues((Collection)this.values).withTooltip(tooltipSupplier).withInitialValue(optionInstance.value).create(i, j, k, 20, optionInstance.getCaption(), (cycleButton, object) -> {
                    optionInstance.set(object);
                    options.save();
                });
            };
        }

        public Optional<T> validateValue(T object) {
            return this.values.contains(object) ? Optional.of(object) : Optional.empty();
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
        Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> var1, Options var2, int var3, int var4, int var5);

        Optional<T> validateValue(T var1);

        Codec<T> codec();
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface TooltipSupplier<T> extends Function<T, List<FormattedCharSequence>> {
    }

    @Environment(EnvType.CLIENT)
    public static enum UnitDouble implements SliderableValueSet<Double> {
        INSTANCE;

        public Function<OptionInstance<Double>, AbstractWidget> createButton(TooltipSupplier<Double> tooltipSupplier, Options options, int i, int j, int k) {
            return (optionInstance) -> {
                return new OptionInstanceSliderButton(options, i, j, k, 20, optionInstance, this, tooltipSupplier);
            };
        }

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
                public Function<OptionInstance<R>, AbstractWidget> createButton(TooltipSupplier<R> tooltipSupplier, Options options, int i, int j, int k) {
                    return (optionInstance) -> {
                        return new OptionInstanceSliderButton(options, i, j, k, 20, optionInstance, this, tooltipSupplier);
                    };
                }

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

        default Function<OptionInstance<Integer>, AbstractWidget> createButton(TooltipSupplier<Integer> tooltipSupplier, Options options, int i, int j, int k) {
            return (optionInstance) -> {
                return new OptionInstanceSliderButton(options, i, j, k, 20, optionInstance, this, tooltipSupplier);
            };
        }

        default double toSliderValue(Integer integer) {
            return (double)Mth.map((float)integer, (float)this.minInclusive(), (float)this.maxInclusive(), 0.0F, 1.0F);
        }

        default Integer fromSliderValue(double d) {
            return Mth.floor(Mth.map(d, 0.0, 1.0, (double)this.minInclusive(), (double)this.maxInclusive()));
        }

        default <R> SliderableValueSet<R> xmap(final IntFunction<? extends R> intFunction, final ToIntFunction<? super R> toIntFunction) {
            return new SliderableValueSet<R>() {
                public Function<OptionInstance<R>, AbstractWidget> createButton(TooltipSupplier<R> tooltipSupplier, Options options, int i, int j, int k) {
                    return (optionInstance) -> {
                        return new OptionInstanceSliderButton(options, i, j, k, 20, optionInstance, this, tooltipSupplier);
                    };
                }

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
    private static final class OptionInstanceSliderButton<N> extends AbstractOptionSliderButton implements TooltipAccessor {
        private final OptionInstance<N> instance;
        private final SliderableValueSet<N> values;
        private final TooltipSupplier<N> tooltip;

        OptionInstanceSliderButton(Options options, int i, int j, int k, int l, OptionInstance<N> optionInstance, SliderableValueSet<N> sliderableValueSet, TooltipSupplier<N> tooltipSupplier) {
            super(options, i, j, k, l, sliderableValueSet.toSliderValue(optionInstance.get()));
            this.instance = optionInstance;
            this.values = sliderableValueSet;
            this.tooltip = tooltipSupplier;
            this.updateMessage();
        }

        protected void updateMessage() {
            this.setMessage((Component)this.instance.toString.apply(this.instance.get()));
        }

        protected void applyValue() {
            this.instance.set(this.values.fromSliderValue(this.value));
            this.options.save();
        }

        public List<FormattedCharSequence> getTooltip() {
            return (List)this.tooltip.apply(this.values.fromSliderValue(this.value));
        }
    }

    @Environment(EnvType.CLIENT)
    public static record LazyEnum<T>(Supplier<List<T>> values, Function<T, Optional<T>> validateValue, Codec<T> codec) implements ValueSet<T> {
        public LazyEnum(Supplier<List<T>> supplier, Function<T, Optional<T>> function, Codec<T> codec) {
            this.values = supplier;
            this.validateValue = function;
            this.codec = codec;
        }

        public Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k) {
            return (optionInstance) -> {
                return CycleButton.builder(optionInstance.toString).withValues((Collection)this.values.get()).withTooltip(tooltipSupplier).withInitialValue(optionInstance.value).create(i, j, k, 20, optionInstance.getCaption(), (cycleButton, object) -> {
                    optionInstance.set(object);
                    options.save();
                });
            };
        }

        public Optional<T> validateValue(T object) {
            return (Optional)this.validateValue.apply(object);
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
    public static record AltEnum<T>(List<T> values, List<T> altValues, BooleanSupplier altCondition, AltSetter<T> altSetter, Codec<T> codec) implements ValueSet<T> {
        public AltEnum(List<T> list, List<T> list2, BooleanSupplier booleanSupplier, AltSetter<T> altSetter, Codec<T> codec) {
            this.values = list;
            this.altValues = list2;
            this.altCondition = booleanSupplier;
            this.altSetter = altSetter;
            this.codec = codec;
        }

        public Function<OptionInstance<T>, AbstractWidget> createButton(TooltipSupplier<T> tooltipSupplier, Options options, int i, int j, int k) {
            return (optionInstance) -> {
                return CycleButton.builder(optionInstance.toString).withValues(this.altCondition, this.values, this.altValues).withTooltip(tooltipSupplier).withInitialValue(optionInstance.value).create(i, j, k, 20, optionInstance.getCaption(), (cycleButton, object) -> {
                    this.altSetter.set(optionInstance, object);
                    options.save();
                });
            };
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

        public AltSetter<T> altSetter() {
            return this.altSetter;
        }

        public Codec<T> codec() {
            return this.codec;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface AltSetter<T> {
        void set(OptionInstance<T> var1, T var2);
    }

    @Environment(EnvType.CLIENT)
    interface SliderableValueSet<T> extends ValueSet<T> {
        double toSliderValue(T var1);

        T fromSliderValue(double var1);
    }
}

