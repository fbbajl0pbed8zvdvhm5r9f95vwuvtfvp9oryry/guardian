package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import com.fasterxml.jackson.databind.util.Named;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BeanPropertyDefinition implements Named {
    public abstract BeanPropertyDefinition withName(String string);

    @Override
    public abstract String getName();

    public abstract String getInternalName();

    public abstract boolean isExplicitlyIncluded();

    public boolean couldDeserialize() {
        return this.getMutator() != null;
    }

    public boolean couldSerialize() {
        return this.getAccessor() != null;
    }

    public abstract boolean hasGetter();

    public abstract boolean hasSetter();

    public abstract boolean hasField();

    public abstract boolean hasConstructorParameter();

    public abstract AnnotatedMethod getGetter();

    public abstract AnnotatedMethod getSetter();

    public abstract AnnotatedField getField();

    public abstract AnnotatedParameter getConstructorParameter();

    public abstract AnnotatedMember getAccessor();

    public abstract AnnotatedMember getMutator();

    public Class<?>[] findViews() {
        return null;
    }

    public AnnotationIntrospector$ReferenceProperty findReferenceType() {
        return null;
    }

    public boolean isTypeId() {
        return false;
    }

    public ObjectIdInfo findObjectIdInfo() {
        return null;
    }

    public boolean isRequired() {
        return false;
    }
}

