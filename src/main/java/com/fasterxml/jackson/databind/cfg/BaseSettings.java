package com.fasterxml.jackson.databind.cfg;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$Pair;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import java.text.DateFormat;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BaseSettings {
    protected final ClassIntrospector _classIntrospector;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected final VisibilityChecker<?> _visibilityChecker;
    protected final PropertyNamingStrategy _propertyNamingStrategy;
    protected final TypeFactory _typeFactory;
    protected final TypeResolverBuilder<?> _typeResolverBuilder;
    protected final DateFormat _dateFormat;
    protected final HandlerInstantiator _handlerInstantiator;
    protected final Locale _locale;
    protected final TimeZone _timeZone;

    public BaseSettings(
        ClassIntrospector var1,
        AnnotationIntrospector var2,
        VisibilityChecker<?> var3,
        PropertyNamingStrategy var4,
        TypeFactory var5,
        TypeResolverBuilder<?> var6,
        DateFormat var7,
        HandlerInstantiator var8,
        Locale var9,
        TimeZone var10
    ) {
        this._classIntrospector = var1;
        this._annotationIntrospector = var2;
        this._visibilityChecker = var3;
        this._propertyNamingStrategy = var4;
        this._typeFactory = var5;
        this._typeResolverBuilder = var6;
        this._dateFormat = var7;
        this._handlerInstantiator = var8;
        this._locale = var9;
        this._timeZone = var10;
    }

    public BaseSettings withClassIntrospector(ClassIntrospector var1) {
        return new BaseSettings(
            var1,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withAnnotationIntrospector(AnnotationIntrospector var1) {
        return new BaseSettings(
            this._classIntrospector,
            var1,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withInsertedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this.withAnnotationIntrospector(AnnotationIntrospector$Pair.create(var1, this._annotationIntrospector));
    }

    public BaseSettings withAppendedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this.withAnnotationIntrospector(AnnotationIntrospector$Pair.create(this._annotationIntrospector, var1));
    }

    public BaseSettings withVisibilityChecker(VisibilityChecker<?> var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            var1,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withVisibility(PropertyAccessor var1, JsonAutoDetect$Visibility var2) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker.withVisibility(var1, var2),
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withPropertyNamingStrategy(PropertyNamingStrategy var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            var1,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withTypeFactory(TypeFactory var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            var1,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withTypeResolverBuilder(TypeResolverBuilder<?> var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            var1,
            this._dateFormat,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withDateFormat(DateFormat var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            var1,
            this._handlerInstantiator,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings withHandlerInstantiator(HandlerInstantiator var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            var1,
            this._locale,
            this._timeZone
        );
    }

    public BaseSettings with(Locale var1) {
        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            this._dateFormat,
            this._handlerInstantiator,
            var1,
            this._timeZone
        );
    }

    public BaseSettings with(TimeZone var1) {
        if (var1 == null) {
            throw new IllegalArgumentException();
        }

        DateFormat var2 = this._dateFormat;
        if (var2 instanceof StdDateFormat) {
            var2 = ((StdDateFormat)var2).withTimeZone(var1);
        } else {
            var2 = (DateFormat)var2.clone();
            var2.setTimeZone(var1);
        }

        return new BaseSettings(
            this._classIntrospector,
            this._annotationIntrospector,
            this._visibilityChecker,
            this._propertyNamingStrategy,
            this._typeFactory,
            this._typeResolverBuilder,
            var2,
            this._handlerInstantiator,
            this._locale,
            var1
        );
    }

    public ClassIntrospector getClassIntrospector() {
        return this._classIntrospector;
    }

    public AnnotationIntrospector getAnnotationIntrospector() {
        return this._annotationIntrospector;
    }

    public VisibilityChecker<?> getVisibilityChecker() {
        return this._visibilityChecker;
    }

    public PropertyNamingStrategy getPropertyNamingStrategy() {
        return this._propertyNamingStrategy;
    }

    public TypeFactory getTypeFactory() {
        return this._typeFactory;
    }

    public TypeResolverBuilder<?> getTypeResolverBuilder() {
        return this._typeResolverBuilder;
    }

    public DateFormat getDateFormat() {
        return this._dateFormat;
    }

    public HandlerInstantiator getHandlerInstantiator() {
        return this._handlerInstantiator;
    }

    public Locale getLocale() {
        return this._locale;
    }

    public TimeZone getTimeZone() {
        return this._timeZone;
    }
}

