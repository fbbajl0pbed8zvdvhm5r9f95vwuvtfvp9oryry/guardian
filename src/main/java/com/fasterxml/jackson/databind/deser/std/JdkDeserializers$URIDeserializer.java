package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$URIDeserializer extends FromStringDeserializer<URI> {
    public JdkDeserializers$URIDeserializer() {
        super(URI.class);
    }

    protected URI _deserialize(String var1, DeserializationContext var2) {
        return URI.create(var1);
    }
}

