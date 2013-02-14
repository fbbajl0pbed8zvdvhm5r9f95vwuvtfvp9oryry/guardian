package com.fasterxml.jackson.module.jaxb.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import javax.activation.DataHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DataHandlerJsonSerializer extends StdSerializer<DataHandler> {
    public DataHandlerJsonSerializer() {
        super(DataHandler.class);
    }

    public void serialize(DataHandler var1, JsonGenerator var2, SerializerProvider var3) {
        ByteArrayOutputStream var4 = new ByteArrayOutputStream();
        byte[] var5 = new byte[4096];
        InputStream var6 = var1.getInputStream();

        for (int var7 = var6.read(var5); var7 > 0; var7 = var6.read(var5)) {
            var4.write(var5, 0, var7);
        }

        var2.writeBinary(var4.toByteArray());
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        ObjectNode var4 = this.createSchemaNode("string");
        var3.put("items", var4);
        return var3;
    }
}

