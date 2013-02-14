package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$PatternDeserializer extends FromStringDeserializer<Pattern> {
    public JdkDeserializers$PatternDeserializer() {
        super(Pattern.class);
    }

    protected Pattern _deserialize(String var1, DeserializationContext var2) {
        return Pattern.compile(var1);
    }
}

