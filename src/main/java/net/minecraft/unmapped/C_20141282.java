package net.minecraft.unmapped;

import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_20141282 extends ChunkNibbleStorage {
    public C_20141282() {
        super(128);
    }

    public C_20141282(ChunkNibbleStorage chunkNibbleStorage, int i) {
        super(128);
        System.arraycopy(chunkNibbleStorage.getData(), i * 128, this.data, 0, 128);
    }

    @Override
    protected int getId(int i, int j, int k) {
        return k << 4 | i;
    }

    @Override
    public byte[] getData() {
        byte[] bs = new byte[2048];

        for (int i = 0; i < 16; i++) {
            System.arraycopy(this.data, 0, bs, i * 128, 128);
        }

        return bs;
    }
}

