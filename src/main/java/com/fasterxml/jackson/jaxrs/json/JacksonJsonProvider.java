package com.fasterxml.jackson.jaxrs.json;

import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.LRUMap;
import com.fasterxml.jackson.jaxrs.json.annotation.EndpointConfig;
import com.fasterxml.jackson.jaxrs.json.cfg.MapperConfigurator;
import com.fasterxml.jackson.jaxrs.json.util.AnnotationBundleKey;
import com.fasterxml.jackson.jaxrs.json.util.ClassKey;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import javax.ws.rs.ext.ContextResolver;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.MessageBodyWriter;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.ext.Providers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Provider
@Consumes("*/*")
@Produces("*/*")
@Environment(EnvType.CLIENT)
public class JacksonJsonProvider implements Versioned, MessageBodyReader<Object>, MessageBodyWriter<Object> {
    public static final Annotations[] BASIC_ANNOTATIONS = new Annotations[]{Annotations.JACKSON};
    public static final HashSet<ClassKey> _untouchables = new HashSet<>();
    public static final Class<?>[] _unreadableClasses = new Class[]{InputStream.class, Reader.class};
    public static final Class<?>[] _unwritableClasses = new Class[]{OutputStream.class, Writer.class, StreamingOutput.class, Response.class};
    protected final LRUMap<AnnotationBundleKey, EndpointConfig> _readers = new LRUMap<>(16, 120);
    protected final LRUMap<AnnotationBundleKey, EndpointConfig> _writers = new LRUMap<>(16, 120);
    protected final MapperConfigurator _mapperConfig;
    protected HashSet<ClassKey> _cfgCustomUntouchables;
    protected String _jsonpFunctionName;
    @Context
    protected Providers _providers;
    protected boolean _cfgCheckCanSerialize = false;
    protected boolean _cfgCheckCanDeserialize = false;

    public JacksonJsonProvider() {
        this(null, BASIC_ANNOTATIONS);
    }

    public JacksonJsonProvider(Annotations... var1) {
        this(null, var1);
    }

    public JacksonJsonProvider(ObjectMapper var1) {
        this(var1, BASIC_ANNOTATIONS);
    }

    public JacksonJsonProvider(ObjectMapper var1, Annotations[] var2) {
        this._mapperConfig = new MapperConfigurator(var1, var2);
    }

    @Override
    public Version version() {
        return ModuleVersion.instance.version();
    }

    public void checkCanDeserialize(boolean var1) {
        this._cfgCheckCanDeserialize = var1;
    }

    public void checkCanSerialize(boolean var1) {
        this._cfgCheckCanSerialize = var1;
    }

    public void setAnnotationsToUse(Annotations[] var1) {
        this._mapperConfig.setAnnotationsToUse(var1);
    }

    public void setMapper(ObjectMapper var1) {
        this._mapperConfig.setMapper(var1);
    }

    public JacksonJsonProvider configure(DeserializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, var2);
        return this;
    }

    public JacksonJsonProvider configure(SerializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, var2);
        return this;
    }

    public JacksonJsonProvider configure(JsonParser$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, var2);
        return this;
    }

    public JacksonJsonProvider configure(JsonGenerator$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, var2);
        return this;
    }

    public JacksonJsonProvider enable(DeserializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, true);
        return this;
    }

    public JacksonJsonProvider enable(SerializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, true);
        return this;
    }

    public JacksonJsonProvider enable(JsonParser$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, true);
        return this;
    }

    public JacksonJsonProvider enable(JsonGenerator$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, true);
        return this;
    }

    public JacksonJsonProvider disable(DeserializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, false);
        return this;
    }

    public JacksonJsonProvider disable(SerializationFeature var1, boolean var2) {
        this._mapperConfig.configure(var1, false);
        return this;
    }

    public JacksonJsonProvider disable(JsonParser$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, false);
        return this;
    }

    public JacksonJsonProvider disable(JsonGenerator$Feature var1, boolean var2) {
        this._mapperConfig.configure(var1, false);
        return this;
    }

    public void addUntouchable(Class<?> var1) {
        if (this._cfgCustomUntouchables == null) {
            this._cfgCustomUntouchables = new HashSet<>();
        }

        this._cfgCustomUntouchables.add(new ClassKey(var1));
    }

    public void setJSONPFunctionName(String var1) {
        this._jsonpFunctionName = var1;
    }

    @Override
    public boolean isReadable(Class<?> var1, Type var2, Annotation[] var3, MediaType var4) {
        if (!this.isJsonType(var4)) {
            return false;
        }

        if (_untouchables.contains(new ClassKey(var1))) {
            return false;
        }

        for (Class var8 : _unreadableClasses) {
            if (var8.isAssignableFrom(var1)) {
                return false;
            }
        }

        if (_containedIn(var1, this._cfgCustomUntouchables)) {
            return false;
        }

        if (this._cfgCheckCanSerialize) {
            ObjectMapper var9 = this.locateMapper(var1, var4);
            if (!var9.canDeserialize(var9.constructType(var1))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public Object readFrom(Class<Object> var1, Type var2, Annotation[] var3, MediaType var4, MultivaluedMap<String, String> var5, InputStream var6) {
        AnnotationBundleKey var7 = new AnnotationBundleKey(var3);
        EndpointConfig var8;
        synchronized (this._readers) {
            var8 = this._readers.get(var7);
        }

        if (var8 == null) {
            ObjectMapper var14 = this.locateMapper(var1, var4);
            var8 = EndpointConfig.forReading(var14, var3);
            synchronized (this._readers) {
                this._readers.put(var7.immutableKey(), var8);
            }
        }

        ObjectReader var15 = var8.getReader();
        JsonParser var16 = var15.getJsonFactory().createJsonParser(var6);
        return var15.withType(var2).readValue(var16);
    }

    @Override
    public long getSize(Object var1, Class<?> var2, Type var3, Annotation[] var4, MediaType var5) {
        return -1L;
    }

    @Override
    public boolean isWriteable(Class<?> var1, Type var2, Annotation[] var3, MediaType var4) {
        if (!this.isJsonType(var4)) {
            return false;
        }

        if (_untouchables.contains(new ClassKey(var1))) {
            return false;
        }

        for (Class var8 : _unwritableClasses) {
            if (var8.isAssignableFrom(var1)) {
                return false;
            }
        }

        return _containedIn(var1, this._cfgCustomUntouchables) ? false : !this._cfgCheckCanSerialize || this.locateMapper(var1, var4).canSerialize(var1);
    }

    @Override
    public void writeTo(Object var1, Class<?> var2, Type var3, Annotation[] var4, MediaType var5, MultivaluedMap<String, Object> var6, OutputStream var7) {
        AnnotationBundleKey var8 = new AnnotationBundleKey(var4);
        EndpointConfig var9;
        synchronized (this._writers) {
            var9 = this._writers.get(var8);
        }

        if (var9 == null) {
            ObjectMapper var17 = this.locateMapper(var2, var5);
            var9 = EndpointConfig.forWriting(var17, var4, this._jsonpFunctionName);
            synchronized (this._writers) {
                this._writers.put(var8.immutableKey(), var9);
            }
        }

        ObjectWriter var18 = var9.getWriter();
        JsonEncoding var19 = this.findEncoding(var5, var6);
        JsonGenerator var12 = var18.getJsonFactory().createJsonGenerator(var7, var19);
        if (var18.isEnabled(SerializationFeature.INDENT_OUTPUT)) {
            var12.useDefaultPrettyPrinter();
        }

        JavaType var13 = null;
        if (var3 != null && var1 != null && var3.getClass() != Class.class) {
            var13 = var18.getTypeFactory().constructType(var3);
            if (var13.getRawClass() == Object.class) {
                var13 = null;
            }
        }

        if (var13 != null) {
            var18 = var18.withType(var13);
        }

        var1 = var9.applyJSONP(var1);
        var18.writeValue(var12, var1);
    }

    protected JsonEncoding findEncoding(MediaType var1, MultivaluedMap<String, Object> var2) {
        return JsonEncoding.UTF8;
    }

    protected boolean isJsonType(MediaType var1) {
        if (var1 == null) {
            return true;
        }

        String var2 = var1.getSubtype();
        return "json".equalsIgnoreCase(var2) || var2.endsWith("+json");
    }

    public ObjectMapper locateMapper(Class<?> var1, MediaType var2) {
        ObjectMapper var3 = this._mapperConfig.getConfiguredMapper();
        if (var3 == null) {
            if (this._providers != null) {
                ContextResolver var4 = this._providers.getContextResolver(ObjectMapper.class, var2);
                if (var4 == null) {
                    var4 = this._providers.getContextResolver(ObjectMapper.class, null);
                }

                if (var4 != null) {
                    var3 = (ObjectMapper)var4.getContext(var1);
                }
            }

            if (var3 == null) {
                var3 = this._mapperConfig.getDefaultMapper();
            }
        }

        return var3;
    }

    protected static boolean _containedIn(Class<?> var0, HashSet<ClassKey> var1) {
        if (var1 != null) {
            ClassKey var2 = new ClassKey(var0);
            if (var1.contains(var2)) {
                return true;
            }

            for (Class var4 : findSuperTypes(var0, null)) {
                var2.reset(var4);
                if (var1.contains(var2)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static List<Class<?>> findSuperTypes(Class<?> var0, Class<?> var1) {
        return findSuperTypes(var0, var1, new ArrayList<>(8));
    }

    private static List<Class<?>> findSuperTypes(Class<?> var0, Class<?> var1, List<Class<?>> var2) {
        _addSuperTypes(var0, var1, var2, false);
        return var2;
    }

    private static void _addSuperTypes(Class<?> var0, Class<?> var1, Collection<Class<?>> var2, boolean var3) {
        if (var0 != var1 && var0 != null && var0 != Object.class) {
            if (var3) {
                if (var2.contains(var0)) {
                    return;
                }

                var2.add(var0);
            }

            for (Class var7 : var0.getInterfaces()) {
                _addSuperTypes(var7, var1, var2, true);
            }

            _addSuperTypes(var0.getSuperclass(), var1, var2, true);
        }
    }

    static {
        _untouchables.add(new ClassKey(InputStream.class));
        _untouchables.add(new ClassKey(Reader.class));
        _untouchables.add(new ClassKey(OutputStream.class));
        _untouchables.add(new ClassKey(Writer.class));
        _untouchables.add(new ClassKey(char[].class));
        _untouchables.add(new ClassKey(String.class));
        _untouchables.add(new ClassKey(byte[].class));
    }
}

