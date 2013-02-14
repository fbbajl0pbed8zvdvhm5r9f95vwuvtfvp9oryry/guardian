package com.fasterxml.jackson.module.jaxb.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@Environment(EnvType.CLIENT)
public class DomElementJsonSerializer extends StdSerializer<Element> {
    public DomElementJsonSerializer() {
        super(Element.class);
    }

    public void serialize(Element var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartObject();
        var2.writeStringField("name", var1.getTagName());
        if (var1.getNamespaceURI() != null) {
            var2.writeStringField("namespace", var1.getNamespaceURI());
        }

        NamedNodeMap var4 = var1.getAttributes();
        if (var4 != null && var4.getLength() > 0) {
            var2.writeArrayFieldStart("attributes");

            for (int var5 = 0; var5 < var4.getLength(); var5++) {
                Attr var6 = (Attr)var4.item(var5);
                var2.writeStartObject();
                var2.writeStringField("$", var6.getValue());
                var2.writeStringField("name", var6.getName());
                String var7 = var6.getNamespaceURI();
                if (var7 != null) {
                    var2.writeStringField("namespace", var7);
                }

                var2.writeEndObject();
            }

            var2.writeEndArray();
        }

        NodeList var8 = var1.getChildNodes();
        if (var8 != null && var8.getLength() > 0) {
            var2.writeArrayFieldStart("children");

            for (int var9 = 0; var9 < var8.getLength(); var9++) {
                Node var10 = var8.item(var9);
                switch (var10.getNodeType()) {
                    case 1:
                        this.serialize((Element)var10, var2, var3);
                    case 2:
                    default:
                        break;
                    case 3:
                    case 4:
                        var2.writeStartObject();
                        var2.writeStringField("$", var10.getNodeValue());
                        var2.writeEndObject();
                }
            }

            var2.writeEndArray();
        }

        var2.writeEndObject();
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("object", true);
        var3.put("name", this.createSchemaNode("string"));
        var3.put("namespace", this.createSchemaNode("string", true));
        var3.put("attributes", this.createSchemaNode("array", true));
        var3.put("children", this.createSchemaNode("array", true));
        return var3;
    }
}

