package com.fasterxml.jackson.jaxrs.json.cfg;

import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.fasterxml.jackson.jaxrs.json.Annotations;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationIntrospector;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MapperConfigurator {
    protected ObjectMapper _mapper;
    protected ObjectMapper _defaultMapper;
    protected Annotations[] _defaultAnnotationsToUse;
    protected Class<? extends AnnotationIntrospector> _jaxbIntrospectorClass;

    public MapperConfigurator(ObjectMapper var1, Annotations[] var2) {
        this._mapper = var1;
        this._defaultAnnotationsToUse = var2;
    }

    public synchronized ObjectMapper getConfiguredMapper() {
        return this._mapper;
    }

    public synchronized ObjectMapper getDefaultMapper() {
        if (this._defaultMapper == null) {
            this._defaultMapper = new ObjectMapper();
            this._setAnnotations(this._defaultMapper, this._defaultAnnotationsToUse);
        }

        return this._defaultMapper;
    }

    public synchronized void setMapper(ObjectMapper var1) {
        this._mapper = var1;
    }

    public synchronized void setAnnotationsToUse(Annotations[] var1) {
        this._setAnnotations(this.mapper(), var1);
    }

    public synchronized void configure(DeserializationFeature var1, boolean var2) {
        this.mapper().configure(var1, var2);
    }

    public synchronized void configure(SerializationFeature var1, boolean var2) {
        this.mapper().configure(var1, var2);
    }

    public synchronized void configure(JsonParser$Feature var1, boolean var2) {
        this.mapper().configure(var1, var2);
    }

    public synchronized void configure(JsonGenerator$Feature var1, boolean var2) {
        this.mapper().configure(var1, var2);
    }

    protected ObjectMapper mapper() {
        if (this._mapper == null) {
            this._mapper = new ObjectMapper();
            this._setAnnotations(this._mapper, this._defaultAnnotationsToUse);
        }

        return this._mapper;
    }

    protected void _setAnnotations(ObjectMapper var1, Annotations[] var2) {
        AnnotationIntrospector var3;
        if (var2 != null && var2.length != 0) {
            var3 = this._resolveIntrospectors(var2);
        } else {
            var3 = AnnotationIntrospector.nopInstance();
        }

        var1.setAnnotationIntrospector(var3);
    }

    protected AnnotationIntrospector _resolveIntrospectors(Annotations[] var1) {
        ArrayList var2 = new ArrayList();

        for (Annotations var6 : var1) {
            if (var6 != null) {
                var2.add(this._resolveIntrospector(var6));
            }
        }

        int var7 = var2.size();
        if (var7 == 0) {
            return AnnotationIntrospector.nopInstance();
        }

        AnnotationIntrospector var8 = (AnnotationIntrospector)var2.get(0);
        int var9 = 1;

        for (int var10 = var2.size(); var9 < var10; var9++) {
            var8 = AnnotationIntrospector.pair(var8, (AnnotationIntrospector)var2.get(var9));
        }

        return var8;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected AnnotationIntrospector _resolveIntrospector(Annotations var1) {
        switch (var1) {
            case JACKSON:
                return new JacksonAnnotationIntrospector();
            case JAXB:
                try {
                    if (this._jaxbIntrospectorClass == null) {
                        this._jaxbIntrospectorClass = JaxbAnnotationIntrospector.class;
                    }

                    return this._jaxbIntrospectorClass.newInstance();
                } catch (Exception var3) {
                    throw new IllegalStateException("Failed to instantiate JaxbAnnotationIntrospector: " + var3.getMessage(), var3);
                }
            default:
                throw new IllegalStateException();
        }
    }
}

