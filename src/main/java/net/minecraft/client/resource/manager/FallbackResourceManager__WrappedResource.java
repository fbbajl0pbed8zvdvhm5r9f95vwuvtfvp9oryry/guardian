package net.minecraft.client.resource.manager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
class FallbackResourceManager__WrappedResource extends InputStream {
    private final InputStream resource;
    private final String resourceLeakWarning;
    private boolean closed = false;

    public FallbackResourceManager__WrappedResource(InputStream var1, Identifier var2, String var3) {
        this.resource = var1;
        ByteArrayOutputStream var4 = new ByteArrayOutputStream();
        new Exception().printStackTrace(new PrintStream(var4));
        this.resourceLeakWarning = "Leaked resource: '" + var2 + "' loaded from pack: '" + var3 + "'\n" + var4.toString();
    }

    @Override
    public void close() {
        this.resource.close();
        this.closed = true;
    }

    @Override
    protected void finalize() {
        if (!this.closed) {
            FallbackResourceManager.m_87781610().warn(this.resourceLeakWarning);
        }

        super.finalize();
    }

    @Override
    public int read() {
        return this.resource.read();
    }
}

