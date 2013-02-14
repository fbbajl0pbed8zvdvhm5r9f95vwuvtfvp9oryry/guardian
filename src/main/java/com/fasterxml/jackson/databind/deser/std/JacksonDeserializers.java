package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JacksonDeserializers {
    public static StdDeserializer<?>[] all() {
        return new StdDeserializer[]{new JacksonDeserializers$JavaTypeDeserializer(), new JacksonDeserializers$TokenBufferDeserializer()};
    }

    public static ValueInstantiator findValueInstantiator(DeserializationConfig var0, BeanDescription var1) {
        return var1.getBeanClass() == JsonLocation.class ? new JacksonDeserializers$JsonLocationInstantiator() : null;
    }
}

