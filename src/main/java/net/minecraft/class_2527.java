package net.minecraft;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.FallbackResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_2527 extends InputStream {
    private final InputStream field_11259;
    private final String field_11260;
    private boolean field_11261 = false;

    public class_2527(InputStream var1, Identifier var2, String var3) {
        this.field_11259 = var1;
        ByteArrayOutputStream var4 = new ByteArrayOutputStream();
        new Exception().printStackTrace(new PrintStream(var4));
        this.field_11260 = "Leaked resource: '" + var2 + "' loaded from pack: '" + var3 + "'\n" + var4.toString();
    }

    @Override
    public void close() {
        this.field_11259.close();
        this.field_11261 = true;
    }

    @Override
    protected void finalize() {
        if (!this.field_11261) {
            FallbackResourceManager.method_10363().warn(this.field_11260);
        }

        super.finalize();
    }

    @Override
    public int read() {
        return this.field_11259.read();
    }
}

