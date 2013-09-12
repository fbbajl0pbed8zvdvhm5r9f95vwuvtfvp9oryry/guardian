package net.minecraft.util;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.util.Map;

class LowercaseEnumTypeAdapterFactory__53989527 extends TypeAdapter {
    LowercaseEnumTypeAdapterFactory__53989527(LowercaseEnumTypeAdapterFactory var1, Map var2) {
        this.factory = var1;
        this.map = var2;
    }

    @Override
    public void write(JsonWriter var1, Object var2) {
        if (var2 == null) {
            var1.nullValue();
        } else {
            var1.value(LowercaseEnumTypeAdapterFactory.getKey(this.factory, var2));
        }
    }

    @Override
    public Object read(JsonReader var1) {
        if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
        } else {
            return this.map.get(var1.nextString());
        }
    }
}

