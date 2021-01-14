package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;

public class StatePropertiesPredicate {
    public static final StatePropertiesPredicate ANY = new StatePropertiesPredicate(ImmutableList.of());
    private final List<StatePropertiesPredicate.PropertyMatcher> properties;

    private static StatePropertiesPredicate.PropertyMatcher fromJson(String name, JsonElement element) {
        if (element.isJsonPrimitive()) {
            String string = element.getAsString();
            return new StatePropertiesPredicate.ExactPropertyMatcher(name, string);
        } else {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "value");
            String string2 = jsonObject.has("min") ? getStringOrNull(jsonObject.get("min")) : null;
            String string3 = jsonObject.has("max") ? getStringOrNull(jsonObject.get("max")) : null;
            return string2 != null && string2.equals(string3)
                ? new StatePropertiesPredicate.ExactPropertyMatcher(name, string2)
                : new StatePropertiesPredicate.RangedPropertyMatcher(name, string2, string3);
        }
    }

    @Nullable
    private static String getStringOrNull(JsonElement element) {
        return element.isJsonNull() ? null : element.getAsString();
    }

    private StatePropertiesPredicate(List<StatePropertiesPredicate.PropertyMatcher> list) {
        this.properties = ImmutableList.copyOf(list);
    }

    public <S extends StateHolder<?, S>> boolean matches(StateDefinition<?, S> properties, S targetProperty) {
        for (StatePropertiesPredicate.PropertyMatcher propertyMatcher : this.properties) {
            if (!propertyMatcher.match(properties, targetProperty)) {
                return false;
            }
        }

        return true;
    }

    public boolean matches(BlockState state) {
        return this.matches(state.getBlock().getStateDefinition(), state);
    }

    public boolean matches(FluidState state) {
        return this.matches(state.getType().getStateDefinition(), state);
    }

    public void checkState(StateDefinition<?, ?> properties, Consumer<String> stringConsumer) {
        this.properties.forEach(propertyMatcher -> propertyMatcher.checkState(properties, stringConsumer));
    }

    public static StatePropertiesPredicate fromJson(@Nullable JsonElement element) {
        if (element != null && !element.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "properties");
            List<StatePropertiesPredicate.PropertyMatcher> list = Lists.newArrayList();

            for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                list.add(fromJson(entry.getKey(), entry.getValue()));
            }

            return new StatePropertiesPredicate(list);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (!this.properties.isEmpty()) {
            this.properties.forEach(propertyMatcher -> jsonObject.add(propertyMatcher.getName(), propertyMatcher.toJson()));
        }

        return jsonObject;
    }

    public static class Builder {
        private final List<StatePropertiesPredicate.PropertyMatcher> matchers = Lists.newArrayList();

        private Builder() {
        }

        public static StatePropertiesPredicate.Builder properties() {
            return new StatePropertiesPredicate.Builder();
        }

        public StatePropertiesPredicate.Builder hasProperty(Property<?> property, String value) {
            this.matchers.add(new StatePropertiesPredicate.ExactPropertyMatcher(property.getName(), value));
            return this;
        }

        public StatePropertiesPredicate.Builder hasProperty(Property<Integer> intProp, int value) {
            return this.hasProperty(intProp, Integer.toString(value));
        }

        public StatePropertiesPredicate.Builder hasProperty(Property<Boolean> boolProp, boolean value) {
            return this.hasProperty(boolProp, Boolean.toString(value));
        }

        public <T extends Comparable<T> & StringRepresentable> StatePropertiesPredicate.Builder hasProperty(Property<T> prop, T value) {
            return this.hasProperty(prop, value.getSerializedName());
        }

        public StatePropertiesPredicate build() {
            return new StatePropertiesPredicate(this.matchers);
        }
    }

    static class ExactPropertyMatcher extends StatePropertiesPredicate.PropertyMatcher {
        private final String value;

        public ExactPropertyMatcher(String string, String string2) {
            super(string);
            this.value = string2;
        }

        @Override
        protected <T extends Comparable<T>> boolean match(StateHolder<?, ?> properties, Property<T> propertyTarget) {
            T comparable = properties.getValue(propertyTarget);
            Optional<T> optional = propertyTarget.getValue(this.value);
            return optional.isPresent() && comparable.compareTo(optional.get()) == 0;
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
    }

    abstract static class PropertyMatcher {
        private final String name;

        public PropertyMatcher(String string) {
            this.name = string;
        }

        public <S extends StateHolder<?, S>> boolean match(StateDefinition<?, S> properties, S propertyToMatch) {
            Property<?> property = properties.getProperty(this.name);
            return property == null ? false : this.match(propertyToMatch, property);
        }

        protected abstract <T extends Comparable<T>> boolean match(StateHolder<?, ?> properties, Property<T> propertyTarget);

        public abstract JsonElement toJson();

        public String getName() {
            return this.name;
        }

        public void checkState(StateDefinition<?, ?> properties, Consumer<String> propertyConsumer) {
            Property<?> property = properties.getProperty(this.name);
            if (property == null) {
                propertyConsumer.accept(this.name);
            }
        }
    }

    static class RangedPropertyMatcher extends StatePropertiesPredicate.PropertyMatcher {
        @Nullable
        private final String minValue;
        @Nullable
        private final String maxValue;

        public RangedPropertyMatcher(String string, @Nullable String string2, @Nullable String string3) {
            super(string);
            this.minValue = string2;
            this.maxValue = string3;
        }

        @Override
        protected <T extends Comparable<T>> boolean match(StateHolder<?, ?> properties, Property<T> propertyTarget) {
            T comparable = properties.getValue(propertyTarget);
            if (this.minValue != null) {
                Optional<T> optional = propertyTarget.getValue(this.minValue);
                if (!optional.isPresent() || comparable.compareTo(optional.get()) < 0) {
                    return false;
                }
            }

            if (this.maxValue != null) {
                Optional<T> optional2 = propertyTarget.getValue(this.maxValue);
                if (!optional2.isPresent() || comparable.compareTo(optional2.get()) > 0) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.minValue != null) {
                jsonObject.addProperty("min", this.minValue);
            }

            if (this.maxValue != null) {
                jsonObject.addProperty("max", this.maxValue);
            }

            return jsonObject;
        }
    }
}

