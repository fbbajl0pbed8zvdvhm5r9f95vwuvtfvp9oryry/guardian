package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdSubtypeResolver extends SubtypeResolver {
    protected LinkedHashSet<NamedType> _registeredSubtypes;

    @Override
    public void registerSubtypes(NamedType... var1) {
        if (this._registeredSubtypes == null) {
            this._registeredSubtypes = new LinkedHashSet<>();
        }

        for (NamedType var5 : var1) {
            this._registeredSubtypes.add(var5);
        }
    }

    @Override
    public void registerSubtypes(Class<?>... var1) {
        NamedType[] var2 = new NamedType[var1.length];
        int var3 = 0;

        for (int var4 = var1.length; var3 < var4; var3++) {
            var2[var3] = new NamedType(var1[var3]);
        }

        this.registerSubtypes(var2);
    }

    @Override
    public Collection<NamedType> collectAndResolveSubtypes(AnnotatedMember var1, MapperConfig<?> var2, AnnotationIntrospector var3) {
        HashMap var4 = new HashMap();
        if (this._registeredSubtypes != null) {
            Class var5 = var1.getRawType();

            for (NamedType var7 : this._registeredSubtypes) {
                if (var5.isAssignableFrom(var7.getType())) {
                    AnnotatedClass var8 = AnnotatedClass.constructWithoutSuperTypes(var7.getType(), var3, var2);
                    this._collectAndResolve(var8, var7, var2, var3, var4);
                }
            }
        }

        List var9 = var3.findSubtypes(var1);
        if (var9 != null) {
            for (NamedType var12 : var9) {
                AnnotatedClass var14 = AnnotatedClass.constructWithoutSuperTypes(var12.getType(), var3, var2);
                this._collectAndResolve(var14, var12, var2, var3, var4);
            }
        }

        NamedType var11 = new NamedType(var1.getRawType(), null);
        AnnotatedClass var13 = AnnotatedClass.constructWithoutSuperTypes(var1.getRawType(), var3, var2);
        this._collectAndResolve(var13, var11, var2, var3, var4);
        return new ArrayList<>(var4.values());
    }

    @Override
    public Collection<NamedType> collectAndResolveSubtypes(AnnotatedClass var1, MapperConfig<?> var2, AnnotationIntrospector var3) {
        HashMap var4 = new HashMap();
        if (this._registeredSubtypes != null) {
            Class var5 = var1.getRawType();

            for (NamedType var7 : this._registeredSubtypes) {
                if (var5.isAssignableFrom(var7.getType())) {
                    AnnotatedClass var8 = AnnotatedClass.constructWithoutSuperTypes(var7.getType(), var3, var2);
                    this._collectAndResolve(var8, var7, var2, var3, var4);
                }
            }
        }

        NamedType var9 = new NamedType(var1.getRawType(), null);
        this._collectAndResolve(var1, var9, var2, var3, var4);
        return new ArrayList<>(var4.values());
    }

    protected void _collectAndResolve(
        AnnotatedClass var1, NamedType var2, MapperConfig<?> var3, AnnotationIntrospector var4, HashMap<NamedType, NamedType> var5
    ) {
        if (!var2.hasName()) {
            String var6 = var4.findTypeName(var1);
            if (var6 != null) {
                var2 = new NamedType(var2.getType(), var6);
            }
        }

        if (var5.containsKey(var2)) {
            if (var2.hasName()) {
                NamedType var11 = (NamedType)var5.get(var2);
                if (!var11.hasName()) {
                    var5.put(var2, var2);
                }
            }
        } else {
            var5.put(var2, var2);
            List var10 = var4.findSubtypes(var1);
            if (var10 != null && !var10.isEmpty()) {
                for (NamedType var8 : var10) {
                    AnnotatedClass var9 = AnnotatedClass.constructWithoutSuperTypes(var8.getType(), var4, var3);
                    if (!var8.hasName()) {
                        var8 = new NamedType(var8.getType(), var4.findTypeName(var9));
                    }

                    this._collectAndResolve(var9, var8, var3, var4, var5);
                }
            }
        }
    }
}

