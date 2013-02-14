package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TimeZoneSerializer extends StdScalarSerializer<TimeZone> {
    public static final TimeZoneSerializer instance = new TimeZoneSerializer();

    public TimeZoneSerializer() {
        super(TimeZone.class);
    }

    public void serialize(TimeZone var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeString(var1.getID());
    }

    public void serializeWithType(TimeZone var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForScalar(var1, var2, TimeZone.class);
        this.serialize(var1, var2, var3);
        var4.writeTypeSuffixForScalar(var1, var2);
    }
}

