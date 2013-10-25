package net.minecraft.util;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.util.Map;

class class_2150 extends TypeAdapter {
    class_2150(LowercaseEnumTypeAdapterFactory var1, Map var2) {
        this.field_9064 = var1;
        this.field_9063 = var2;
    }

    @Override
    public void write(JsonWriter var1, Object var2) {
        if (var2 == null) {
            var1.nullValue();
        } else {
            var1.value(LowercaseEnumTypeAdapterFactory.method_8338(this.field_9064, var2));
        }
    }

    @Override
    public Object read(JsonReader var1) {
        if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
        } else {
            return this.field_9063.get(var1.nextString());
        }
    }
}

