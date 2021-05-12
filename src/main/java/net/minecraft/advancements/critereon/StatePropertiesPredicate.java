package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    private final List<PropertyMatcher> properties;

    private static PropertyMatcher fromJson(String string, JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            String string2 = jsonElement.getAsString();
            return new ExactPropertyMatcher(string, string2);
        } else {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "value");
            String string3 = jsonObject.has("min") ? getStringOrNull(jsonObject.get("min")) : null;
            String string4 = jsonObject.has("max") ? getStringOrNull(jsonObject.get("max")) : null;
            return (PropertyMatcher)(string3 != null && string3.equals(string4) ? new ExactPropertyMatcher(string, string3) : new RangedPropertyMatcher(string, string3, string4));
        }
    }

    @Nullable
    private static String getStringOrNull(JsonElement jsonElement) {
        return jsonElement.isJsonNull() ? null : jsonElement.getAsString();
    }

    StatePropertiesPredicate(List<PropertyMatcher> list) {
        this.properties = ImmutableList.copyOf((Collection)list);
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

    public void checkState(StateDefinition<?, ?> stateDefinition, Consumer<String> consumer) {
        this.properties.forEach((propertyMatcher) -> {
            propertyMatcher.checkState(stateDefinition, consumer);
        });
    }

    public static StatePropertiesPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "properties");
            List<PropertyMatcher> list = Lists.newArrayList();
            Iterator var3 = jsonObject.entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<String, JsonElement> entry = (Map.Entry)var3.next();
                list.add(fromJson((String)entry.getKey(), (JsonElement)entry.getValue()));
            }

            return new StatePropertiesPredicate(list);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            if (!this.properties.isEmpty()) {
                this.properties.forEach((propertyMatcher) -> {
                    jsonObject.add(propertyMatcher.getName(), propertyMatcher.toJson());
                });
            }

            return jsonObject;
        }
    }

    static class ExactPropertyMatcher extends PropertyMatcher {
        private final String value;

        public ExactPropertyMatcher(String string, String string2) {
            super(string);
            this.value = string2;
        }

        protected <T extends Comparable<T>> boolean match(StateHolder<?, ?> stateHolder, Property<T> property) {
            T comparable = stateHolder.getValue(property);
            Optional<T> optional = property.getValue(this.value);
            return optional.isPresent() && comparable.compareTo((Comparable)optional.get()) == 0;
        }

        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
    }

    static class RangedPropertyMatcher extends PropertyMatcher {
        @Nullable
        private final String minValue;
        @Nullable
        private final String maxValue;

        public RangedPropertyMatcher(String string, @Nullable String string2, @Nullable String string3) {
            super(string);
            this.minValue = string2;
            this.maxValue = string3;
        }

        protected <T extends Comparable<T>> boolean match(StateHolder<?, ?> stateHolder, Property<T> property) {
            T comparable = stateHolder.getValue(property);
            Optional optional2;
            if (this.minValue != null) {
                optional2 = property.getValue(this.minValue);
                if (!optional2.isPresent() || comparable.compareTo((Comparable)optional2.get()) < 0) {
                    return false;
                }
            }

            if (this.maxValue != null) {
                optional2 = property.getValue(this.maxValue);
                if (!optional2.isPresent() || comparable.compareTo((Comparable)optional2.get()) > 0) {
                    return false;
                }
            }

            return true;
        }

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

    private abstract static class PropertyMatcher {
        private final String name;

        public PropertyMatcher(String string) {
            this.name = string;
        }

        public <S extends StateHolder<?, S>> boolean match(StateDefinition<?, S> stateDefinition, S stateHolder) {
            Property<?> property = stateDefinition.getProperty(this.name);
            return property == null ? false : this.match(stateHolder, property);
        }

        protected abstract <T extends Comparable<T>> boolean match(StateHolder<?, ?> var1, Property<T> var2);

        public abstract JsonElement toJson();

        public String getName() {
            return this.name;
        }

        public void checkState(StateDefinition<?, ?> stateDefinition, Consumer<String> consumer) {
            Property<?> property = stateDefinition.getProperty(this.name);
            if (property == null) {
                consumer.accept(this.name);
            }

        }
    }

    public static class Builder {
        private final List<PropertyMatcher> matchers = Lists.newArrayList();

        private Builder() {
        }

        public static Builder properties() {
            return new Builder();
        }

        public Builder hasProperty(Property<?> property, String string) {
            this.matchers.add(new ExactPropertyMatcher(property.getName(), string));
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

        public StatePropertiesPredicate build() {
            return new StatePropertiesPredicate(this.matchers);
        }
    }
}

