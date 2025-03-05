package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GlFenceSync implements AutoCloseable {
    private long handle = GlStateManager._glFenceSync(37143, 0);

    @Override
    public void close() {
        if (this.handle != 0L) {
            GlStateManager._glDeleteSync(this.handle);
            this.handle = 0L;
        }
    }

    public boolean wait(long timeoutNanos) {
        if (this.handle == 0L) {
            return true;
        } else {
            int i = GlStateManager._glClientWaitSync(this.handle, 0, timeoutNanos);
            if (i == GlConst.GL_TIMEOUT_EXPIRED) {
                return false;
            } else if (i == GlConst.GL_WAIT_FAILED) {
                throw new IllegalStateException("Failed to complete gpu fence");
            } else {
                return true;
            }
        }
    }
}

