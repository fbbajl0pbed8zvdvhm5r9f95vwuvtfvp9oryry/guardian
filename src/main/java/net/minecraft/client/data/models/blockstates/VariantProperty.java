package net.minecraft.client.data.models.blockstates;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VariantProperty<T> {
    final String key;
    final Function<T, JsonElement> serializer;

    public VariantProperty(String string, Function<T, JsonElement> function) {
        this.key = string;
        this.serializer = function;
    }

    public VariantProperty<T>.Value withValue(T object) {
        return new VariantProperty.Value(object);
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public class Value {
        private final T value;

        public Value(final T object) {
            this.value = object;
        }

        public VariantProperty<T> getKey() {
            return VariantProperty.this;
        }

        public void addToVariant(JsonObject jsonObject) {
            jsonObject.add(VariantProperty.this.key, VariantProperty.this.serializer.apply(this.value));
        }

        @Override
        public String toString() {
            return VariantProperty.this.key + "=" + this.value;
        }
    }
}

