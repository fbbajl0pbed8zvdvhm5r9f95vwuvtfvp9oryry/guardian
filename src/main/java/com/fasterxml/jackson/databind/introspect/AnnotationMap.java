package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotationMap implements Annotations {
    protected HashMap<Class<? extends Annotation>, Annotation> _annotations;

    public AnnotationMap() {
    }

    private AnnotationMap(HashMap<Class<? extends Annotation>, Annotation> var1) {
        this._annotations = var1;
    }

    @Override
    public <A extends Annotation> A get(Class<A> var1) {
        return (A)(this._annotations == null ? null : this._annotations.get(var1));
    }

    public static AnnotationMap merge(AnnotationMap var0, AnnotationMap var1) {
        if (var0 == null || var0._annotations == null || var0._annotations.isEmpty()) {
            return var1;
        }

        if (var1 != null && var1._annotations != null && !var1._annotations.isEmpty()) {
            HashMap var2 = new HashMap();

            for (Annotation var4 : var1._annotations.values()) {
                var2.put(var4.annotationType(), var4);
            }

            for (Annotation var6 : var0._annotations.values()) {
                var2.put(var6.annotationType(), var6);
            }

            return new AnnotationMap(var2);
        } else {
            return var0;
        }
    }

    @Override
    public int size() {
        return this._annotations == null ? 0 : this._annotations.size();
    }

    public void addIfNotPresent(Annotation var1) {
        if (this._annotations == null || !this._annotations.containsKey(var1.annotationType())) {
            this._add(var1);
        }
    }

    public void add(Annotation var1) {
        this._add(var1);
    }

    @Override
    public String toString() {
        return this._annotations == null ? "[null]" : this._annotations.toString();
    }

    protected final void _add(Annotation var1) {
        if (this._annotations == null) {
            this._annotations = new HashMap<>();
        }

        this._annotations.put(var1.annotationType(), var1);
    }
}

