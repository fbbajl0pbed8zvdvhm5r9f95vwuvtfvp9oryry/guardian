package net.minecraft.client.gl;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_2094;

@Environment(EnvType.CLIENT)
public class ShaderParseException extends IOException {
    private final List traces = Lists.newArrayList();
    private final String message;

    public ShaderParseException(String var1) {
        this.traces.add(new class_2094(null));
        this.message = var1;
    }

    public ShaderParseException(String var1, Throwable var2) {
        super(var2);
        this.traces.add(new class_2094(null));
        this.message = var1;
    }

    public void addFaultyElement(String var1) {
        class_2094.method_8100((class_2094)this.traces.get(0), var1);
    }

    public void addFaultyFile(String var1) {
        class_2094.method_8102((class_2094)this.traces.get(0), var1);
        this.traces.add(0, new class_2094(null));
    }

    @Override
    public String getMessage() {
        return "Invalid " + ((class_2094)this.traces.get(this.traces.size() - 1)).toString() + ": " + this.message;
    }

    public static ShaderParseException wrap(Exception var0) {
        if (var0 instanceof ShaderParseException) {
            return (ShaderParseException)var0;
        }

        String var1 = var0.getMessage();
        if (var0 instanceof FileNotFoundException) {
            var1 = "File not found";
        }

        return new ShaderParseException(var1, var0);
    }
}

