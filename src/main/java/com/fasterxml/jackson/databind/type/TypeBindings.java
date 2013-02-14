package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TypeBindings {
    private static final JavaType[] NO_TYPES = new JavaType[0];
    public static final JavaType UNBOUND = new SimpleType(Object.class);
    protected final TypeFactory _typeFactory;
    protected final JavaType _contextType;
    protected final Class<?> _contextClass;
    protected Map<String, JavaType> _bindings;
    protected HashSet<String> _placeholders;
    private final TypeBindings _parentBindings;

    public TypeBindings(TypeFactory var1, Class<?> var2) {
        this(var1, null, var2, null);
    }

    public TypeBindings(TypeFactory var1, JavaType var2) {
        this(var1, null, var2.getRawClass(), var2);
    }

    public TypeBindings childInstance() {
        return new TypeBindings(this._typeFactory, this, this._contextClass, this._contextType);
    }

    private TypeBindings(TypeFactory var1, TypeBindings var2, Class<?> var3, JavaType var4) {
        this._typeFactory = var1;
        this._parentBindings = var2;
        this._contextClass = var3;
        this._contextType = var4;
    }

    public JavaType resolveType(Class<?> var1) {
        return this._typeFactory._constructType(var1, this);
    }

    public JavaType resolveType(Type var1) {
        return this._typeFactory._constructType(var1, this);
    }

    public int getBindingCount() {
        if (this._bindings == null) {
            this._resolve();
        }

        return this._bindings.size();
    }

    public JavaType findType(String var1) {
        if (this._bindings == null) {
            this._resolve();
        }

        JavaType var2 = this._bindings.get(var1);
        if (var2 != null) {
            return var2;
        }

        if (this._placeholders != null && this._placeholders.contains(var1)) {
            return UNBOUND;
        }

        if (this._parentBindings != null) {
            return this._parentBindings.findType(var1);
        }

        if (this._contextClass != null) {
            Class var3 = this._contextClass.getEnclosingClass();
            if (var3 != null && !Modifier.isStatic(this._contextClass.getModifiers())) {
                return UNBOUND;
            }
        }

        String var4;
        if (this._contextClass != null) {
            var4 = this._contextClass.getName();
        } else if (this._contextType != null) {
            var4 = this._contextType.toString();
        } else {
            var4 = "UNKNOWN";
        }

        throw new IllegalArgumentException("Type variable '" + var1 + "' can not be resolved (with context of class " + var4 + ")");
    }

    public void addBinding(String var1, JavaType var2) {
        if (this._bindings == null || this._bindings.size() == 0) {
            this._bindings = new LinkedHashMap<>();
        }

        this._bindings.put(var1, var2);
    }

    public JavaType[] typesAsArray() {
        if (this._bindings == null) {
            this._resolve();
        }

        return this._bindings.size() == 0 ? NO_TYPES : this._bindings.values().toArray(new JavaType[this._bindings.size()]);
    }

    protected void _resolve() {
        this._resolveBindings(this._contextClass);
        if (this._contextType != null) {
            int var1 = this._contextType.containedTypeCount();
            if (var1 > 0) {
                for (int var2 = 0; var2 < var1; var2++) {
                    String var3 = this._contextType.containedTypeName(var2);
                    JavaType var4 = this._contextType.containedType(var2);
                    this.addBinding(var3, var4);
                }
            }
        }

        if (this._bindings == null) {
            this._bindings = Collections.emptyMap();
        }
    }

    public void _addPlaceholder(String var1) {
        if (this._placeholders == null) {
            this._placeholders = new HashSet<>();
        }

        this._placeholders.add(var1);
    }

    protected void _resolveBindings(Type var1) {
        if (var1 != null) {
            Class var2;
            if (var1 instanceof ParameterizedType) {
                ParameterizedType var3 = (ParameterizedType)var1;
                Type[] var4 = var3.getActualTypeArguments();
                if (var4 != null && var4.length > 0) {
                    Class var5 = (Class)var3.getRawType();
                    TypeVariable[] var6 = var5.getTypeParameters();
                    if (var6.length != var4.length) {
                        throw new IllegalArgumentException(
                            "Strange parametrized type (in class "
                                + var5.getName()
                                + "): number of type arguments != number of type parameters ("
                                + var4.length
                                + " vs "
                                + var6.length
                                + ")"
                        );
                    }

                    int var7 = 0;

                    for (int var8 = var4.length; var7 < var8; var7++) {
                        TypeVariable var9 = var6[var7];
                        String var10 = var9.getName();
                        if (this._bindings == null) {
                            this._bindings = new LinkedHashMap<>();
                        } else if (this._bindings.containsKey(var10)) {
                            continue;
                        }

                        this._addPlaceholder(var10);
                        this._bindings.put(var10, this._typeFactory._constructType(var4[var7], this));
                    }
                }

                var2 = (Class)var3.getRawType();
            } else {
                if (!(var1 instanceof Class)) {
                    return;
                }

                var2 = (Class)var1;
                this._resolveBindings(var2.getDeclaringClass());
                TypeVariable[] var11 = var2.getTypeParameters();
                if (var11 != null && var11.length > 0) {
                    JavaType[] var13 = null;
                    if (this._contextType != null && var2.isAssignableFrom(this._contextType.getRawClass())) {
                        var13 = this._typeFactory.findTypeParameters(this._contextType, var2);
                    }

                    for (int var15 = 0; var15 < var11.length; var15++) {
                        TypeVariable var17 = var11[var15];
                        String var19 = var17.getName();
                        Type var20 = var17.getBounds()[0];
                        if (var20 != null) {
                            if (this._bindings == null) {
                                this._bindings = new LinkedHashMap<>();
                            } else if (this._bindings.containsKey(var19)) {
                                continue;
                            }

                            this._addPlaceholder(var19);
                            if (var13 != null) {
                                this._bindings.put(var19, var13[var15]);
                            } else {
                                this._bindings.put(var19, this._typeFactory._constructType(var20, this));
                            }
                        }
                    }
                }
            }

            this._resolveBindings(var2.getGenericSuperclass());

            for (Type var18 : var2.getGenericInterfaces()) {
                this._resolveBindings(var18);
            }
        }
    }

    @Override
    public String toString() {
        if (this._bindings == null) {
            this._resolve();
        }

        StringBuilder var1 = new StringBuilder("[TypeBindings for ");
        if (this._contextType != null) {
            var1.append(this._contextType.toString());
        } else {
            var1.append(this._contextClass.getName());
        }

        var1.append(": ").append(this._bindings).append("]");
        return var1.toString();
    }
}

