package com.fasterxml.jackson.jaxrs.json;

import com.fasterxml.jackson.databind.JsonMappingException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response$Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Provider
@Environment(EnvType.CLIENT)
public class JsonMappingExceptionMapper implements ExceptionMapper<JsonMappingException> {
    public Response toResponse(JsonMappingException var1) {
        return Response.status(Response$Status.BAD_REQUEST).entity(var1.getMessage()).type("text/plain").build();
    }
}

