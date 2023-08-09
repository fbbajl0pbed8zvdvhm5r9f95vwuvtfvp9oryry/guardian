package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;

public record StatePropertiesPredicate(List<PropertyMatcher> properties) {
    private static final Codec<List<PropertyMatcher>> PROPERTIES_CODEC;
    public static final Codec<StatePropertiesPredicate> CODEC;

    public StatePropertiesPredicate(List<PropertyMatcher> list) {
        this.properties = list;
    }

    public <S extends StateHolder<?, S>> boolean matches(StateDefinition<?, S> stateDefinition, S stateHolder) {
        Iterator var3 = this.properties.iterator();

        PropertyMatcher propertyMatcher;
        do {
            if (!var3.hasNext()) {
                return true;
            }

            propertyMatcher = (PropertyMatcher)var3.next();
        } while(propertyMatcher.match(stateDefinition, stateHolder));

        return false;
    }

    public boolean matches(BlockState blockState) {
        return this.matches(blockState.getBlock().getStateDefinition(), blockState);
    }

    public boolean matches(FluidState fluidState) {
        return this.matches(fluidState.getType().getStateDefinition(), fluidState);
    }

    public Optional<String> checkState(StateDefinition<?, ?> stateDefinition) {
        Iterator var2 = this.properties.iterator();

        Optional optional;
        do {
            if (!var2.hasNext()) {
                return Optional.empty();
            }

            PropertyMatcher propertyMatcher = (PropertyMatcher)var2.next();
            optional = propertyMatcher.checkState(stateDefinition);
        } while(!optional.isPresent());

        return optional;
    }

    public void checkState(StateDefinition<?, ?> stateDefinition, Consumer<String> consumer) {
        this.properties.forEach((propertyMatcher) -> {
            propertyMatcher.checkState(stateDefinition).ifPresent(consumer);
        });
    }

    public static Optional<StatePropertiesPredicate> fromJson(@Nullable JsonElement jsonElement) {
        return jsonElement != null && !jsonElement.isJsonNull() ? Optional.of((StatePropertiesPredicate)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new)) : Optional.empty();
    }

    public JsonElement serializeToJson() {
        return (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new);
    }

    public List<PropertyMatcher> properties() {
        return this.properties;
    }

    static {
        PROPERTIES_CODEC = Codec.unboundedMap(Codec.STRING, StatePropertiesPredicate.ValueMatcher.CODEC).xmap((map) -> {
            return map.entrySet().stream().map((entry) -> {
                return new PropertyMatcher((String)entry.getKey(), (ValueMatcher)entry.getValue());
            }).toList();
        }, (list) -> {
            return (Map)list.stream().collect(Collectors.toMap(PropertyMatcher::name, PropertyMatcher::valueMatcher));
        });
        CODEC = PROPERTIES_CODEC.xmap(StatePropertiesPredicate::new, StatePropertiesPredicate::properties);
    }

    private static record PropertyMatcher(String name, ValueMatcher valueMatcher) {
        PropertyMatcher(String string, ValueMatcher valueMatcher) {
            this.name = string;
            this.valueMatcher = valueMatcher;
        }

        public <S extends StateHolder<?, S>> boolean match(StateDefinition<?, S> stateDefinition, S stateHolder) {
            Property<?> property = stateDefinition.getProperty(this.name);
            return property != null && this.valueMatcher.match(stateHolder, property);
        }

        public Optional<String> checkState(StateDefinition<?, ?> stateDefinition) {
            Property<?> property = stateDefinition.getProperty(this.name);
            return property != null ? Optional.empty() : Optional.of(this.name);
        }

        public String name() {
            return this.name;
        }

        public ValueMatcher valueMatcher() {
            return this.valueMatcher;
        }
    }

    interface ValueMatcher {
        Codec<ValueMatcher> CODEC = Codec.either(StatePropertiesPredicate.ExactMatcher.CODEC, StatePropertiesPredicate.RangedMatcher.CODEC).xmap((either) -> {
            return (ValueMatcher)either.map((exactMatcher) -> {
                return exactMatcher;
            }, (rangedMatcher) -> {
                return rangedMatcher;
            });
        }, (valueMatcher) -> {
            if (valueMatcher instanceof ExactMatcher exactMatcher) {
                return Either.left(exactMatcher);
            } else if (valueMatcher instanceof RangedMatcher rangedMatcher) {
                return Either.right(rangedMatcher);
            } else {
                throw new UnsupportedOperationException();
            }
        });

        <T extends Comparable<T>> boolean match(StateHolder<?, ?> var1, Property<T> var2);
    }

    public static class Builder {
        private final ImmutableList.Builder<PropertyMatcher> matchers = ImmutableList.builder();

        private Builder() {
        }

        public static Builder properties() {
            return new Builder();
        }

        public Builder hasProperty(Property<?> property, String string) {
            this.matchers.add((Object)(new PropertyMatcher(property.getName(), new ExactMatcher(string))));
            return this;
        }

        public Builder hasProperty(Property<Integer> property, int i) {
            return this.hasProperty(property, Integer.toString(i));
        }

        public Builder hasProperty(Property<Boolean> property, boolean bl) {
            return this.hasProperty(property, Boolean.toString(bl));
        }

        public <T extends Comparable<T> & StringRepresentable> Builder hasProperty(Property<T> property, T comparable) {
            return this.hasProperty(property, ((StringRepresentable)comparable).getSerializedName());
        }

        public Optional<StatePropertiesPredicate> build() {
            ImmutableList<PropertyMatcher> immutableList = this.matchers.build();
            return immutableList.isEmpty() ? Optional.empty() : Optional.of(new StatePropertiesPredicate(immutableList));
        }
    }

    private static record RangedMatcher(Optional<String> minValue, Optional<String> maxValue) implements ValueMatcher {
        public static final Codec<RangedMatcher> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.strictOptionalField(Codec.STRING, "min").forGetter(RangedMatcher::minValue), ExtraCodecs.strictOptionalField(Codec.STRING, "max").forGetter(RangedMatcher::maxValue)).apply(instance, (BiFunction)(RangedMatcher::new));
        });

        private RangedMatcher(Optional<String> optional, Optional<String> optional2) {
            this.minValue = optional;
            this.maxValue = optional2;
        }

        public <T extends Comparable<T>> boolean match(StateHolder<?, ?> stateHolder, Property<T> property) {
            T comparable = stateHolder.getValue(property);
            Optional optional2;
            if (this.minValue.isPresent()) {
                optional2 = property.getValue((String)this.minValue.get());
                if (optional2.isEmpty() || comparable.compareTo((Comparable)optional2.get()) < 0) {
                    return false;
                }
            }

            if (this.maxValue.isPresent()) {
                optional2 = property.getValue((String)this.maxValue.get());
                if (optional2.isEmpty() || comparable.compareTo((Comparable)optional2.get()) > 0) {
                    return false;
                }
            }

            return true;
        }

        public Optional<String> minValue() {
            return this.minValue;
        }

        public Optional<String> maxValue() {
            return this.maxValue;
        }
    }

    private static record ExactMatcher(String value) implements ValueMatcher {
        public static final Codec<ExactMatcher> CODEC;

        ExactMatcher(String string) {
            this.value = string;
        }

        public <T extends Comparable<T>> boolean match(StateHolder<?, ?> stateHolder, Property<T> property) {
            T comparable = stateHolder.getValue(property);
            Optional<T> optional = property.getValue(this.value);
            return optional.isPresent() && comparable.compareTo((Comparable)optional.get()) == 0;
        }

        public String value() {
            return this.value;
        }

        static {
            CODEC = Codec.STRING.xmap(ExactMatcher::new, ExactMatcher::value);
        }
    }
}

