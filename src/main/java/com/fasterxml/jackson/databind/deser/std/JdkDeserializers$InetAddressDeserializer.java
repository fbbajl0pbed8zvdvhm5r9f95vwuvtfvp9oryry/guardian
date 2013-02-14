package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.net.InetAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$InetAddressDeserializer extends FromStringDeserializer<InetAddress> {
    public JdkDeserializers$InetAddressDeserializer() {
        super(InetAddress.class);
    }

    protected InetAddress _deserialize(String var1, DeserializationContext var2) {
        return InetAddress.getByName(var1);
    }
}

