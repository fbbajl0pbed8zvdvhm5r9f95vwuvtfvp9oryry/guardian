package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.util.Provider;
import java.util.Arrays;
import java.util.Collection;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLDeserializers implements Provider<StdDeserializer<?>> {
    static final DatatypeFactory _dataTypeFactory;

    @Override
    public Collection<StdDeserializer<?>> provide() {
        return Arrays.asList(
            new CoreXMLDeserializers$DurationDeserializer(),
            new CoreXMLDeserializers$GregorianCalendarDeserializer(),
            new CoreXMLDeserializers$QNameDeserializer()
        );
    }

    static {
        try {
            _dataTypeFactory = DatatypeFactory.newInstance();
        } catch (DatatypeConfigurationException var1) {
            throw new RuntimeException(var1);
        }
    }
}

