package com.fasterxml.jackson.module.jaxb;

import com.fasterxml.jackson.core.util.VersionUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ModuleVersion extends VersionUtil {
    public static final ModuleVersion instance = new ModuleVersion();
}

