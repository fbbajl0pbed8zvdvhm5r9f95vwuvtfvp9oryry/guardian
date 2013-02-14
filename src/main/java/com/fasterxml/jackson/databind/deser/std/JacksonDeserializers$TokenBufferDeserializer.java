package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class JacksonDeserializers$TokenBufferDeserializer extends StdScalarDeserializer<TokenBuffer> {
    public JacksonDeserializers$TokenBufferDeserializer() {
        super(TokenBuffer.class);
    }

    public TokenBuffer deserialize(JsonParser var1, DeserializationContext var2) {
        TokenBuffer var3 = new TokenBuffer(var1.getCodec());
        var3.copyCurrentStructure(var1);
        return var3;
    }
}

