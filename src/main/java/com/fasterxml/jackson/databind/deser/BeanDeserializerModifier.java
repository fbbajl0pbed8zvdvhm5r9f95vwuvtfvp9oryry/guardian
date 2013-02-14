package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BeanDeserializerModifier {
    public List<BeanPropertyDefinition> updateProperties(DeserializationConfig var1, BeanDescription var2, List<BeanPropertyDefinition> var3) {
        return var3;
    }

    public BeanDeserializerBuilder updateBuilder(DeserializationConfig var1, BeanDescription var2, BeanDeserializerBuilder var3) {
        return var3;
    }

    public JsonDeserializer<?> modifyDeserializer(DeserializationConfig var1, BeanDescription var2, JsonDeserializer<?> var3) {
        return var3;
    }
}

