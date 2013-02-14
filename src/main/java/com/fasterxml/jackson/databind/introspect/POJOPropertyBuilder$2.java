package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class POJOPropertyBuilder$2 implements POJOPropertyBuilder$WithMember<AnnotationIntrospector$ReferenceProperty> {
    POJOPropertyBuilder$2(POJOPropertyBuilder var1) {
        this.this$0 = var1;
    }

    public AnnotationIntrospector$ReferenceProperty withMember(AnnotatedMember var1) {
        return this.this$0._annotationIntrospector.findReferenceType(var1);
    }
}

