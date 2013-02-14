package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$URLDeserializer extends FromStringDeserializer<URL> {
    public JdkDeserializers$URLDeserializer() {
        super(URL.class);
    }

    protected URL _deserialize(String var1, DeserializationContext var2) {
        return new URL(var1);
    }
}

