package com.fasterxml.jackson.jaxrs.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.ext.Provider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Provider
@Consumes({"application/json", "text/json"})
@Produces({"application/json", "text/json"})
@Environment(EnvType.CLIENT)
public class JacksonJaxbJsonProvider extends JacksonJsonProvider {
    public static final Annotations[] DEFAULT_ANNOTATIONS = new Annotations[]{Annotations.JACKSON, Annotations.JAXB};

    public JacksonJaxbJsonProvider() {
        this(null, DEFAULT_ANNOTATIONS);
    }

    public JacksonJaxbJsonProvider(Annotations... var1) {
        this(null, var1);
    }

    public JacksonJaxbJsonProvider(ObjectMapper var1, Annotations[] var2) {
        super(var1, var2);
    }
}

