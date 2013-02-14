package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.LRUMap;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TypeFactory {
    private static final JavaType[] NO_TYPES = new JavaType[0];
    protected static final TypeFactory instance = new TypeFactory();
    protected static final SimpleType CORE_TYPE_STRING = new SimpleType(String.class);
    protected static final SimpleType CORE_TYPE_BOOL = new SimpleType(boolean.class);
    protected static final SimpleType CORE_TYPE_INT = new SimpleType(int.class);
    protected static final SimpleType CORE_TYPE_LONG = new SimpleType(long.class);
    protected final LRUMap<ClassKey, JavaType> _typeCache = new LRUMap<>(16, 100);
    protected HierarchicType _cachedHashMapType;
    protected HierarchicType _cachedArrayListType;
    protected final TypeModifier[] _modifiers;
    protected final TypeParser _parser;

    private TypeFactory() {
        this._parser = new TypeParser(this);
        this._modifiers = null;
    }

    protected TypeFactory(TypeParser var1, TypeModifier[] var2) {
        this._parser = var1;
        this._modifiers = var2;
    }

    public TypeFactory withModifier(TypeModifier var1) {
        return this._modifiers == null
            ? new TypeFactory(this._parser, new TypeModifier[]{var1})
            : new TypeFactory(this._parser, ArrayBuilders.insertInListNoDup(this._modifiers, var1));
    }

    public static TypeFactory defaultInstance() {
        return instance;
    }

    public static JavaType unknownType() {
        return defaultInstance()._unknownType();
    }

    public static Class<?> rawClass(Type var0) {
        return var0 instanceof Class ? (Class)var0 : defaultInstance().constructType(var0).getRawClass();
    }

    public JavaType constructSpecializedType(JavaType var1, Class<?> var2) {
        if (var1 instanceof SimpleType && (var2.isArray() || Map.class.isAssignableFrom(var2) || Collection.class.isAssignableFrom(var2))) {
            if (!var1.getRawClass().isAssignableFrom(var2)) {
                throw new IllegalArgumentException("Class " + var2.getClass().getName() + " not subtype of " + var1);
            }

            JavaType var3 = this._fromClass(var2, new TypeBindings(this, var1.getRawClass()));
            Object var4 = var1.getValueHandler();
            if (var4 != null) {
                var3 = var3.withValueHandler(var4);
            }

            var4 = var1.getTypeHandler();
            if (var4 != null) {
                var3 = var3.withTypeHandler(var4);
            }

            return var3;
        } else {
            return var1.narrowBy(var2);
        }
    }

    public JavaType constructFromCanonical(String var1) {
        return this._parser.parse(var1);
    }

    public JavaType[] findTypeParameters(JavaType var1, Class<?> var2) {
        Class var3 = var1.getRawClass();
        if (var3 != var2) {
            return this.findTypeParameters(var3, var2, new TypeBindings(this, var1));
        }

        int var4 = var1.containedTypeCount();
        if (var4 == 0) {
            return null;
        }

        JavaType[] var5 = new JavaType[var4];

        for (int var6 = 0; var6 < var4; var6++) {
            var5[var6] = var1.containedType(var6);
        }

        return var5;
    }

    public JavaType[] findTypeParameters(Class<?> var1, Class<?> var2) {
        return this.findTypeParameters(var1, var2, new TypeBindings(this, var1));
    }

    public JavaType[] findTypeParameters(Class<?> var1, Class<?> var2, TypeBindings var3) {
        HierarchicType var4 = this._findSuperTypeChain(var1, var2);
        if (var4 == null) {
            throw new IllegalArgumentException("Class " + var1.getName() + " is not a subtype of " + var2.getName());
        }

        HierarchicType var5 = var4;

        while (var5.getSuperType() != null) {
            var5 = var5.getSuperType();
            Class var6 = var5.getRawClass();
            TypeBindings var7 = new TypeBindings(this, var6);
            if (var5.isGeneric()) {
                ParameterizedType var8 = var5.asGeneric();
                Type[] var9 = var8.getActualTypeArguments();
                TypeVariable[] var10 = var6.getTypeParameters();
                int var11 = var9.length;

                for (int var12 = 0; var12 < var11; var12++) {
                    String var13 = var10[var12].getName();
                    JavaType var14 = instance._constructType(var9[var12], var3);
                    var7.addBinding(var13, var14);
                }
            }

            var3 = var7;
        }

        return !var5.isGeneric() ? null : var3.typesAsArray();
    }

    public JavaType constructType(Type var1) {
        return this._constructType(var1, null);
    }

    public JavaType constructType(Type var1, TypeBindings var2) {
        return this._constructType(var1, var2);
    }

    public JavaType constructType(TypeReference<?> var1) {
        return this._constructType(var1.getType(), null);
    }

    public JavaType constructType(Type var1, Class<?> var2) {
        TypeBindings var3 = var2 == null ? null : new TypeBindings(this, var2);
        return this._constructType(var1, var3);
    }

    public JavaType constructType(Type var1, JavaType var2) {
        TypeBindings var3 = var2 == null ? null : new TypeBindings(this, var2);
        return this._constructType(var1, var3);
    }

    public JavaType _constructType(Type var1, TypeBindings var2) {
        JavaType var3;
        if (var1 instanceof Class) {
            Class var4 = (Class)var1;
            var3 = this._fromClass(var4, var2);
        } else if (var1 instanceof ParameterizedType) {
            var3 = this._fromParamType((ParameterizedType)var1, var2);
        } else if (var1 instanceof GenericArrayType) {
            var3 = this._fromArrayType((GenericArrayType)var1, var2);
        } else if (var1 instanceof TypeVariable) {
            var3 = this._fromVariable((TypeVariable<?>)var1, var2);
        } else {
            if (!(var1 instanceof WildcardType)) {
                throw new IllegalArgumentException("Unrecognized Type: " + (var1 == null ? "[null]" : var1.toString()));
            }

            var3 = this._fromWildcard((WildcardType)var1, var2);
        }

        if (this._modifiers != null && !var3.isContainerType()) {
            for (TypeModifier var7 : this._modifiers) {
                var3 = var7.modifyType(var3, var1, var2, this);
            }
        }

        return var3;
    }

    public ArrayType constructArrayType(Class<?> var1) {
        return ArrayType.construct(this._constructType(var1, null), null, null);
    }

    public ArrayType constructArrayType(JavaType var1) {
        return ArrayType.construct(var1, null, null);
    }

    public CollectionType constructCollectionType(Class<? extends Collection> var1, Class<?> var2) {
        return CollectionType.construct(var1, this.constructType(var2));
    }

    public CollectionType constructCollectionType(Class<? extends Collection> var1, JavaType var2) {
        return CollectionType.construct(var1, var2);
    }

    public CollectionLikeType constructCollectionLikeType(Class<?> var1, Class<?> var2) {
        return CollectionLikeType.construct(var1, this.constructType(var2));
    }

    public CollectionLikeType constructCollectionLikeType(Class<?> var1, JavaType var2) {
        return CollectionLikeType.construct(var1, var2);
    }

    public MapType constructMapType(Class<? extends Map> var1, JavaType var2, JavaType var3) {
        return MapType.construct(var1, var2, var3);
    }

    public MapType constructMapType(Class<? extends Map> var1, Class<?> var2, Class<?> var3) {
        return MapType.construct(var1, this.constructType(var2), this.constructType(var3));
    }

    public MapLikeType constructMapLikeType(Class<?> var1, JavaType var2, JavaType var3) {
        return MapLikeType.construct(var1, var2, var3);
    }

    public MapLikeType constructMapLikeType(Class<?> var1, Class<?> var2, Class<?> var3) {
        return MapType.construct(var1, this.constructType(var2), this.constructType(var3));
    }

    public JavaType constructSimpleType(Class<?> var1, JavaType[] var2) {
        TypeVariable[] var3 = var1.getTypeParameters();
        if (var3.length != var2.length) {
            throw new IllegalArgumentException(
                "Parameter type mismatch for " + var1.getName() + ": expected " + var3.length + " parameters, was given " + var2.length
            );
        }

        String[] var4 = new String[var3.length];
        int var5 = 0;

        for (int var6 = var3.length; var5 < var6; var5++) {
            var4[var5] = var3[var5].getName();
        }

        return new SimpleType(var1, var4, var2, null, null);
    }

    public JavaType uncheckedSimpleType(Class<?> var1) {
        return new SimpleType(var1);
    }

    public JavaType constructParametricType(Class<?> var1, Class<?>... var2) {
        int var3 = var2.length;
        JavaType[] var4 = new JavaType[var3];

        for (int var5 = 0; var5 < var3; var5++) {
            var4[var5] = this._fromClass(var2[var5], null);
        }

        return this.constructParametricType(var1, var4);
    }

    public JavaType constructParametricType(Class<?> var1, JavaType... var2) {
        JavaType var3;
        if (var1.isArray()) {
            if (var2.length != 1) {
                throw new IllegalArgumentException("Need exactly 1 parameter type for arrays (" + var1.getName() + ")");
            }

            var3 = this.constructArrayType(var2[0]);
        } else if (Map.class.isAssignableFrom(var1)) {
            if (var2.length != 2) {
                throw new IllegalArgumentException("Need exactly 2 parameter types for Map types (" + var1.getName() + ")");
            }

            var3 = this.constructMapType(var1, var2[0], var2[1]);
        } else if (Collection.class.isAssignableFrom(var1)) {
            if (var2.length != 1) {
                throw new IllegalArgumentException("Need exactly 1 parameter type for Collection types (" + var1.getName() + ")");
            }

            var3 = this.constructCollectionType(var1, var2[0]);
        } else {
            var3 = this.constructSimpleType(var1, var2);
        }

        return var3;
    }

    public CollectionType constructRawCollectionType(Class<? extends Collection> var1) {
        return CollectionType.construct(var1, unknownType());
    }

    public CollectionLikeType constructRawCollectionLikeType(Class<?> var1) {
        return CollectionLikeType.construct(var1, unknownType());
    }

    public MapType constructRawMapType(Class<? extends Map> var1) {
        return MapType.construct(var1, unknownType(), unknownType());
    }

    public MapLikeType constructRawMapLikeType(Class<?> var1) {
        return MapLikeType.construct(var1, unknownType(), unknownType());
    }

    protected JavaType _fromClass(Class<?> var1, TypeBindings var2) {
        if (var1 == String.class) {
            return CORE_TYPE_STRING;
        }

        if (var1 == boolean.class) {
            return CORE_TYPE_BOOL;
        }

        if (var1 == int.class) {
            return CORE_TYPE_INT;
        }

        if (var1 == long.class) {
            return CORE_TYPE_LONG;
        }

        ClassKey var3 = new ClassKey(var1);
        JavaType var4;
        synchronized (this._typeCache) {
            var4 = this._typeCache.get(var3);
        }

        if (var4 != null) {
            return var4;
        }

        if (var1.isArray()) {
            var4 = ArrayType.construct(this._constructType(var1.getComponentType(), null), null, null);
        } else if (var1.isEnum()) {
            var4 = new SimpleType(var1);
        } else if (Map.class.isAssignableFrom(var1)) {
            var4 = this._mapType(var1);
        } else if (Collection.class.isAssignableFrom(var1)) {
            var4 = this._collectionType(var1);
        } else {
            var4 = new SimpleType(var1);
        }

        synchronized (this._typeCache) {
            this._typeCache.put(var3, var4);
            return var4;
        }
    }

    protected JavaType _fromParameterizedClass(Class<?> var1, List<JavaType> var2) {
        if (var1.isArray()) {
            return ArrayType.construct(this._constructType(var1.getComponentType(), null), null, null);
        }

        if (var1.isEnum()) {
            return new SimpleType(var1);
        }

        if (Map.class.isAssignableFrom(var1)) {
            if (var2.size() > 0) {
                JavaType var5 = (JavaType)var2.get(0);
                JavaType var4 = var2.size() >= 2 ? (JavaType)var2.get(1) : this._unknownType();
                return MapType.construct(var1, var5, var4);
            } else {
                return this._mapType(var1);
            }
        } else {
            if (Collection.class.isAssignableFrom(var1)) {
                return var2.size() >= 1 ? CollectionType.construct(var1, (JavaType)var2.get(0)) : this._collectionType(var1);
            }

            if (var2.size() == 0) {
                return new SimpleType(var1);
            }

            JavaType[] var3 = var2.toArray(new JavaType[var2.size()]);
            return this.constructSimpleType(var1, var3);
        }
    }

    protected JavaType _fromParamType(ParameterizedType var1, TypeBindings var2) {
        Class var3 = (Class)var1.getRawType();
        Type[] var4 = var1.getActualTypeArguments();
        int var5 = var4 == null ? 0 : var4.length;
        JavaType[] var6;
        if (var5 == 0) {
            var6 = NO_TYPES;
        } else {
            var6 = new JavaType[var5];

            for (int var7 = 0; var7 < var5; var7++) {
                var6[var7] = this._constructType(var4[var7], var2);
            }
        }

        if (Map.class.isAssignableFrom(var3)) {
            JavaType var10 = this.constructSimpleType(var3, var6);
            JavaType[] var11 = this.findTypeParameters(var10, Map.class);
            if (var11.length != 2) {
                throw new IllegalArgumentException("Could not find 2 type parameters for Map class " + var3.getName() + " (found " + var11.length + ")");
            } else {
                return MapType.construct(var3, var11[0], var11[1]);
            }
        } else if (Collection.class.isAssignableFrom(var3)) {
            JavaType var9 = this.constructSimpleType(var3, var6);
            JavaType[] var8 = this.findTypeParameters(var9, Collection.class);
            if (var8.length != 1) {
                throw new IllegalArgumentException("Could not find 1 type parameter for Collection class " + var3.getName() + " (found " + var8.length + ")");
            } else {
                return CollectionType.construct(var3, var8[0]);
            }
        } else {
            return var5 == 0 ? new SimpleType(var3) : this.constructSimpleType(var3, var6);
        }
    }

    protected JavaType _fromArrayType(GenericArrayType var1, TypeBindings var2) {
        JavaType var3 = this._constructType(var1.getGenericComponentType(), var2);
        return ArrayType.construct(var3, null, null);
    }

    protected JavaType _fromVariable(TypeVariable<?> var1, TypeBindings var2) {
        if (var2 == null) {
            return this._unknownType();
        }

        String var3 = var1.getName();
        JavaType var4 = var2.findType(var3);
        if (var4 != null) {
            return var4;
        }

        Type[] var5 = var1.getBounds();
        var2._addPlaceholder(var3);
        return this._constructType(var5[0], var2);
    }

    protected JavaType _fromWildcard(WildcardType var1, TypeBindings var2) {
        return this._constructType(var1.getUpperBounds()[0], var2);
    }

    private JavaType _mapType(Class<?> var1) {
        JavaType[] var2 = this.findTypeParameters(var1, Map.class);
        if (var2 == null) {
            return MapType.construct(var1, this._unknownType(), this._unknownType());
        } else if (var2.length != 2) {
            throw new IllegalArgumentException("Strange Map type " + var1.getName() + ": can not determine type parameters");
        } else {
            return MapType.construct(var1, var2[0], var2[1]);
        }
    }

    private JavaType _collectionType(Class<?> var1) {
        JavaType[] var2 = this.findTypeParameters(var1, Collection.class);
        if (var2 == null) {
            return CollectionType.construct(var1, this._unknownType());
        } else if (var2.length != 1) {
            throw new IllegalArgumentException("Strange Collection type " + var1.getName() + ": can not determine type parameters");
        } else {
            return CollectionType.construct(var1, var2[0]);
        }
    }

    protected JavaType _resolveVariableViaSubTypes(HierarchicType var1, String var2, TypeBindings var3) {
        if (var1 != null && var1.isGeneric()) {
            TypeVariable[] var4 = var1.getRawClass().getTypeParameters();
            int var5 = 0;

            for (int var6 = var4.length; var5 < var6; var5++) {
                TypeVariable var7 = var4[var5];
                if (var2.equals(var7.getName())) {
                    Type var8 = var1.asGeneric().getActualTypeArguments()[var5];
                    if (var8 instanceof TypeVariable) {
                        return this._resolveVariableViaSubTypes(var1.getSubType(), ((TypeVariable)var8).getName(), var3);
                    }

                    return this._constructType(var8, var3);
                }
            }
        }

        return this._unknownType();
    }

    protected JavaType _unknownType() {
        return new SimpleType(Object.class);
    }

    protected HierarchicType _findSuperTypeChain(Class<?> var1, Class<?> var2) {
        return var2.isInterface() ? this._findSuperInterfaceChain(var1, var2) : this._findSuperClassChain(var1, var2);
    }

    protected HierarchicType _findSuperClassChain(Type var1, Class<?> var2) {
        HierarchicType var3 = new HierarchicType(var1);
        Class var4 = var3.getRawClass();
        if (var4 == var2) {
            return var3;
        }

        Type var5 = var4.getGenericSuperclass();
        if (var5 != null) {
            HierarchicType var6 = this._findSuperClassChain(var5, var2);
            if (var6 != null) {
                var6.setSubType(var3);
                var3.setSuperType(var6);
                return var3;
            }
        }

        return null;
    }

    protected HierarchicType _findSuperInterfaceChain(Type var1, Class<?> var2) {
        HierarchicType var3 = new HierarchicType(var1);
        Class var4 = var3.getRawClass();
        if (var4 == var2) {
            return new HierarchicType(var1);
        } else if (var4 == HashMap.class && var2 == Map.class) {
            return this._hashMapSuperInterfaceChain(var3);
        } else {
            return var4 == ArrayList.class && var2 == List.class ? this._arrayListSuperInterfaceChain(var3) : this._doFindSuperInterfaceChain(var3, var2);
        }
    }

    protected HierarchicType _doFindSuperInterfaceChain(HierarchicType var1, Class<?> var2) {
        Class var3 = var1.getRawClass();
        Type[] var4 = var3.getGenericInterfaces();
        if (var4 != null) {
            for (Type var8 : var4) {
                HierarchicType var9 = this._findSuperInterfaceChain(var8, var2);
                if (var9 != null) {
                    var9.setSubType(var1);
                    var1.setSuperType(var9);
                    return var1;
                }
            }
        }

        Type var10 = var3.getGenericSuperclass();
        if (var10 != null) {
            HierarchicType var11 = this._findSuperInterfaceChain(var10, var2);
            if (var11 != null) {
                var11.setSubType(var1);
                var1.setSuperType(var11);
                return var1;
            }
        }

        return null;
    }

    protected synchronized HierarchicType _hashMapSuperInterfaceChain(HierarchicType var1) {
        if (this._cachedHashMapType == null) {
            HierarchicType var2 = var1.deepCloneWithoutSubtype();
            this._doFindSuperInterfaceChain(var2, Map.class);
            this._cachedHashMapType = var2.getSuperType();
        }

        HierarchicType var3 = this._cachedHashMapType.deepCloneWithoutSubtype();
        var1.setSuperType(var3);
        var3.setSubType(var1);
        return var1;
    }

    protected synchronized HierarchicType _arrayListSuperInterfaceChain(HierarchicType var1) {
        if (this._cachedArrayListType == null) {
            HierarchicType var2 = var1.deepCloneWithoutSubtype();
            this._doFindSuperInterfaceChain(var2, List.class);
            this._cachedArrayListType = var2.getSuperType();
        }

        HierarchicType var3 = this._cachedArrayListType.deepCloneWithoutSubtype();
        var1.setSuperType(var3);
        var3.setSubType(var1);
        return var1;
    }
}

