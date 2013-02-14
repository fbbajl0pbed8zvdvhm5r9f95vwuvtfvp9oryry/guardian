package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$UUIDDeserializer extends FromStringDeserializer<UUID> {
    public JdkDeserializers$UUIDDeserializer() {
        super(UUID.class);
    }

    protected UUID _deserialize(String var1, DeserializationContext var2) {
        return UUID.fromString(var1);
    }

    protected UUID _deserializeEmbedded(Object var1, DeserializationContext var2) {
        if (var1 instanceof byte[]) {
            byte[] var3 = (byte[])var1;
            if (var3.length != 16) {
                var2.mappingException("Can only construct UUIDs from 16 byte arrays; got " + var3.length + " bytes");
            }

            DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var3));
            long var5 = var4.readLong();
            long var7 = var4.readLong();
            return new UUID(var5, var7);
        } else {
            super._deserializeEmbedded(var1, var2);
            return null;
        }
    }
}

