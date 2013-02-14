package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Node;

@Environment(EnvType.CLIENT)
public class DOMDeserializer$NodeDeserializer extends DOMDeserializer<Node> {
    public DOMDeserializer$NodeDeserializer() {
        super(Node.class);
    }

    public Node _deserialize(String var1, DeserializationContext var2) {
        return this.parse(var1);
    }
}

