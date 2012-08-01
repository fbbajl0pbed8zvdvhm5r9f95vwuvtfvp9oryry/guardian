package net.minecraft.world.chunk;

import java.io.ByteArrayOutputStream;

class class_1203 extends ByteArrayOutputStream {
    private int field_4776;
    private int field_4777;

    public class_1203(RegionFileFormat var1, int var2, int var3) {
        super(8096);
        this.field_4775 = var1;
        this.field_4776 = var2;
        this.field_4777 = var3;
    }

    @Override
    public void close() {
        this.field_4775.writeChunk(this.field_4776, this.field_4777, this.buf, this.count);
    }
}

