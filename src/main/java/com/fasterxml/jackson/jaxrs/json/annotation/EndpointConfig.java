package com.fasterxml.jackson.jaxrs.json.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.JSONPObject;
import com.fasterxml.jackson.databind.util.JSONWrappedObject;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EndpointConfig {
    protected Class _activeView;
    protected String _rootName;
    protected DeserializationFeature[] _deserEnable;
    protected DeserializationFeature[] _deserDisable;
    protected ObjectReader _reader;
    protected JSONP$Def _jsonp;
    protected SerializationFeature[] _serEnable;
    protected SerializationFeature[] _serDisable;
    protected ObjectWriter _writer;

    protected EndpointConfig() {
    }

    public static EndpointConfig forReading(ObjectMapper var0, Annotation[] var1) {
        return new EndpointConfig().add(var1, false).initReader(var0);
    }

    public static EndpointConfig forWriting(ObjectMapper var0, Annotation[] var1, String var2) {
        EndpointConfig var3 = new EndpointConfig();
        if (var2 != null) {
            var3._jsonp = new JSONP$Def(var2);
        }

        return var3.add(var1, true).initWriter(var0);
    }

    protected EndpointConfig add(Annotation[] var1, boolean var2) {
        if (var1 != null) {
            for (Annotation var6 : var1) {
                Class var7 = var6.annotationType();
                if (var7 == JSONP.class) {
                    if (var2) {
                        this._jsonp = new JSONP$Def((JSONP)var6);
                    }
                } else if (var7 == JsonView.class) {
                    Class[] var8 = ((JsonView)var6).value();
                    this._activeView = var8.length > 0 ? var8[0] : null;
                } else if (var7 == JsonRootName.class) {
                    this._rootName = ((JsonRootName)var6).value();
                } else if (var7 == JacksonFeatures.class) {
                    JacksonFeatures var9 = (JacksonFeatures)var6;
                    if (var2) {
                        this._serEnable = (SerializationFeature[])nullIfEmpty(var9.serializationEnable());
                        this._serDisable = (SerializationFeature[])nullIfEmpty(var9.serializationDisable());
                    } else {
                        this._deserEnable = (DeserializationFeature[])nullIfEmpty(var9.deserializationEnable());
                        this._deserDisable = (DeserializationFeature[])nullIfEmpty(var9.deserializationDisable());
                    }
                } else if (var7 != JacksonAnnotationsInside.class) {
                    JacksonAnnotationsInside var10 = var7.getAnnotation(JacksonAnnotationsInside.class);
                    if (var10 != null) {
                        this.add(var7.getAnnotations(), var2);
                    }
                }
            }
        }

        return this;
    }

    protected EndpointConfig initReader(ObjectMapper var1) {
        if (this._activeView != null) {
            this._reader = var1.readerWithView(this._activeView);
        } else {
            this._reader = var1.reader();
        }

        if (this._rootName != null) {
            this._reader = this._reader.withRootName(this._rootName);
        }

        if (this._deserEnable != null) {
            this._reader = this._reader.withFeatures(this._deserEnable);
        }

        if (this._deserDisable != null) {
            this._reader = this._reader.withoutFeatures(this._deserDisable);
        }

        this._reader.getJsonFactory().disable(JsonParser$Feature.AUTO_CLOSE_SOURCE);
        return this;
    }

    protected EndpointConfig initWriter(ObjectMapper var1) {
        if (this._activeView != null) {
            this._writer = var1.writerWithView(this._activeView);
        } else {
            this._writer = var1.writer();
        }

        if (this._rootName != null) {
            this._writer = this._writer.withRootName(this._rootName);
        }

        if (this._serEnable != null) {
            this._writer = this._writer.withFeatures(this._serEnable);
        }

        if (this._serDisable != null) {
            this._writer = this._writer.withoutFeatures(this._serDisable);
        }

        this._writer.getJsonFactory().disable(JsonGenerator$Feature.AUTO_CLOSE_TARGET);
        return this;
    }

    public ObjectReader getReader() {
        if (this._reader == null) {
            throw new IllegalStateException();
        } else {
            return this._reader;
        }
    }

    public ObjectWriter getWriter() {
        if (this._writer == null) {
            throw new IllegalStateException();
        } else {
            return this._writer;
        }
    }

    public Object applyJSONP(Object var1) {
        if (this._jsonp != null) {
            if (this._jsonp.prefix != null || this._jsonp.suffix != null) {
                return new JSONWrappedObject(this._jsonp.prefix, this._jsonp.suffix, var1);
            }

            if (this._jsonp.method != null) {
                return new JSONPObject(this._jsonp.method, var1);
            }
        }

        return var1;
    }

    private static Object[] nullIfEmpty(Object[] var0) {
        return var0 != null && var0.length != 0 ? var0 : null;
    }
}

