package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Document;

@Environment(EnvType.CLIENT)
public class DOMDeserializer$DocumentDeserializer extends DOMDeserializer<Document> {
    public DOMDeserializer$DocumentDeserializer() {
        super(Document.class);
    }

    public Document _deserialize(String var1, DeserializationContext var2) {
        return this.parse(var1);
    }
}

