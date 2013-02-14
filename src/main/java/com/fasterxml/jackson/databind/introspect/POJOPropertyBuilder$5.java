package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class POJOPropertyBuilder$5 implements POJOPropertyBuilder$WithMember<ObjectIdInfo> {
    POJOPropertyBuilder$5(POJOPropertyBuilder var1) {
        this.this$0 = var1;
    }

    public ObjectIdInfo withMember(AnnotatedMember var1) {
        return this.this$0._annotationIntrospector.findObjectIdInfo(var1);
    }
}

