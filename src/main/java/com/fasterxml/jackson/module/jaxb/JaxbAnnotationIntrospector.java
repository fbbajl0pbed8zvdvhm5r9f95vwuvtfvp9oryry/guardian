package com.fasterxml.jackson.module.jaxb;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.impl.StdTypeResolverBuilder;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.BeanUtil;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.module.jaxb.deser.XmlAdapterJsonDeserializer;
import com.fasterxml.jackson.module.jaxb.ser.XmlAdapterJsonSerializer;
import java.beans.Introspector;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Member;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAccessOrder;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorOrder;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlElementRefs;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlID;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlValue;
import javax.xml.bind.annotation.XmlElement.DEFAULT;
import javax.xml.bind.annotation.adapters.XmlAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapters;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JaxbAnnotationIntrospector extends AnnotationIntrospector implements Versioned {
    protected static final String MARKER_FOR_DEFAULT = "##default";
    protected final String _jaxbPackageName;
    protected final JsonSerializer _dataHandlerSerializer;
    protected final JsonDeserializer _dataHandlerDeserializer;
    protected final TypeFactory _typeFactory;

    public JaxbAnnotationIntrospector() {
        this(TypeFactory.defaultInstance());
    }

    public JaxbAnnotationIntrospector(MapperConfig var1) {
        this(var1.getTypeFactory());
    }

    public JaxbAnnotationIntrospector(TypeFactory var1) {
        this._typeFactory = var1 == null ? TypeFactory.defaultInstance() : var1;
        this._jaxbPackageName = XmlElement.class.getPackage().getName();
        JsonSerializer var2 = null;
        JsonDeserializer var3 = null;

        try {
            var2 = (JsonSerializer)Class.forName("org.codehaus.jackson.xc.DataHandlerJsonSerializer").newInstance();
            var3 = (JsonDeserializer)Class.forName("org.codehaus.jackson.xc.DataHandlerJsonDeserializer").newInstance();
        } catch (Throwable var5) {
        }

        this._dataHandlerSerializer = var2;
        this._dataHandlerDeserializer = var3;
    }

    @Override
    public Version version() {
        return ModuleVersion.instance.version();
    }

    @Override
    public boolean isHandled(Annotation var1) {
        Class var2 = var1.annotationType();
        Package var3 = var2.getPackage();
        String var4 = var3 != null ? var3.getName() : var2.getName();
        return var4.startsWith(this._jaxbPackageName);
    }

    @Override
    public ObjectIdInfo findObjectIdInfo(Annotated var1) {
        if (!(var1 instanceof AnnotatedClass)) {
            return null;
        }

        AnnotatedClass var2 = (AnnotatedClass)var1;
        String var3 = null;

        label42:
        for (AnnotatedMethod var5 : var2.memberMethods()) {
            XmlID var6 = (XmlID)var5.getAnnotation(XmlID.class);
            if (var6 != null) {
                switch (var5.getParameterCount()) {
                    case 0:
                        var3 = findJaxbPropertyName(var5, var5.getRawType(), BeanUtil.okNameForGetter(var5));
                        break label42;
                    case 1:
                        var3 = findJaxbPropertyName(var5, var5.getRawType(), BeanUtil.okNameForSetter(var5));
                        break label42;
                }
            }
        }

        if (var3 == null) {
            for (AnnotatedField var9 : var2.fields()) {
                XmlID var10 = (XmlID)var9.getAnnotation(XmlID.class);
                if (var10 != null) {
                    var3 = findJaxbPropertyName(var9, var9.getRawType(), var9.getName());
                    break;
                }
            }
        }

        if (var3 != null) {
            Class<Object> var8 = Object.class;
            return new ObjectIdInfo(var3, var8, ObjectIdGenerators$PropertyGenerator.class);
        } else {
            return null;
        }
    }

    @Override
    public String findRootName(AnnotatedClass var1) {
        XmlRootElement var2 = this.findRootElementAnnotation(var1);
        if (var2 != null) {
            String var3 = var2.name();
            return "##default".equals(var3) ? "" : var3;
        } else {
            return null;
        }
    }

    @Override
    public Boolean findIgnoreUnknownProperties(AnnotatedClass var1) {
        return null;
    }

    @Override
    public Boolean isIgnorableType(AnnotatedClass var1) {
        return null;
    }

    @Override
    public boolean hasIgnoreMarker(AnnotatedMember var1) {
        return var1.getAnnotation(XmlTransient.class) != null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public VisibilityChecker findAutoDetectVisibility(AnnotatedClass var1, VisibilityChecker var2) {
        XmlAccessType var3 = this.findAccessType(var1);
        if (var3 == null) {
            return var2;
        }

        switch (var3) {
            case FIELD:
                return var2.withFieldVisibility(JsonAutoDetect$Visibility.ANY)
                    .withSetterVisibility(JsonAutoDetect$Visibility.NONE)
                    .withGetterVisibility(JsonAutoDetect$Visibility.NONE)
                    .withIsGetterVisibility(JsonAutoDetect$Visibility.NONE);
            case NONE:
                return var2.withFieldVisibility(JsonAutoDetect$Visibility.NONE)
                    .withSetterVisibility(JsonAutoDetect$Visibility.NONE)
                    .withGetterVisibility(JsonAutoDetect$Visibility.NONE)
                    .withIsGetterVisibility(JsonAutoDetect$Visibility.NONE);
            case PROPERTY:
                return var2.withFieldVisibility(JsonAutoDetect$Visibility.NONE)
                    .withSetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY)
                    .withGetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY)
                    .withIsGetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY);
            case PUBLIC_MEMBER:
                return var2.withFieldVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY)
                    .withSetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY)
                    .withGetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY)
                    .withIsGetterVisibility(JsonAutoDetect$Visibility.PUBLIC_ONLY);
            default:
                return var2;
        }
    }

    protected XmlAccessType findAccessType(Annotated var1) {
        XmlAccessorType var2 = (XmlAccessorType)this.findAnnotation(XmlAccessorType.class, var1, true, true, true);
        return var2 == null ? null : var2.value();
    }

    @Override
    public TypeResolverBuilder findTypeResolver(MapperConfig var1, AnnotatedClass var2, JavaType var3) {
        return null;
    }

    @Override
    public TypeResolverBuilder findPropertyTypeResolver(MapperConfig var1, AnnotatedMember var2, JavaType var3) {
        return var3.isContainerType() ? null : this._typeResolverFromXmlElements(var2);
    }

    @Override
    public TypeResolverBuilder findPropertyContentTypeResolver(MapperConfig var1, AnnotatedMember var2, JavaType var3) {
        if (!var3.isContainerType()) {
            throw new IllegalArgumentException("Must call method with a container type (got " + var3 + ")");
        } else {
            return this._typeResolverFromXmlElements(var2);
        }
    }

    protected TypeResolverBuilder _typeResolverFromXmlElements(AnnotatedMember var1) {
        XmlElements var2 = (XmlElements)this.findAnnotation(XmlElements.class, var1, false, false, false);
        XmlElementRefs var3 = (XmlElementRefs)this.findAnnotation(XmlElementRefs.class, var1, false, false, false);
        if (var2 == null && var3 == null) {
            return null;
        }

        StdTypeResolverBuilder var4 = new StdTypeResolverBuilder();
        TypeResolverBuilder var5 = var4.init(JsonTypeInfo$Id.NAME, null);
        return var5.inclusion(JsonTypeInfo$As.WRAPPER_OBJECT);
    }

    @Override
    public List findSubtypes(Annotated var1) {
        XmlElements var2 = (XmlElements)this.findAnnotation(XmlElements.class, var1, false, false, false);
        if (var2 != null) {
            ArrayList var12 = new ArrayList();

            for (XmlElement var16 : var2.value()) {
                String var17 = var16.name();
                if ("##default".equals(var17)) {
                    var17 = null;
                }

                var12.add(new NamedType(var16.type(), var17));
            }

            return var12;
        } else {
            XmlElementRefs var3 = (XmlElementRefs)this.findAnnotation(XmlElementRefs.class, var1, false, false, false);
            if (var3 == null) {
                return null;
            }

            ArrayList var4 = new ArrayList();

            for (XmlElementRef var8 : var3.value()) {
                Class var9 = var8.type();
                if (!JAXBElement.class.isAssignableFrom(var9)) {
                    String var10 = var8.name();
                    if (var10 == null || "##default".equals(var10)) {
                        XmlRootElement var11 = var9.getAnnotation(XmlRootElement.class);
                        if (var11 != null) {
                            var10 = var11.name();
                        }
                    }

                    if (var10 == null || "##default".equals(var10)) {
                        var10 = Introspector.decapitalize(var9.getSimpleName());
                    }

                    var4.add(new NamedType(var9, var10));
                }
            }

            return var4;
        }
    }

    @Override
    public String findTypeName(AnnotatedClass var1) {
        XmlType var2 = (XmlType)this.findAnnotation(XmlType.class, var1, false, false, false);
        if (var2 != null) {
            String var3 = var2.name();
            if (!"##default".equals(var3)) {
                return var3;
            }
        }

        return null;
    }

    public JsonSerializer findSerializer(Annotated var1) {
        Class var2 = var1.getRawType();
        XmlAdapter var3 = this.findAdapter(var1, true, var2);
        if (var3 != null) {
            if (!this.isContainerType(var2)) {
                return new XmlAdapterJsonSerializer(var3);
            }

            if (this.adapterTypeMatches(var3, var2)) {
                return new XmlAdapterJsonSerializer(var3);
            }
        }

        return var2 != null && this._dataHandlerSerializer != null && this.isDataHandler(var2) ? this._dataHandlerSerializer : null;
    }

    private boolean isDataHandler(Class var1) {
        return var1 != null && Object.class != var1 && ("javax.activation.DataHandler".equals(var1.getName()) || this.isDataHandler(var1.getSuperclass()));
    }

    @Override
    public Object findContentSerializer(Annotated var1) {
        XmlAdapter var2 = this._findContentAdapter(var1);
        return var2 == null ? null : new XmlAdapterJsonSerializer(var2);
    }

    @Override
    public Class findSerializationType(Annotated var1) {
        XmlElement var2 = (XmlElement)this.findAnnotation(XmlElement.class, var1, false, false, false);
        if (var2 != null && var2.type() != DEFAULT.class) {
            Class var3 = var1.getRawType();
            if (this.isContainerType(var3)) {
                return null;
            }

            Class var4 = var2.type();
            return var1.getAnnotation(XmlJavaTypeAdapter.class) != null ? null : var4;
        } else {
            return null;
        }
    }

    @Override
    public JsonInclude$Include findSerializationInclusion(Annotated var1, JsonInclude$Include var2) {
        XmlElementWrapper var3 = (XmlElementWrapper)var1.getAnnotation(XmlElementWrapper.class);
        if (var3 != null) {
            return var3.nillable() ? JsonInclude$Include.ALWAYS : JsonInclude$Include.NON_NULL;
        } else {
            XmlElement var4 = (XmlElement)var1.getAnnotation(XmlElement.class);
            if (var4 != null) {
                return var4.nillable() ? JsonInclude$Include.ALWAYS : JsonInclude$Include.NON_NULL;
            } else {
                return var2;
            }
        }
    }

    @Override
    public String[] findSerializationPropertyOrder(AnnotatedClass var1) {
        XmlType var2 = (XmlType)this.findAnnotation(XmlType.class, var1, true, true, true);
        if (var2 == null) {
            return null;
        }

        String[] var3 = var2.propOrder();
        return var3 != null && var3.length != 0 ? var3 : null;
    }

    @Override
    public Boolean findSerializationSortAlphabetically(AnnotatedClass var1) {
        XmlAccessorOrder var2 = (XmlAccessorOrder)this.findAnnotation(XmlAccessorOrder.class, var1, true, true, true);
        return var2 == null ? null : var2.value() == XmlAccessOrder.ALPHABETICAL;
    }

    @Override
    public String findSerializationName(AnnotatedMethod var1) {
        if (!this.isVisible(var1)) {
            return null;
        }

        String var2 = findJaxbPropertyName(var1, var1.getRawType(), BeanUtil.okNameForGetter(var1));
        if (var2 == null) {
        }

        return var2;
    }

    @Override
    public boolean hasAsValueAnnotation(AnnotatedMethod var1) {
        return false;
    }

    @Override
    public String findEnumValue(Enum var1) {
        Class var2 = var1.getDeclaringClass();
        String var3 = var1.name();

        try {
            XmlEnumValue var4 = var2.getDeclaredField(var3).getAnnotation(XmlEnumValue.class);
            return var4 != null ? var4.value() : var3;
        } catch (NoSuchFieldException var5) {
            throw new IllegalStateException("Could not locate Enum entry '" + var3 + "' (Enum class " + var2.getName() + ")", var5);
        }
    }

    @Override
    public String findSerializationName(AnnotatedField var1) {
        if (!this.isVisible(var1)) {
            return null;
        }

        String var2 = findJaxbPropertyName(var1, var1.getRawType(), null);
        return var2 == null ? var1.getName() : var2;
    }

    @Override
    public Object findDeserializer(Annotated var1) {
        Class var2 = var1.getRawType();
        XmlAdapter var3 = this.findAdapter(var1, true, var2);
        if (var3 != null) {
            if (!this.isContainerType(var2)) {
                return new XmlAdapterJsonDeserializer(var3);
            }

            if (this.adapterTypeMatches(var3, var2)) {
                return new XmlAdapterJsonDeserializer(var3);
            }
        }

        return var2 != null && this._dataHandlerDeserializer != null && this.isDataHandler(var2) ? this._dataHandlerDeserializer : null;
    }

    @Override
    public Object findKeyDeserializer(Annotated var1) {
        return null;
    }

    @Override
    public Object findContentDeserializer(Annotated var1) {
        XmlAdapter var2 = this._findContentAdapter(var1);
        return var2 == null ? null : new XmlAdapterJsonDeserializer(var2);
    }

    @Override
    public Class findDeserializationType(Annotated var1, JavaType var2) {
        return !var2.isContainerType() ? this._doFindDeserializationType(var1, var2) : null;
    }

    @Override
    public Class findDeserializationContentType(Annotated var1, JavaType var2) {
        return this._doFindDeserializationType(var1, var2);
    }

    protected Class _doFindDeserializationType(Annotated var1, JavaType var2) {
        if (var1.hasAnnotation(XmlJavaTypeAdapter.class)) {
            return null;
        }

        XmlElement var3 = (XmlElement)this.findAnnotation(XmlElement.class, var1, false, false, false);
        if (var3 != null) {
            Class var4 = var3.type();
            if (var4 != DEFAULT.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public String findDeserializationName(AnnotatedMethod var1) {
        if (!this.isVisible(var1)) {
            return null;
        }

        Class var2 = var1.getRawParameterType(0);
        return findJaxbPropertyName(var1, var2, BeanUtil.okNameForSetter(var1));
    }

    @Override
    public boolean hasAnySetterAnnotation(AnnotatedMethod var1) {
        return false;
    }

    @Override
    public boolean hasCreatorAnnotation(Annotated var1) {
        return false;
    }

    @Override
    public String findDeserializationName(AnnotatedField var1) {
        if (!this.isVisible(var1)) {
            return null;
        }

        String var2 = findJaxbPropertyName(var1, var1.getRawType(), null);
        return var2 == null ? var1.getName() : var2;
    }

    @Override
    public String findDeserializationName(AnnotatedParameter var1) {
        return null;
    }

    private boolean isVisible(AnnotatedField var1) {
        for (Annotation var5 : var1.getAnnotated().getDeclaredAnnotations()) {
            if (this.isHandled(var5)) {
                return true;
            }
        }

        XmlAccessType var6 = XmlAccessType.PUBLIC_MEMBER;
        XmlAccessorType var7 = (XmlAccessorType)this.findAnnotation(XmlAccessorType.class, var1, true, true, true);
        if (var7 != null) {
            var6 = var7.value();
        }

        if (var6 == XmlAccessType.FIELD) {
            return true;
        } else {
            return var6 == XmlAccessType.PUBLIC_MEMBER ? Modifier.isPublic(var1.getAnnotated().getModifiers()) : false;
        }
    }

    private boolean isVisible(AnnotatedMethod var1) {
        for (Annotation var5 : var1.getAnnotated().getDeclaredAnnotations()) {
            if (this.isHandled(var5)) {
                return true;
            }
        }

        XmlAccessType var6 = XmlAccessType.PUBLIC_MEMBER;
        XmlAccessorType var7 = (XmlAccessorType)this.findAnnotation(XmlAccessorType.class, var1, true, true, true);
        if (var7 != null) {
            var6 = var7.value();
        }

        return var6 != XmlAccessType.PROPERTY && var6 != XmlAccessType.PUBLIC_MEMBER ? false : Modifier.isPublic(var1.getModifiers());
    }

    private Annotation findAnnotation(Class var1, Annotated var2, boolean var3, boolean var4, boolean var5) {
        Annotation var6 = var2.getAnnotation(var1);
        if (var6 != null) {
            return var6;
        }

        Class var7 = null;
        if (var2 instanceof AnnotatedParameter) {
            var7 = ((AnnotatedParameter)var2).getDeclaringClass();
        } else {
            AnnotatedElement var8 = var2.getAnnotated();
            if (var8 instanceof Member) {
                var7 = ((Member)var8).getDeclaringClass();
                if (var4) {
                    var6 = var7.getAnnotation(var1);
                    if (var6 != null) {
                        return var6;
                    }
                }
            } else {
                if (!(var8 instanceof Class)) {
                    throw new IllegalStateException("Unsupported annotated member: " + var2.getClass().getName());
                }

                var7 = (Class)var8;
            }
        }

        if (var7 != null) {
            if (var5) {
                for (Class var12 = var7.getSuperclass(); var12 != null && var12 != Object.class; var12 = var12.getSuperclass()) {
                    var6 = var12.getAnnotation(var1);
                    if (var6 != null) {
                        return var6;
                    }
                }
            }

            if (var3) {
                Package var13 = var7.getPackage();
                if (var13 != null) {
                    return var7.getPackage().getAnnotation(var1);
                }
            }
        }

        return null;
    }

    private static String findJaxbPropertyName(Annotated var0, Class var1, String var2) {
        XmlAttribute var3 = (XmlAttribute)var0.getAnnotation(XmlAttribute.class);
        if (var3 != null) {
            String var9 = var3.name();
            return !"##default".equals(var9) ? var9 : var2;
        }

        XmlElement var4 = (XmlElement)var0.getAnnotation(XmlElement.class);
        if (var4 != null) {
            String var10 = var4.name();
            return !"##default".equals(var10) ? var10 : var2;
        }

        XmlElementWrapper var5 = (XmlElementWrapper)var0.getAnnotation(XmlElementWrapper.class);
        if (var5 != null) {
            String var11 = var5.name();
            return !"##default".equals(var11) ? var11 : var2;
        }

        XmlElementRef var6 = (XmlElementRef)var0.getAnnotation(XmlElementRef.class);
        if (var6 != null) {
            String var7 = var6.name();
            if (!"##default".equals(var7)) {
                return var7;
            }

            if (var1 != null) {
                XmlRootElement var8 = var1.getAnnotation(XmlRootElement.class);
                if (var8 != null) {
                    var7 = var8.name();
                    if (!"##default".equals(var7)) {
                        return var7;
                    }

                    return Introspector.decapitalize(var1.getSimpleName());
                }
            }
        }

        XmlValue var12 = (XmlValue)var0.getAnnotation(XmlValue.class);
        return var12 != null ? "value" : null;
    }

    private XmlRootElement findRootElementAnnotation(AnnotatedClass var1) {
        return (XmlRootElement)this.findAnnotation(XmlRootElement.class, var1, true, false, true);
    }

    private XmlAdapter findAdapter(Annotated var1, boolean var2, Class var3) {
        if (var1 instanceof AnnotatedClass) {
            return this.findAdapterForClass((AnnotatedClass)var1, var2);
        }

        Member var4 = (Member)var1.getAnnotated();
        if (var4 != null) {
            Class var5 = var4.getDeclaringClass();
            if (var5 != null) {
                XmlJavaTypeAdapter var6 = var5.getAnnotation(XmlJavaTypeAdapter.class);
                if (var6 != null) {
                    XmlAdapter var7 = this.checkAdapter(var6, var3);
                    if (var7 != null) {
                        return var7;
                    }
                }
            }
        }

        XmlJavaTypeAdapter var12 = (XmlJavaTypeAdapter)this.findAnnotation(XmlJavaTypeAdapter.class, var1, true, false, false);
        if (var12 != null) {
            XmlAdapter var13 = this.checkAdapter(var12, var3);
            if (var13 != null) {
                return var13;
            }
        }

        XmlJavaTypeAdapters var14 = (XmlJavaTypeAdapters)this.findAnnotation(XmlJavaTypeAdapters.class, var1, true, false, false);
        if (var14 != null) {
            for (XmlJavaTypeAdapter var10 : var14.value()) {
                XmlAdapter var11 = this.checkAdapter(var10, var3);
                if (var11 != null) {
                    return var11;
                }
            }
        }

        return null;
    }

    private final XmlAdapter checkAdapter(XmlJavaTypeAdapter var1, Class var2) {
        Class var3 = var1.type();
        if (var3 != javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter.DEFAULT.class && !var3.isAssignableFrom(var2)) {
            return null;
        }

        Class var4 = var1.value();
        return (XmlAdapter)ClassUtil.createInstance(var4, false);
    }

    private XmlAdapter findAdapterForClass(AnnotatedClass var1, boolean var2) {
        XmlJavaTypeAdapter var3 = var1.getAnnotated().getAnnotation(XmlJavaTypeAdapter.class);
        if (var3 != null) {
            Class var4 = var3.value();
            return (XmlAdapter)ClassUtil.createInstance(var4, false);
        } else {
            return null;
        }
    }

    private final TypeFactory getTypeFactory() {
        return this._typeFactory;
    }

    private boolean isContainerType(Class var1) {
        return var1.isArray() || Collection.class.isAssignableFrom(var1) || Map.class.isAssignableFrom(var1);
    }

    private boolean adapterTypeMatches(XmlAdapter var1, Class var2) {
        return this.findAdapterBoundType(var1).isAssignableFrom(var2);
    }

    private Class findAdapterBoundType(XmlAdapter var1) {
        TypeFactory var2 = this.getTypeFactory();
        JavaType var3 = var2.constructType(var1.getClass());
        JavaType[] var4 = var2.findTypeParameters(var3, XmlAdapter.class);
        return var4 != null && var4.length >= 2 ? var4[1].getRawClass() : Object.class;
    }

    protected XmlAdapter _findContentAdapter(Annotated var1) {
        Class var2 = var1.getRawType();
        if (this.isContainerType(var2) && var1 instanceof AnnotatedMember) {
            AnnotatedMember var3 = (AnnotatedMember)var1;
            JavaType var4 = this.getTypeFactory().constructType(var3.getGenericType(), var3.getDeclaringClass());
            Class var5 = var4.getContentType().getRawClass();
            XmlAdapter var6 = this.findAdapter(var3, true, var2);
            if (var6 != null && this.adapterTypeMatches(var6, var5)) {
                return var6;
            }
        }

        return null;
    }

    @Override
    public Boolean hasRequiredMarker(AnnotatedMember var1) {
        XmlElement var2 = (XmlElement)var1.getAnnotation(XmlElement.class);
        return var2 == null ? null : var2.required();
    }
}

