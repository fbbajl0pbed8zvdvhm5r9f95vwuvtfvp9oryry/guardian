package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.util.VersionUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreVersion extends VersionUtil {
    public static final CoreVersion instance = new CoreVersion();
}

