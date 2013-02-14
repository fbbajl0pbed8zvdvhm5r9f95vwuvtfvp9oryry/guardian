package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$StackTraceElementDeserializer extends StdScalarDeserializer<StackTraceElement> {
    public JdkDeserializers$StackTraceElementDeserializer() {
        super(StackTraceElement.class);
    }

    public StackTraceElement deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.START_OBJECT) {
            String var4 = "";
            String var5 = "";
            String var6 = "";
            int var7 = -1;

            while ((var3 = var1.nextValue()) != JsonToken.END_OBJECT) {
                String var8 = var1.getCurrentName();
                if ("className".equals(var8)) {
                    var4 = var1.getText();
                } else if ("fileName".equals(var8)) {
                    var6 = var1.getText();
                } else if ("lineNumber".equals(var8)) {
                    if (!var3.isNumeric()) {
                        throw JsonMappingException.from(var1, "Non-numeric token (" + var3 + ") for property 'lineNumber'");
                    }

                    var7 = var1.getIntValue();
                } else if ("methodName".equals(var8)) {
                    var5 = var1.getText();
                } else if (!"nativeMethod".equals(var8)) {
                    this.handleUnknownProperty(var1, var2, this._valueClass, var8);
                }
            }

            return new StackTraceElement(var4, var5, var6, var7);
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }
}

