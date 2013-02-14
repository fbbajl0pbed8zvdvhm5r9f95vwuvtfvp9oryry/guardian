package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.nio.charset.Charset;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$CharsetDeserializer extends FromStringDeserializer<Charset> {
    public JdkDeserializers$CharsetDeserializer() {
        super(Charset.class);
    }

    protected Charset _deserialize(String var1, DeserializationContext var2) {
        return Charset.forName(var1);
    }
}

