package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.impl.BeanPropertyMap;
import com.fasterxml.jackson.databind.deser.impl.ExternalTypeHandler;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.deser.impl.PropertyBasedCreator;
import com.fasterxml.jackson.databind.deser.impl.PropertyValueBuffer;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.util.NameTransformer;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.util.HashSet;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BuilderBasedDeserializer extends BeanDeserializerBase {
    protected final AnnotatedMethod _buildMethod;

    public BuilderBasedDeserializer(
        BeanDeserializerBuilder var1,
        BeanDescription var2,
        BeanPropertyMap var3,
        Map<String, SettableBeanProperty> var4,
        HashSet<String> var5,
        boolean var6,
        boolean var7
    ) {
        super(var1, var2, var3, var4, var5, var6, var7);
        this._buildMethod = var1.getBuildMethod();
        if (this._objectIdReader != null) {
            throw new IllegalArgumentException("Can not use Object Id with Builder-based deserialization (type " + var2.getType() + ")");
        }
    }

    protected BuilderBasedDeserializer(BuilderBasedDeserializer var1) {
        this(var1, var1._ignoreAllUnknown);
    }

    protected BuilderBasedDeserializer(BuilderBasedDeserializer var1, boolean var2) {
        super(var1, var2);
        this._buildMethod = var1._buildMethod;
    }

    protected BuilderBasedDeserializer(BuilderBasedDeserializer var1, NameTransformer var2) {
        super(var1, var2);
        this._buildMethod = var1._buildMethod;
    }

    public BuilderBasedDeserializer(BuilderBasedDeserializer var1, ObjectIdReader var2) {
        super(var1, var2);
        this._buildMethod = var1._buildMethod;
    }

    public BuilderBasedDeserializer(BuilderBasedDeserializer var1, HashSet<String> var2) {
        super(var1, var2);
        this._buildMethod = var1._buildMethod;
    }

    @Override
    public JsonDeserializer<Object> unwrappingDeserializer(NameTransformer var1) {
        return new BuilderBasedDeserializer(this, var1);
    }

    public BuilderBasedDeserializer withObjectIdReader(ObjectIdReader var1) {
        return new BuilderBasedDeserializer(this, var1);
    }

    public BuilderBasedDeserializer withIgnorableProperties(HashSet<String> var1) {
        return new BuilderBasedDeserializer(this, var1);
    }

    protected final Object finishBuild(DeserializationContext var1, Object var2) {
        try {
            return this._buildMethod.getMember().invoke(var2);
        } catch (Exception var4) {
            this.wrapInstantiationProblem(var4, var1);
            return null;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public final Object deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.START_OBJECT) {
            var3 = var1.nextToken();
            if (this._vanillaProcessing) {
                return this.finishBuild(var2, this.vanillaDeserialize(var1, var2, var3));
            }

            Object var4 = this.deserializeFromObject(var1, var2);
            return this.finishBuild(var2, var4);
        } else {
            switch (var3) {
                case VALUE_STRING:
                    return this.finishBuild(var2, this.deserializeFromString(var1, var2));
                case VALUE_NUMBER_INT:
                    return this.finishBuild(var2, this.deserializeFromNumber(var1, var2));
                case VALUE_NUMBER_FLOAT:
                    return this.finishBuild(var2, this.deserializeFromDouble(var1, var2));
                case VALUE_EMBEDDED_OBJECT:
                    return var1.getEmbeddedObject();
                case VALUE_TRUE:
                case VALUE_FALSE:
                    return this.finishBuild(var2, this.deserializeFromBoolean(var1, var2));
                case START_ARRAY:
                    return this.finishBuild(var2, this.deserializeFromArray(var1, var2));
                case FIELD_NAME:
                case END_OBJECT:
                    return this.finishBuild(var2, this.deserializeFromObject(var1, var2));
                default:
                    throw var2.mappingException(this.getBeanClass());
            }
        }
    }

    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2, Object var3) {
        return this.finishBuild(var2, this._deserialize(var1, var2, var3));
    }

    protected final Object _deserialize(JsonParser var1, DeserializationContext var2, Object var3) {
        if (this._injectables != null) {
            this.injectValues(var2, var3);
        }

        if (this._unwrappedPropertyHandler != null) {
            return this.deserializeWithUnwrapped(var1, var2, var3);
        }

        if (this._externalTypeIdHandler != null) {
            return this.deserializeWithExternalTypeId(var1, var2, var3);
        }

        if (this._needViewProcesing) {
            Class var4 = var2.getActiveView();
            if (var4 != null) {
                return this.deserializeWithView(var1, var2, var3, var4);
            }
        }

        JsonToken var9 = var1.getCurrentToken();
        if (var9 == JsonToken.START_OBJECT) {
            var9 = var1.nextToken();
        }

        for (; var9 == JsonToken.FIELD_NAME; var9 = var1.nextToken()) {
            String var5 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var6 = this._beanProperties.find(var5);
            if (var6 != null) {
                try {
                    var3 = var6.deserializeSetAndReturn(var1, var2, var3);
                } catch (Exception var8) {
                    this.wrapAndThrow(var8, var3, var5, var2);
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var5)) {
                var1.skipChildren();
            } else if (this._anySetter != null) {
                this._anySetter.deserializeAndSet(var1, var2, var3, var5);
            } else {
                this.handleUnknownProperty(var1, var2, var3, var5);
            }
        }

        return var3;
    }

    private final Object vanillaDeserialize(JsonParser var1, DeserializationContext var2, JsonToken var3) {
        Object var4 = this._valueInstantiator.createUsingDefault(var2);

        while (var1.getCurrentToken() != JsonToken.END_OBJECT) {
            String var5 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var6 = this._beanProperties.find(var5);
            if (var6 != null) {
                try {
                    var4 = var6.deserializeSetAndReturn(var1, var2, var4);
                } catch (Exception var8) {
                    this.wrapAndThrow(var8, var4, var5, var2);
                }
            } else {
                this._vanillaDeserializeHandleUnknown(var1, var2, var4, var5);
            }

            var1.nextToken();
        }

        return var4;
    }

    private final void _vanillaDeserializeHandleUnknown(JsonParser var1, DeserializationContext var2, Object var3, String var4) {
        if (this._ignorableProps != null && this._ignorableProps.contains(var4)) {
            var1.skipChildren();
        } else if (this._anySetter != null) {
            try {
                this._anySetter.deserializeAndSet(var1, var2, var3, var4);
            } catch (Exception var6) {
                this.wrapAndThrow(var6, var3, var4, var2);
            }
        } else {
            this.handleUnknownProperty(var1, var2, var3, var4);
        }
    }

    public Object deserializeFromObject(JsonParser var1, DeserializationContext var2) {
        if (this._nonStandardCreation) {
            if (this._unwrappedPropertyHandler != null) {
                return this.deserializeWithUnwrapped(var1, var2);
            } else {
                return this._externalTypeIdHandler != null
                    ? this.deserializeWithExternalTypeId(var1, var2)
                    : this.deserializeFromObjectUsingNonDefault(var1, var2);
            }
        } else {
            Object var3 = this._valueInstantiator.createUsingDefault(var2);
            if (this._injectables != null) {
                this.injectValues(var2, var3);
            }

            if (this._needViewProcesing) {
                Class var4 = var2.getActiveView();
                if (var4 != null) {
                    return this.deserializeWithView(var1, var2, var3, var4);
                }
            }

            while (var1.getCurrentToken() != JsonToken.END_OBJECT) {
                String var9 = var1.getCurrentName();
                var1.nextToken();
                SettableBeanProperty var5 = this._beanProperties.find(var9);
                if (var5 != null) {
                    try {
                        var3 = var5.deserializeSetAndReturn(var1, var2, var3);
                    } catch (Exception var7) {
                        this.wrapAndThrow(var7, var3, var9, var2);
                    }
                } else if (this._ignorableProps != null && this._ignorableProps.contains(var9)) {
                    var1.skipChildren();
                } else if (this._anySetter != null) {
                    try {
                        this._anySetter.deserializeAndSet(var1, var2, var3, var9);
                    } catch (Exception var8) {
                        this.wrapAndThrow(var8, var3, var9, var2);
                    }
                } else {
                    this.handleUnknownProperty(var1, var2, var3, var9);
                }

                var1.nextToken();
            }

            return var3;
        }
    }

    protected Object deserializeFromObjectUsingNonDefault(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null) {
            return this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        } else if (this._propertyBasedCreator != null) {
            return this._deserializeUsingPropertyBased(var1, var2);
        } else if (this._beanType.isAbstract()) {
            throw JsonMappingException.from(var1, "Can not instantiate abstract type " + this._beanType + " (need to add/enable type information?)");
        } else {
            throw JsonMappingException.from(
                var1,
                "No suitable constructor found for type " + this._beanType + ": can not instantiate from JSON object (need to add/enable type information?)"
            );
        }
    }

    public Object deserializeFromString(JsonParser var1, DeserializationContext var2) {
        if (this._objectIdReader != null) {
            return this.deserializeFromObjectId(var1, var2);
        }

        if (this._delegateDeserializer != null && !this._valueInstantiator.canCreateFromString()) {
            Object var3 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
            if (this._injectables != null) {
                this.injectValues(var2, var3);
            }

            return var3;
        } else {
            return this._valueInstantiator.createFromString(var2, var1.getText());
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Object deserializeFromNumber(JsonParser var1, DeserializationContext var2) {
        if (this._objectIdReader != null) {
            return this.deserializeFromObjectId(var1, var2);
        }

        switch (var1.getNumberType()) {
            case INT:
                if (this._delegateDeserializer != null && !this._valueInstantiator.canCreateFromInt()) {
                    Object var5 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                    if (this._injectables != null) {
                        this.injectValues(var2, var5);
                    }

                    return var5;
                }

                return this._valueInstantiator.createFromInt(var2, var1.getIntValue());
            case LONG:
                if (this._delegateDeserializer != null && !this._valueInstantiator.canCreateFromInt()) {
                    Object var4 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                    if (this._injectables != null) {
                        this.injectValues(var2, var4);
                    }

                    return var4;
                }

                return this._valueInstantiator.createFromLong(var2, var1.getLongValue());
            default:
                if (this._delegateDeserializer != null) {
                    Object var3 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                    if (this._injectables != null) {
                        this.injectValues(var2, var3);
                    }

                    return var3;
                } else {
                    throw var2.instantiationException(this.getBeanClass(), "no suitable creator method found to deserialize from JSON integer number");
                }
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Object deserializeFromDouble(JsonParser var1, DeserializationContext var2) {
        switch (var1.getNumberType()) {
            case FLOAT:
            case DOUBLE:
                if (this._delegateDeserializer != null && !this._valueInstantiator.canCreateFromDouble()) {
                    Object var3 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                    if (this._injectables != null) {
                        this.injectValues(var2, var3);
                    }

                    return var3;
                }

                return this._valueInstantiator.createFromDouble(var2, var1.getDoubleValue());
            default:
                if (this._delegateDeserializer != null) {
                    return this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                } else {
                    throw var2.instantiationException(this.getBeanClass(), "no suitable creator method found to deserialize from JSON floating-point number");
                }
        }
    }

    public Object deserializeFromBoolean(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null && !this._valueInstantiator.canCreateFromBoolean()) {
            Object var4 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
            if (this._injectables != null) {
                this.injectValues(var2, var4);
            }

            return var4;
        } else {
            boolean var3 = var1.getCurrentToken() == JsonToken.VALUE_TRUE;
            return this._valueInstantiator.createFromBoolean(var2, var3);
        }
    }

    public Object deserializeFromArray(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null) {
            try {
                Object var3 = this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
                if (this._injectables != null) {
                    this.injectValues(var2, var3);
                }

                return var3;
            } catch (Exception var4) {
                this.wrapInstantiationProblem(var4, var2);
            }
        }

        throw var2.mappingException(this.getBeanClass());
    }

    protected final Object _deserializeUsingPropertyBased(JsonParser var1, DeserializationContext var2) {
        PropertyBasedCreator var3 = this._propertyBasedCreator;
        PropertyValueBuffer var4 = var3.startBuilding(var1, var2);
        TokenBuffer var5 = null;
        JsonToken var6 = var1.getCurrentToken();

        Object var10;
        while (true) {
            if (var6 != JsonToken.FIELD_NAME) {
                Object var14;
                try {
                    var14 = var3.build(var2, var4);
                } catch (Exception var12) {
                    this.wrapInstantiationProblem(var12, var2);
                    return null;
                }

                if (var5 != null) {
                    if (var14.getClass() != this._beanType.getRawClass()) {
                        return this.handlePolymorphic(null, var2, var14, var5);
                    }

                    return this.handleUnknownProperties(var2, var14, var5);
                }

                return var14;
            }

            String var7 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var8 = var3.findCreatorProperty(var7);
            if (var8 != null) {
                Object var9 = var8.deserialize(var1, var2);
                if (var4.assignParameter(var8.getPropertyIndex(), var9)) {
                    var1.nextToken();

                    try {
                        var10 = var3.build(var2, var4);
                        break;
                    } catch (Exception var13) {
                        this.wrapAndThrow(var13, this._beanType.getRawClass(), var7, var2);
                    }
                }
            } else {
                SettableBeanProperty var15 = this._beanProperties.find(var7);
                if (var15 != null) {
                    var4.bufferProperty(var15, var15.deserialize(var1, var2));
                } else if (this._ignorableProps != null && this._ignorableProps.contains(var7)) {
                    var1.skipChildren();
                } else if (this._anySetter != null) {
                    var4.bufferAnyProperty(this._anySetter, var7, this._anySetter.deserialize(var1, var2));
                } else {
                    if (var5 == null) {
                        var5 = new TokenBuffer(var1.getCodec());
                    }

                    var5.writeFieldName(var7);
                    var5.copyCurrentStructure(var1);
                }
            }

            var6 = var1.nextToken();
        }

        if (var10.getClass() != this._beanType.getRawClass()) {
            return this.handlePolymorphic(var1, var2, var10, var5);
        }

        if (var5 != null) {
            var10 = this.handleUnknownProperties(var2, var10, var5);
        }

        return this._deserialize(var1, var2, var10);
    }

    protected Object handlePolymorphic(JsonParser var1, DeserializationContext var2, Object var3, TokenBuffer var4) {
        JsonDeserializer var5 = this._findSubclassDeserializer(var2, var3, var4);
        if (var5 != null) {
            if (var4 != null) {
                var4.writeEndObject();
                JsonParser var6 = var4.asParser();
                var6.nextToken();
                var3 = var5.deserialize(var6, var2, var3);
            }

            if (var1 != null) {
                var3 = var5.deserialize(var1, var2, var3);
            }

            return var3;
        } else {
            if (var4 != null) {
                var3 = this.handleUnknownProperties(var2, var3, var4);
            }

            if (var1 != null) {
                var3 = this.deserialize(var1, var2, var3);
            }

            return var3;
        }
    }

    protected final Object deserializeWithView(JsonParser var1, DeserializationContext var2, Object var3, Class<?> var4) {
        for (JsonToken var5 = var1.getCurrentToken(); var5 == JsonToken.FIELD_NAME; var5 = var1.nextToken()) {
            String var6 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var7 = this._beanProperties.find(var6);
            if (var7 != null) {
                if (!var7.visibleInView(var4)) {
                    var1.skipChildren();
                } else {
                    try {
                        var3 = var7.deserializeSetAndReturn(var1, var2, var3);
                    } catch (Exception var9) {
                        this.wrapAndThrow(var9, var3, var6, var2);
                    }
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var6)) {
                var1.skipChildren();
            } else if (this._anySetter != null) {
                this._anySetter.deserializeAndSet(var1, var2, var3, var6);
            } else {
                this.handleUnknownProperty(var1, var2, var3, var6);
            }
        }

        return var3;
    }

    protected Object deserializeWithUnwrapped(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null) {
            return this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        }

        if (this._propertyBasedCreator != null) {
            return this.deserializeUsingPropertyBasedWithUnwrapped(var1, var2);
        }

        TokenBuffer var3 = new TokenBuffer(var1.getCodec());
        var3.writeStartObject();
        Object var4 = this._valueInstantiator.createUsingDefault(var2);
        if (this._injectables != null) {
            this.injectValues(var2, var4);
        }

        Class var5 = this._needViewProcesing ? var2.getActiveView() : null;

        while (var1.getCurrentToken() != JsonToken.END_OBJECT) {
            String var6 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var7 = this._beanProperties.find(var6);
            if (var7 != null) {
                if (var5 != null && !var7.visibleInView(var5)) {
                    var1.skipChildren();
                } else {
                    try {
                        var4 = var7.deserializeSetAndReturn(var1, var2, var4);
                    } catch (Exception var10) {
                        this.wrapAndThrow(var10, var4, var6, var2);
                    }
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var6)) {
                var1.skipChildren();
            } else {
                var3.writeFieldName(var6);
                var3.copyCurrentStructure(var1);
                if (this._anySetter != null) {
                    try {
                        this._anySetter.deserializeAndSet(var1, var2, var4, var6);
                    } catch (Exception var9) {
                        this.wrapAndThrow(var9, var4, var6, var2);
                    }
                }
            }

            var1.nextToken();
        }

        var3.writeEndObject();
        this._unwrappedPropertyHandler.processUnwrapped(var1, var2, var4, var3);
        return var4;
    }

    protected Object deserializeWithUnwrapped(JsonParser var1, DeserializationContext var2, Object var3) {
        JsonToken var4 = var1.getCurrentToken();
        if (var4 == JsonToken.START_OBJECT) {
            var4 = var1.nextToken();
        }

        TokenBuffer var5 = new TokenBuffer(var1.getCodec());
        var5.writeStartObject();
        Class var6 = this._needViewProcesing ? var2.getActiveView() : null;

        while (var4 == JsonToken.FIELD_NAME) {
            String var7 = var1.getCurrentName();
            SettableBeanProperty var8 = this._beanProperties.find(var7);
            var1.nextToken();
            if (var8 != null) {
                if (var6 != null && !var8.visibleInView(var6)) {
                    var1.skipChildren();
                } else {
                    try {
                        var3 = var8.deserializeSetAndReturn(var1, var2, var3);
                    } catch (Exception var10) {
                        this.wrapAndThrow(var10, var3, var7, var2);
                    }
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var7)) {
                var1.skipChildren();
            } else {
                var5.writeFieldName(var7);
                var5.copyCurrentStructure(var1);
                if (this._anySetter != null) {
                    this._anySetter.deserializeAndSet(var1, var2, var3, var7);
                }
            }

            var4 = var1.nextToken();
        }

        var5.writeEndObject();
        this._unwrappedPropertyHandler.processUnwrapped(var1, var2, var3, var5);
        return var3;
    }

    protected Object deserializeUsingPropertyBasedWithUnwrapped(JsonParser var1, DeserializationContext var2) {
        PropertyBasedCreator var3 = this._propertyBasedCreator;
        PropertyValueBuffer var4 = var3.startBuilding(var1, var2);
        TokenBuffer var5 = new TokenBuffer(var1.getCodec());
        var5.writeStartObject();
        JsonToken var6 = var1.getCurrentToken();

        Object var10;
        while (true) {
            if (var6 != JsonToken.FIELD_NAME) {
                Object var15;
                try {
                    var15 = var3.build(var2, var4);
                } catch (Exception var12) {
                    this.wrapInstantiationProblem(var12, var2);
                    return null;
                }

                return this._unwrappedPropertyHandler.processUnwrapped(var1, var2, var15, var5);
            }

            String var7 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var8 = var3.findCreatorProperty(var7);
            if (var8 != null) {
                Object var9 = var8.deserialize(var1, var2);
                if (var4.assignParameter(var8.getPropertyIndex(), var9)) {
                    var6 = var1.nextToken();

                    try {
                        var10 = var3.build(var2, var4);
                        break;
                    } catch (Exception var13) {
                        this.wrapAndThrow(var13, this._beanType.getRawClass(), var7, var2);
                    }
                }
            } else {
                SettableBeanProperty var16 = this._beanProperties.find(var7);
                if (var16 != null) {
                    var4.bufferProperty(var16, var16.deserialize(var1, var2));
                } else if (this._ignorableProps != null && this._ignorableProps.contains(var7)) {
                    var1.skipChildren();
                } else {
                    var5.writeFieldName(var7);
                    var5.copyCurrentStructure(var1);
                    if (this._anySetter != null) {
                        var4.bufferAnyProperty(this._anySetter, var7, this._anySetter.deserialize(var1, var2));
                    }
                }
            }

            var6 = var1.nextToken();
        }

        while (var6 == JsonToken.FIELD_NAME) {
            var1.nextToken();
            var5.copyCurrentStructure(var1);
            var6 = var1.nextToken();
        }

        var5.writeEndObject();
        if (var10.getClass() != this._beanType.getRawClass()) {
            throw var2.mappingException("Can not create polymorphic instances with unwrapped values");
        } else {
            return this._unwrappedPropertyHandler.processUnwrapped(var1, var2, var10, var5);
        }
    }

    protected Object deserializeWithExternalTypeId(JsonParser var1, DeserializationContext var2) {
        return this._propertyBasedCreator != null
            ? this.deserializeUsingPropertyBasedWithExternalTypeId(var1, var2)
            : this.deserializeWithExternalTypeId(var1, var2, this._valueInstantiator.createUsingDefault(var2));
    }

    protected Object deserializeWithExternalTypeId(JsonParser var1, DeserializationContext var2, Object var3) {
        Class var4 = this._needViewProcesing ? var2.getActiveView() : null;
        ExternalTypeHandler var5 = this._externalTypeIdHandler.start();

        while (var1.getCurrentToken() != JsonToken.END_OBJECT) {
            String var6 = var1.getCurrentName();
            var1.nextToken();
            SettableBeanProperty var7 = this._beanProperties.find(var6);
            if (var7 != null) {
                if (var4 != null && !var7.visibleInView(var4)) {
                    var1.skipChildren();
                } else {
                    try {
                        var3 = var7.deserializeSetAndReturn(var1, var2, var3);
                    } catch (Exception var10) {
                        this.wrapAndThrow(var10, var3, var6, var2);
                    }
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var6)) {
                var1.skipChildren();
            } else if (!var5.handlePropertyValue(var1, var2, var6, var3)) {
                if (this._anySetter != null) {
                    try {
                        this._anySetter.deserializeAndSet(var1, var2, var3, var6);
                    } catch (Exception var9) {
                        this.wrapAndThrow(var9, var3, var6, var2);
                    }
                } else {
                    this.handleUnknownProperty(var1, var2, var3, var6);
                }
            }

            var1.nextToken();
        }

        return var5.complete(var1, var2, var3);
    }

    protected Object deserializeUsingPropertyBasedWithExternalTypeId(JsonParser var1, DeserializationContext var2) {
        throw new IllegalStateException("Deserialization with Builder, External type id, @JsonCreator not yet implemented");
    }
}

