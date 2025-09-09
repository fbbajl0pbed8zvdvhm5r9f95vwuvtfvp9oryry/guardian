package net.minecraft;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.MappableRingBuffer;

@Environment(EnvType.CLIENT)
public class class_11977$class_12051 implements AutoCloseable {
    @Nullable
    private MappableRingBuffer field_62991;

    public void method_74835(ByteBuffer byteBuffer) {
        if (this.field_62991 == null || this.field_62991.size() < byteBuffer.remaining()) {
            if (this.field_62991 != null) {
                this.field_62991.close();
            }

            this.field_62991 = new MappableRingBuffer(() -> "Particle Vertices", 34, byteBuffer.remaining());
        }

        try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.field_62991.getBlocking().slice(), false, true)) {
            mappedView.data().put(byteBuffer);
        }
    }

    public GpuBuffer method_74834() {
        if (this.field_62991 == null) {
            throw new IllegalStateException("Can't get buffer before it's made");
        } else {
            return this.field_62991.getBlocking();
        }
    }

    void method_74836() {
        if (this.field_62991 != null) {
            this.field_62991.rotate();
        }
    }

    @Override
    public void close() {
        if (this.field_62991 != null) {
            this.field_62991.close();
        }
    }
}

