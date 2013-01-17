package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$DateKD extends StdKeyDeserializer {
    protected StdKeyDeserializer$DateKD() {
        super(Date.class);
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        return var2.parseDate(var1);
    }
}

