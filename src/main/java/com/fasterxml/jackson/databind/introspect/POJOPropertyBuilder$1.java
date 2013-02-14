package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class POJOPropertyBuilder$1 implements POJOPropertyBuilder$WithMember<Class<?>[]> {
    POJOPropertyBuilder$1(POJOPropertyBuilder var1) {
        this.this$0 = var1;
    }

    public Class<?>[] withMember(AnnotatedMember var1) {
        return this.this$0._annotationIntrospector.findViews(var1);
    }
}

