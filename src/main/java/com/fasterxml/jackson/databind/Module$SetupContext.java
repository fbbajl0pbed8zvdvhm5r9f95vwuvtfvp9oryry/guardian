package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonFactory$Feature;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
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
public interface Module$SetupContext {
    Version getMapperVersion();

    <C extends ObjectCodec> C getOwner();

    TypeFactory getTypeFactory();

    boolean isEnabled(MapperFeature mapperFeature);

    boolean isEnabled(DeserializationFeature deserializationFeature);

    boolean isEnabled(SerializationFeature serializationFeature);

    boolean isEnabled(JsonFactory$Feature feature);

    boolean isEnabled(JsonParser$Feature feature);

    boolean isEnabled(JsonGenerator$Feature feature);

    void addDeserializers(Deserializers deserializers);

    void addKeyDeserializers(KeyDeserializers keyDeserializers);

    void addSerializers(Serializers serializers);

    void addKeySerializers(Serializers serializers);

    void addBeanDeserializerModifier(BeanDeserializerModifier beanDeserializerModifier);

    void addBeanSerializerModifier(BeanSerializerModifier beanSerializerModifier);

    void addAbstractTypeResolver(AbstractTypeResolver abstractTypeResolver);

    void addTypeModifier(TypeModifier typeModifier);

    void addValueInstantiators(ValueInstantiators valueInstantiators);

    void insertAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    void appendAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    void registerSubtypes(Class<?>... classs);

    void registerSubtypes(NamedType... namedTypes);

    void setMixInAnnotations(Class<?> class_, Class<?> class_2);

    void addDeserializationProblemHandler(DeserializationProblemHandler deserializationProblemHandler);
}

