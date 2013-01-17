package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class NopAnnotationIntrospector$1 extends NopAnnotationIntrospector {
    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }
}

