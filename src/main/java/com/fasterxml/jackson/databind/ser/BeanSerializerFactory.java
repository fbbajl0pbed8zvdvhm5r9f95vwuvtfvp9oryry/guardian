package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.BeanProperty$Std;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.cfg.SerializerFactoryConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.impl.FilteredBeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.impl.ObjectIdWriter;
import com.fasterxml.jackson.databind.ser.impl.PropertyBasedObjectIdGenerator;
import com.fasterxml.jackson.databind.ser.std.MapSerializer;
import com.fasterxml.jackson.databind.type.TypeBindings;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanSerializerFactory extends BasicSerializerFactory {
    public static final BeanSerializerFactory instance = new BeanSerializerFactory(null);

    protected BeanSerializerFactory(SerializerFactoryConfig var1) {
        super(var1);
    }

    @Override
    public SerializerFactory withConfig(SerializerFactoryConfig var1) {
        if (this._factoryConfig == var1) {
            return this;
        } else if (this.getClass() != BeanSerializerFactory.class) {
            throw new IllegalStateException(
                "Subtype of BeanSerializerFactory ("
                    + this.getClass().getName()
                    + ") has not properly overridden method 'withAdditionalSerializers': can not instantiate subtype with "
                    + "additional serializer definitions"
            );
        } else {
            return new BeanSerializerFactory(var1);
        }
    }

    @Override
    protected Iterable<Serializers> customSerializers() {
        return this._factoryConfig.serializers();
    }

    @Override
    public JsonSerializer<Object> createSerializer(SerializerProvider var1, JavaType var2, BeanProperty var3) {
        SerializationConfig var4 = var1.getConfig();
        BeanDescription var5 = var4.introspect(var2);
        JsonSerializer var6 = this.findSerializerFromAnnotation(var1, var5.getClassInfo());
        if (var6 != null) {
            return var6;
        }

        JavaType var8 = this.modifyTypeByAnnotation(var4, var5.getClassInfo(), var2);
        boolean var7;
        if (var8 == var2) {
            var7 = false;
        } else {
            var7 = true;
            if (var8.getRawClass() != var2.getRawClass()) {
                var5 = var4.introspect(var8);
            }
        }

        for (Serializers var10 : this._factoryConfig.serializers()) {
            var6 = var10.findSerializer(var4, var8, var5);
            if (var6 != null) {
                return var6;
            }
        }

        var6 = this.findSerializerByAnnotations(var1, var8, var5);
        if (var6 != null) {
            return var6;
        }

        if (var2.isContainerType()) {
            if (!var7) {
                var7 = this.usesStaticTyping(var4, var5, null, var3);
            }

            return (JsonSerializer<Object>)this.buildContainerSerializer(var1, var8, var5, var3, var7);
        } else {
            var6 = this.findSerializerByLookup(var8, var4, var5, var7);
            if (var6 == null) {
                var6 = this.findSerializerByPrimaryType(var1, var8, var5, var7);
                if (var6 == null) {
                    var6 = this.findBeanSerializer(var1, var8, var5, var3);
                    if (var6 == null) {
                        var6 = this.findSerializerByAddonType(var4, var8, var5, var7);
                    }
                }
            }

            return var6;
        }
    }

    public JsonSerializer<Object> findBeanSerializer(SerializerProvider var1, JavaType var2, BeanDescription var3, BeanProperty var4) {
        if (!this.isPotentialBeanType(var2.getRawClass())) {
            return null;
        }

        JsonSerializer var5 = this.constructBeanSerializer(var1, var3, var4);
        if (this._factoryConfig.hasSerializerModifiers()) {
            for (BeanSerializerModifier var7 : this._factoryConfig.serializerModifiers()) {
                var5 = var7.modifySerializer(var1.getConfig(), var3, var5);
            }
        }

        return var5;
    }

    public TypeSerializer findPropertyTypeSerializer(JavaType var1, SerializationConfig var2, AnnotatedMember var3, BeanProperty var4) {
        AnnotationIntrospector var5 = var2.getAnnotationIntrospector();
        TypeResolverBuilder var6 = var5.findPropertyTypeResolver(var2, var3, var1);
        if (var6 == null) {
            return this.createTypeSerializer(var2, var1);
        }

        Collection var7 = var2.getSubtypeResolver().collectAndResolveSubtypes(var3, var2, var5);
        return var6.buildTypeSerializer(var2, var1, var7);
    }

    public TypeSerializer findPropertyContentTypeSerializer(JavaType var1, SerializationConfig var2, AnnotatedMember var3) {
        JavaType var4 = var1.getContentType();
        AnnotationIntrospector var5 = var2.getAnnotationIntrospector();
        TypeResolverBuilder var6 = var5.findPropertyContentTypeResolver(var2, var3, var1);
        if (var6 == null) {
            return this.createTypeSerializer(var2, var4);
        }

        Collection var7 = var2.getSubtypeResolver().collectAndResolveSubtypes(var3, var2, var5);
        return var6.buildTypeSerializer(var2, var4, var7);
    }

    protected JsonSerializer<Object> constructBeanSerializer(SerializerProvider var1, BeanDescription var2, BeanProperty var3) {
        if (var2.getBeanClass() == Object.class) {
            throw new IllegalArgumentException("Can not create bean serializer for Object.class");
        }

        SerializationConfig var4 = var1.getConfig();
        BeanSerializerBuilder var5 = this.constructBeanSerializerBuilder(var2);
        List var6 = this.findBeanProperties(var1, var2, var5);
        if (var6 == null) {
            var6 = new ArrayList();
        }

        if (this._factoryConfig.hasSerializerModifiers()) {
            for (BeanSerializerModifier var8 : this._factoryConfig.serializerModifiers()) {
                var6 = var8.changeProperties(var4, var2, var6);
            }
        }

        var6 = this.filterBeanProperties(var4, var2, var6);
        if (this._factoryConfig.hasSerializerModifiers()) {
            for (BeanSerializerModifier var17 : this._factoryConfig.serializerModifiers()) {
                var6 = var17.orderProperties(var4, var2, var6);
            }
        }

        var5.setObjectIdWriter(this.constructObjectIdHandler(var1, var2, var6));
        var5.setProperties(var6);
        var5.setFilterId(this.findFilterId(var4, var2));
        AnnotatedMember var16 = var2.findAnyGetter();
        if (var16 != null) {
            if (var4.canOverrideAccessModifiers()) {
                var16.fixAccess();
            }

            JavaType var18 = var16.getType(var2.bindingsForBeanType());
            boolean var9 = var4.isEnabled(MapperFeature.USE_STATIC_TYPING);
            JavaType var10 = var18.getContentType();
            TypeSerializer var11 = this.createTypeSerializer(var4, var10);
            MapSerializer var12 = MapSerializer.construct(null, var18, var9, var11, null, null);
            BeanProperty$Std var13 = new BeanProperty$Std(var16.getName(), var10, var2.getClassAnnotations(), var16);
            var5.setAnyGetter(new AnyGetterWriter(var13, var16, var12));
        }

        this.processViews(var4, var5);
        if (this._factoryConfig.hasSerializerModifiers()) {
            for (BeanSerializerModifier var21 : this._factoryConfig.serializerModifiers()) {
                var5 = var21.updateBuilder(var4, var2, var5);
            }
        }

        JsonSerializer var20 = var5.build();
        return var20 == null && var2.hasKnownClassAnnotations() ? var5.createDummy() : var20;
    }

    protected ObjectIdWriter constructObjectIdHandler(SerializerProvider var1, BeanDescription var2, List<BeanPropertyWriter> var3) {
        ObjectIdInfo var4 = var2.getObjectIdInfo();
        if (var4 == null) {
            return null;
        }

        Class var6 = var4.getGeneratorType();
        if (var6 != ObjectIdGenerators$PropertyGenerator.class) {
            JavaType var13 = var1.constructType(var6);
            JavaType var15 = var1.getTypeFactory().findTypeParameters(var13, ObjectIdGenerator.class)[0];
            ObjectIdGenerator var12 = var1.objectIdGeneratorInstance(var2.getClassInfo(), var4);
            return ObjectIdWriter.construct(var15, var4.getPropertyName(), var12);
        }

        String var7 = var4.getPropertyName();
        BeanPropertyWriter var8 = null;
        int var9 = 0;

        for (int var10 = var3.size(); var9 != var10; var9++) {
            BeanPropertyWriter var11 = (BeanPropertyWriter)var3.get(var9);
            if (var7.equals(var11.getName())) {
                var8 = var11;
                if (var9 > 0) {
                    var3.remove(var9);
                    var3.add(0, var8);
                }

                JavaType var16 = var8.getType();
                PropertyBasedObjectIdGenerator var5 = new PropertyBasedObjectIdGenerator(var4, var8);
                return ObjectIdWriter.construct(var16, null, var5);
            }
        }

        throw new IllegalArgumentException(
            "Invalid Object Id definition for " + var2.getBeanClass().getName() + ": can not find property with name '" + var7 + "'"
        );
    }

    protected BeanPropertyWriter constructFilteredBeanWriter(BeanPropertyWriter var1, Class<?>[] var2) {
        return FilteredBeanPropertyWriter.constructViewBased(var1, var2);
    }

    protected PropertyBuilder constructPropertyBuilder(SerializationConfig var1, BeanDescription var2) {
        return new PropertyBuilder(var1, var2);
    }

    protected BeanSerializerBuilder constructBeanSerializerBuilder(BeanDescription var1) {
        return new BeanSerializerBuilder(var1);
    }

    protected Object findFilterId(SerializationConfig var1, BeanDescription var2) {
        return var1.getAnnotationIntrospector().findFilterId(var2.getClassInfo());
    }

    protected boolean isPotentialBeanType(Class<?> var1) {
        return ClassUtil.canBeABeanType(var1) == null && !ClassUtil.isProxyType(var1);
    }

    protected List<BeanPropertyWriter> findBeanProperties(SerializerProvider var1, BeanDescription var2, BeanSerializerBuilder var3) {
        List var4 = var2.findProperties();
        SerializationConfig var5 = var1.getConfig();
        this.removeIgnorableTypes(var5, var2, var4);
        if (var5.isEnabled(MapperFeature.REQUIRE_SETTERS_FOR_GETTERS)) {
            this.removeSetterlessGetters(var5, var2, var4);
        }

        if (var4.isEmpty()) {
            return null;
        }

        boolean var6 = this.usesStaticTyping(var5, var2, null, null);
        PropertyBuilder var7 = this.constructPropertyBuilder(var5, var2);
        ArrayList var8 = new ArrayList(var4.size());
        TypeBindings var9 = var2.bindingsForBeanType();

        for (BeanPropertyDefinition var11 : var4) {
            AnnotatedMember var12 = var11.getAccessor();
            if (var11.isTypeId()) {
                if (var12 != null) {
                    if (var5.canOverrideAccessModifiers()) {
                        var12.fixAccess();
                    }

                    var3.setTypeId(var12);
                }
            } else {
                AnnotationIntrospector$ReferenceProperty var13 = var11.findReferenceType();
                if (var13 == null || !var13.isBackReference()) {
                    if (var12 instanceof AnnotatedMethod) {
                        var8.add(this._constructWriter(var1, var11, var9, var7, var6, (AnnotatedMethod)var12));
                    } else {
                        var8.add(this._constructWriter(var1, var11, var9, var7, var6, (AnnotatedField)var12));
                    }
                }
            }
        }

        return var8;
    }

    protected List<BeanPropertyWriter> filterBeanProperties(SerializationConfig var1, BeanDescription var2, List<BeanPropertyWriter> var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        AnnotatedClass var5 = var2.getClassInfo();
        String[] var6 = var4.findPropertiesToIgnore(var5);
        if (var6 != null && var6.length > 0) {
            HashSet var7 = ArrayBuilders.arrayToSet(var6);
            Iterator var8 = var3.iterator();

            while (var8.hasNext()) {
                if (var7.contains(((BeanPropertyWriter)var8.next()).getName())) {
                    var8.remove();
                }
            }
        }

        return var3;
    }

    protected void processViews(SerializationConfig var1, BeanSerializerBuilder var2) {
        List var3 = var2.getProperties();
        boolean var4 = var1.isEnabled(MapperFeature.DEFAULT_VIEW_INCLUSION);
        int var5 = var3.size();
        int var6 = 0;
        BeanPropertyWriter[] var7 = new BeanPropertyWriter[var5];

        for (int var8 = 0; var8 < var5; var8++) {
            BeanPropertyWriter var9 = (BeanPropertyWriter)var3.get(var8);
            Class[] var10 = var9.getViews();
            if (var10 == null) {
                if (var4) {
                    var7[var8] = var9;
                }
            } else {
                var6++;
                var7[var8] = this.constructFilteredBeanWriter(var9, var10);
            }
        }

        if (!var4 || var6 != 0) {
            var2.setFilteredProperties(var7);
        }
    }

    protected void removeIgnorableTypes(SerializationConfig var1, BeanDescription var2, List<BeanPropertyDefinition> var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        HashMap var5 = new HashMap();
        Iterator var6 = var3.iterator();

        while (var6.hasNext()) {
            BeanPropertyDefinition var7 = (BeanPropertyDefinition)var6.next();
            AnnotatedMember var8 = var7.getAccessor();
            if (var8 == null) {
                var6.remove();
            } else {
                Class var9 = var8.getRawType();
                Boolean var10 = (Boolean)var5.get(var9);
                if (var10 == null) {
                    BeanDescription var11 = var1.introspectClassAnnotations(var9);
                    AnnotatedClass var12 = var11.getClassInfo();
                    var10 = var4.isIgnorableType(var12);
                    if (var10 == null) {
                        var10 = Boolean.FALSE;
                    }

                    var5.put(var9, var10);
                }

                if (var10) {
                    var6.remove();
                }
            }
        }
    }

    protected void removeSetterlessGetters(SerializationConfig var1, BeanDescription var2, List<BeanPropertyDefinition> var3) {
        Iterator var4 = var3.iterator();

        while (var4.hasNext()) {
            BeanPropertyDefinition var5 = (BeanPropertyDefinition)var4.next();
            if (!var5.couldDeserialize() && !var5.isExplicitlyIncluded()) {
                var4.remove();
            }
        }
    }

    protected BeanPropertyWriter _constructWriter(
        SerializerProvider var1, BeanPropertyDefinition var2, TypeBindings var3, PropertyBuilder var4, boolean var5, AnnotatedMember var6
    ) {
        String var7 = var2.getName();
        if (var1.canOverrideAccessModifiers()) {
            var6.fixAccess();
        }

        JavaType var8 = var6.getType(var3);
        BeanProperty$Std var9 = new BeanProperty$Std(var7, var8, var4.getClassAnnotations(), var6);
        JsonSerializer var10 = this.findSerializerFromAnnotation(var1, var6);
        if (var10 instanceof ResolvableSerializer) {
            ((ResolvableSerializer)var10).resolve(var1);
        }

        if (var10 instanceof ContextualSerializer) {
            var10 = ((ContextualSerializer)var10).createContextual(var1, var9);
        }

        TypeSerializer var11 = null;
        if (ClassUtil.isCollectionMapOrArray(var8.getRawClass())) {
            var11 = this.findPropertyContentTypeSerializer(var8, var1.getConfig(), var6);
        }

        TypeSerializer var12 = this.findPropertyTypeSerializer(var8, var1.getConfig(), var6, var9);
        return var4.buildWriter(var2, var8, var10, var12, var11, var6, var5);
    }
}

