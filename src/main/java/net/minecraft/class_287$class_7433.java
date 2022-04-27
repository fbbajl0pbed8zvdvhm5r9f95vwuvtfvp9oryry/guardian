package net.minecraft;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;

@Environment(EnvType.CLIENT)
public class class_287$class_7433 {
    private final int field_39064;
    private final BufferBuilder.DrawArrayParameters field_39065;
    private boolean field_39066;

    class_287$class_7433(BufferBuilder bufferBuilder, int i, BufferBuilder.DrawArrayParameters drawArrayParameters) {
        this.field_39063 = bufferBuilder;
        this.field_39064 = i;
        this.field_39065 = drawArrayParameters;
    }

    public ByteBuffer method_43581() {
        int i = this.field_39064 + this.field_39065.getVertexBufferPosition();
        int j = this.field_39064 + this.field_39065.getVertexBufferLimit();
        return this.field_39063.method_43576(i, j);
    }

    public ByteBuffer method_43582() {
        int i = this.field_39064 + this.field_39065.getIndexBufferPosition();
        int j = this.field_39064 + this.field_39065.getIndexBufferLimit();
        return this.field_39063.method_43576(i, j);
    }

    public BufferBuilder.DrawArrayParameters method_43583() {
        return this.field_39065;
    }

    public boolean method_43584() {
        return this.field_39065.vertexCount == 0;
    }

    public void method_43585() {
        if (this.field_39066) {
            throw new IllegalStateException("Buffer has already been released!");
        }

        this.field_39063.method_43580();
        this.field_39066 = true;
    }
}

