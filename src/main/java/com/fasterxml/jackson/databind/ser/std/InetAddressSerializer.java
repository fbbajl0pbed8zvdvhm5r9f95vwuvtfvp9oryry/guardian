package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.net.InetAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class InetAddressSerializer extends StdScalarSerializer<InetAddress> {
    public static final InetAddressSerializer instance = new InetAddressSerializer();

    public InetAddressSerializer() {
        super(InetAddress.class);
    }

    public void serialize(InetAddress var1, JsonGenerator var2, SerializerProvider var3) {
        String var4 = var1.toString().trim();
        int var5 = var4.indexOf(47);
        if (var5 >= 0) {
            if (var5 == 0) {
                var4 = var4.substring(1);
            } else {
                var4 = var4.substring(0, var5);
            }
        }

        var2.writeString(var4);
    }

    public void serializeWithType(InetAddress var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForScalar(var1, var2, InetAddress.class);
        this.serialize(var1, var2, var3);
        var4.writeTypeSuffixForScalar(var1, var2);
    }
}

