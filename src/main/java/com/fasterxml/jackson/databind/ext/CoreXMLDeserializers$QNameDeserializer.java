package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.FromStringDeserializer;
import javax.xml.namespace.QName;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLDeserializers$QNameDeserializer extends FromStringDeserializer<QName> {
    public CoreXMLDeserializers$QNameDeserializer() {
        super(QName.class);
    }

    protected QName _deserialize(String var1, DeserializationContext var2) {
        return QName.valueOf(var1);
    }
}

