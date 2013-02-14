package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BeanSerializerModifier {
    public List<BeanPropertyWriter> changeProperties(SerializationConfig var1, BeanDescription var2, List<BeanPropertyWriter> var3) {
        return var3;
    }

    public List<BeanPropertyWriter> orderProperties(SerializationConfig var1, BeanDescription var2, List<BeanPropertyWriter> var3) {
        return var3;
    }

    public BeanSerializerBuilder updateBuilder(SerializationConfig var1, BeanDescription var2, BeanSerializerBuilder var3) {
        return var3;
    }

    public JsonSerializer<?> modifySerializer(SerializationConfig var1, BeanDescription var2, JsonSerializer<?> var3) {
        return var3;
    }
}

