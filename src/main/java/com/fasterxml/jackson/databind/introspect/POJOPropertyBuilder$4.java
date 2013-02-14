package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class POJOPropertyBuilder$4 implements POJOPropertyBuilder$WithMember<Boolean> {
    POJOPropertyBuilder$4(POJOPropertyBuilder var1) {
        this.this$0 = var1;
    }

    public Boolean withMember(AnnotatedMember var1) {
        return this.this$0._annotationIntrospector.hasRequiredMarker(var1);
    }
}

