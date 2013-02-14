package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanProperty$Std implements BeanProperty {
    protected final String _name;
    protected final JavaType _type;
    protected final AnnotatedMember _member;
    protected final Annotations _contextAnnotations;

    public BeanProperty$Std(String var1, JavaType var2, Annotations var3, AnnotatedMember var4) {
        this._name = var1;
        this._type = var2;
        this._member = var4;
        this._contextAnnotations = var3;
    }

    public BeanProperty$Std withType(JavaType var1) {
        return new BeanProperty$Std(this._name, var1, this._contextAnnotations, this._member);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._member == null ? null : this._member.getAnnotation(var1);
    }

    @Override
    public <A extends Annotation> A getContextAnnotation(Class<A> var1) {
        return this._contextAnnotations == null ? null : this._contextAnnotations.get(var1);
    }

    @Override
    public String getName() {
        return this._name;
    }

    @Override
    public JavaType getType() {
        return this._type;
    }

    @Override
    public AnnotatedMember getMember() {
        return this._member;
    }
}

