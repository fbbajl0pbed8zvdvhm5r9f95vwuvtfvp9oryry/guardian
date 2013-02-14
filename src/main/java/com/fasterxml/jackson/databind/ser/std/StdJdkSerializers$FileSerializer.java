package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.File;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class StdJdkSerializers$FileSerializer extends StdScalarSerializer<File> {
    public StdJdkSerializers$FileSerializer() {
        super(File.class);
    }

    public void serialize(File var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeString(var1.getAbsolutePath());
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string", true);
    }
}

