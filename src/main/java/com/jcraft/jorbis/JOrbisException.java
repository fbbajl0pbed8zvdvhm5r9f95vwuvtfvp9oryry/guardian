package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JOrbisException extends Exception {
    private static final long serialVersionUID = 1L;

    public JOrbisException() {
    }

    public JOrbisException(String var1) {
        super("JOrbis: " + var1);
    }
}

