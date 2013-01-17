package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.util.Provider;
import java.util.Arrays;
import java.util.Collection;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLDeserializers implements Provider {
    static final DatatypeFactory _dataTypeFactory;

    @Override
    public Collection provide() {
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

