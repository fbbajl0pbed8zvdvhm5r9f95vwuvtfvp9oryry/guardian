package net.minecraft.server;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ChainedJsonException extends IOException {
    private final List entries = Lists.newArrayList();
    private final String message;

    public ChainedJsonException(String var1) {
        this.entries.add(new ChainedJsonException__Entry(null));
        this.message = var1;
    }

    public ChainedJsonException(String var1, Throwable var2) {
        super(var2);
        this.entries.add(new ChainedJsonException__Entry(null));
        this.message = var1;
    }

    public void prependJsonKey(String var1) {
        ChainedJsonException__Entry.m_39762036((ChainedJsonException__Entry)this.entries.get(0), var1);
    }

    public void setFileNameAndFlush(String var1) {
        ChainedJsonException__Entry.m_50687675((ChainedJsonException__Entry)this.entries.get(0), var1);
        this.entries.add(0, new ChainedJsonException__Entry(null));
    }

    @Override
    public String getMessage() {
        return "Invalid " + ((ChainedJsonException__Entry)this.entries.get(this.entries.size() - 1)).toString() + ": " + this.message;
    }

    public static ChainedJsonException forException(Exception var0) {
        if (var0 instanceof ChainedJsonException) {
            return (ChainedJsonException)var0;
        }

        String var1 = var0.getMessage();
        if (var0 instanceof FileNotFoundException) {
            var1 = "File not found";
        }

        return new ChainedJsonException(var1, var0);
    }
}

