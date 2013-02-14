package javax.ws.rs.ext;

import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface MessageBodyWriter<T> {
    boolean isWriteable(Class<?> class_, Type type, Annotation[] annotations, MediaType mediaType);

    long getSize(T object, Class<?> class_, Type type, Annotation[] annotations, MediaType mediaType);

    void writeTo(
        T object,
        Class<?> class_,
        Type type,
        Annotation[] annotations,
        MediaType mediaType,
        MultivaluedMap<String, Object> multivaluedMap,
        OutputStream outputStream
    );
}

