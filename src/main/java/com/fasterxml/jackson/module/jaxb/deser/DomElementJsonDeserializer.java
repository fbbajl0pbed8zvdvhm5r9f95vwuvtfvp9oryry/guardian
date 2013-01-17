package com.fasterxml.jackson.module.jaxb.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.util.Iterator;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

@Environment(EnvType.CLIENT)
public class DomElementJsonDeserializer extends StdDeserializer {
    private final DocumentBuilder builder;

    public DomElementJsonDeserializer() {
        super(Element.class);

        try {
            DocumentBuilderFactory var1 = DocumentBuilderFactory.newInstance();
            var1.setNamespaceAware(true);
            this.builder = var1.newDocumentBuilder();
        } catch (ParserConfigurationException var2) {
            throw new RuntimeException();
        }
    }

    public DomElementJsonDeserializer(DocumentBuilder var1) {
        super(Element.class);
        this.builder = var1;
    }

    public Element deserialize(JsonParser var1, DeserializationContext var2) {
        Document var3 = this.builder.newDocument();
        JsonNode var4 = (JsonNode)var1.readValueAsTree();
        return this.fromNode(var3, var4);
    }

    protected Element fromNode(Document var1, JsonNode var2) {
        String var3 = var2.get("namespace") != null ? var2.get("namespace").asText() : null;
        String var4 = var2.get("name") != null ? var2.get("name").asText() : null;
        if (var4 == null) {
            throw new JsonMappingException("No name for DOM element was provided in the JSON object.");
        }

        Element var5 = var1.createElementNS(var3, var4);
        JsonNode var6 = var2.get("attributes");
        if (var6 != null && var6 instanceof ArrayNode) {
            Iterator var7 = var6.elements();

            while (var7.hasNext()) {
                JsonNode var8 = (JsonNode)var7.next();
                var3 = var8.get("namespace") != null ? var8.get("namespace").asText() : null;
                var4 = var8.get("name") != null ? var8.get("name").asText() : null;
                String var9 = var8.get("$") != null ? var8.get("$").asText() : null;
                if (var4 != null) {
                    var5.setAttributeNS(var3, var4, var9);
                }
            }
        }

        JsonNode var14 = var2.get("children");
        if (var14 != null && var14 instanceof ArrayNode) {
            Iterator var15 = var14.elements();

            while (var15.hasNext()) {
                JsonNode var16 = (JsonNode)var15.next();
                var4 = var16.get("name") != null ? var16.get("name").asText() : null;
                String var10 = var16.get("$") != null ? var16.get("$").asText() : null;
                if (var10 != null) {
                    var5.appendChild(var1.createTextNode(var10));
                } else if (var4 != null) {
                    var5.appendChild(this.fromNode(var1, var16));
                }
            }
        }

        return var5;
    }
}

