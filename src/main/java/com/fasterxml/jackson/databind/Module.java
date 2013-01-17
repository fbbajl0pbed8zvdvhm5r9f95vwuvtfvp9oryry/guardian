package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Module implements Versioned {
    public abstract String getModuleName();

    @Override
    public abstract Version version();

    public abstract void setupModule(Module$SetupContext setupContext);
}

