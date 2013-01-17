package com.fasterxml.jackson.module.jaxb.deser;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.activation.DataSource;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class DataHandlerJsonDeserializer$1 implements DataSource {
    DataHandlerJsonDeserializer$1(DataHandlerJsonDeserializer var1, byte[] var2) {
        this.this$0 = var1;
        this.val$value = var2;
    }

    public InputStream getInputStream() {
        return new ByteArrayInputStream(this.val$value);
    }

    public OutputStream getOutputStream() {
        throw new IOException();
    }

    public String getContentType() {
        return "application/octet-stream";
    }

    public String getName() {
        return "json-binary-data";
    }
}

