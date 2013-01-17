package javax.ws.rs.ext;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import javax.ws.rs.core.MediaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Providers {
    MessageBodyReader getMessageBodyReader(Class class_, Type type, Annotation[] annotations, MediaType mediaType);

    MessageBodyWriter getMessageBodyWriter(Class class_, Type type, Annotation[] annotations, MediaType mediaType);

    ExceptionMapper getExceptionMapper(Class class_);

    ContextResolver getContextResolver(Class class_, MediaType mediaType);
}

