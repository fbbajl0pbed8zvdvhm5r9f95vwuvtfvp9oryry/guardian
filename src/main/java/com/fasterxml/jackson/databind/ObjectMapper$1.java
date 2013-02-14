package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonFactory$Feature;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.deser.DeserializerFactory;
import com.fasterxml.jackson.databind.deser.Deserializers;
import com.fasterxml.jackson.databind.deser.KeyDeserializers;
import com.fasterxml.jackson.databind.deser.ValueInstantiators;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;
import com.fasterxml.jackson.databind.ser.Serializers;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.type.TypeModifier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ObjectMapper$1 implements Module$SetupContext {
    ObjectMapper$1(ObjectMapper var1, ObjectMapper var2) {
        this.this$0 = var1;
        this.val$mapper = var2;
    }

    @Override
    public Version getMapperVersion() {
        return this.this$0.version();
    }

    @Override
    public <C extends ObjectCodec> C getOwner() {
        return (C)this.val$mapper;
    }

    @Override
    public TypeFactory getTypeFactory() {
        return this.this$0._typeFactory;
    }

    @Override
    public boolean isEnabled(MapperFeature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public boolean isEnabled(DeserializationFeature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public boolean isEnabled(SerializationFeature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public boolean isEnabled(JsonFactory$Feature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public boolean isEnabled(JsonParser$Feature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public boolean isEnabled(JsonGenerator$Feature var1) {
        return this.val$mapper.isEnabled(var1);
    }

    @Override
    public void addDeserializers(Deserializers var1) {
        DeserializerFactory var2 = this.val$mapper._deserializationContext._factory.withAdditionalDeserializers(var1);
        this.val$mapper._deserializationContext = this.val$mapper._deserializationContext.with(var2);
    }

    @Override
    public void addKeyDeserializers(KeyDeserializers var1) {
        DeserializerFactory var2 = this.val$mapper._deserializationContext._factory.withAdditionalKeyDeserializers(var1);
        this.val$mapper._deserializationContext = this.val$mapper._deserializationContext.with(var2);
    }

    @Override
    public void addBeanDeserializerModifier(BeanDeserializerModifier var1) {
        DeserializerFactory var2 = this.val$mapper._deserializationContext._factory.withDeserializerModifier(var1);
        this.val$mapper._deserializationContext = this.val$mapper._deserializationContext.with(var2);
    }

    @Override
    public void addSerializers(Serializers var1) {
        this.val$mapper._serializerFactory = this.val$mapper._serializerFactory.withAdditionalSerializers(var1);
    }

    @Override
    public void addKeySerializers(Serializers var1) {
        this.val$mapper._serializerFactory = this.val$mapper._serializerFactory.withAdditionalKeySerializers(var1);
    }

    @Override
    public void addBeanSerializerModifier(BeanSerializerModifier var1) {
        this.val$mapper._serializerFactory = this.val$mapper._serializerFactory.withSerializerModifier(var1);
    }

    @Override
    public void addAbstractTypeResolver(AbstractTypeResolver var1) {
        DeserializerFactory var2 = this.val$mapper._deserializationContext._factory.withAbstractTypeResolver(var1);
        this.val$mapper._deserializationContext = this.val$mapper._deserializationContext.with(var2);
    }

    @Override
    public void addTypeModifier(TypeModifier var1) {
        TypeFactory var2 = this.val$mapper._typeFactory;
        var2 = var2.withModifier(var1);
        this.val$mapper.setTypeFactory(var2);
    }

    @Override
    public void addValueInstantiators(ValueInstantiators var1) {
        DeserializerFactory var2 = this.val$mapper._deserializationContext._factory.withValueInstantiators(var1);
        this.val$mapper._deserializationContext = this.val$mapper._deserializationContext.with(var2);
    }

    @Override
    public void insertAnnotationIntrospector(AnnotationIntrospector var1) {
        this.val$mapper._deserializationConfig = this.val$mapper._deserializationConfig.withInsertedAnnotationIntrospector(var1);
        this.val$mapper._serializationConfig = this.val$mapper._serializationConfig.withInsertedAnnotationIntrospector(var1);
    }

    @Override
    public void appendAnnotationIntrospector(AnnotationIntrospector var1) {
        this.val$mapper._deserializationConfig = this.val$mapper._deserializationConfig.withAppendedAnnotationIntrospector(var1);
        this.val$mapper._serializationConfig = this.val$mapper._serializationConfig.withAppendedAnnotationIntrospector(var1);
    }

    @Override
    public void registerSubtypes(Class<?>... var1) {
        this.val$mapper.registerSubtypes(var1);
    }

    @Override
    public void registerSubtypes(NamedType... var1) {
        this.val$mapper.registerSubtypes(var1);
    }

    @Override
    public void setMixInAnnotations(Class<?> var1, Class<?> var2) {
        this.val$mapper.addMixInAnnotations(var1, var2);
    }

    @Override
    public void addDeserializationProblemHandler(DeserializationProblemHandler var1) {
        this.val$mapper.addHandler(var1);
    }
}

