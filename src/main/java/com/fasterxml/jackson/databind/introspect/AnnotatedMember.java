package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.util.ClassUtil;
import java.lang.annotation.Annotation;
import java.lang.reflect.Member;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AnnotatedMember extends Annotated {
    protected final AnnotationMap _annotations;

    protected AnnotatedMember(AnnotationMap var1) {
        this._annotations = var1;
    }

    public abstract Class<?> getDeclaringClass();

    public abstract Member getMember();

    @Override
    protected AnnotationMap getAllAnnotations() {
        return this._annotations;
    }

    public final void addOrOverride(Annotation var1) {
        this._annotations.add(var1);
    }

    public final void addIfNotPresent(Annotation var1) {
        this._annotations.addIfNotPresent(var1);
    }

    public final void fixAccess() {
        ClassUtil.checkAndFixAccess(this.getMember());
    }

    public abstract void setValue(Object object, Object object2);

    public abstract Object getValue(Object object);
}

