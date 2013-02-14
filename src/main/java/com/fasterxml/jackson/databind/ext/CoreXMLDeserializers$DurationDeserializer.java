package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.FromStringDeserializer;
import javax.xml.datatype.Duration;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLDeserializers$DurationDeserializer extends FromStringDeserializer<Duration> {
    public CoreXMLDeserializers$DurationDeserializer() {
        super(Duration.class);
    }

    protected Duration _deserialize(String var1, DeserializationContext var2) {
        return CoreXMLDeserializers._dataTypeFactory.newDuration(var1);
    }
}

