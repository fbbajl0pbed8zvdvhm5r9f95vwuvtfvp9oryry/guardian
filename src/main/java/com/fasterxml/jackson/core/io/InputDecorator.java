package com.fasterxml.jackson.core.io;

import java.io.InputStream;
import java.io.Reader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class InputDecorator {
    public abstract InputStream decorate(IOContext iOContext, InputStream inputStream);

    public abstract InputStream decorate(IOContext iOContext, byte[] bs, int i, int j);

    public abstract Reader decorate(IOContext iOContext, Reader reader);
}

