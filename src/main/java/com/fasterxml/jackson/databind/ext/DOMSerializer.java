package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.w3c.dom.Node;
import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSSerializer;

@Environment(EnvType.CLIENT)
public class DOMSerializer extends StdSerializer<Node> {
    protected final DOMImplementationLS _domImpl;

    public DOMSerializer() {
        super(Node.class);

        DOMImplementationRegistry var1;
        try {
            var1 = DOMImplementationRegistry.newInstance();
        } catch (Exception var3) {
            throw new IllegalStateException("Could not instantiate DOMImplementationRegistry: " + var3.getMessage(), var3);
        }

        this._domImpl = (DOMImplementationLS)var1.getDOMImplementation("LS");
    }

    public void serialize(Node var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._domImpl == null) {
            throw new IllegalStateException("Could not find DOM LS");
        }

        LSSerializer var4 = this._domImpl.createLSSerializer();
        var2.writeString(var4.writeToString(var1));
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string", true);
    }
}

