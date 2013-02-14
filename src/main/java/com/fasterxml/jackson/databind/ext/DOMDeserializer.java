package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.FromStringDeserializer;
import java.io.StringReader;
import javax.xml.parsers.DocumentBuilderFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

@Environment(EnvType.CLIENT)
public abstract class DOMDeserializer<T> extends FromStringDeserializer<T> {
    static final DocumentBuilderFactory _parserFactory = DocumentBuilderFactory.newInstance();

    protected DOMDeserializer(Class<T> var1) {
        super(var1);
    }

    @Override
    public abstract T _deserialize(String string, DeserializationContext deserializationContext);

    protected final Document parse(String var1) {
        try {
            return _parserFactory.newDocumentBuilder().parse(new InputSource(new StringReader(var1)));
        } catch (Exception var3) {
            throw new IllegalArgumentException("Failed to parse JSON String as XML: " + var3.getMessage(), var3);
        }
    }

    static {
        _parserFactory.setNamespaceAware(true);
    }
}

