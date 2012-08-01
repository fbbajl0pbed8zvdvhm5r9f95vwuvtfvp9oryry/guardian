package paulscode.sound.codecs;

import java.io.InputStream;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class CodecMus__MusInputStream extends InputStream {
    private int hash;
    private InputStream inputStream;
    byte[] buffer;

    public CodecMus__MusInputStream(CodecMus var1, URL var2, InputStream var3) {
        this.f_55252435 = var1;
        this.buffer = new byte[1];
        this.inputStream = var3;
        String var4 = var2.getPath();
        var4 = var4.substring(var4.lastIndexOf("/") + 1);
        this.hash = var4.hashCode();
    }

    @Override
    public int read() {
        int var1 = this.read(this.buffer, 0, 1);
        return var1 < 0 ? var1 : this.buffer[0];
    }

    @Override
    public int read(byte[] var1, int var2, int var3) {
        var3 = this.inputStream.read(var1, var2, var3);

        for (int var4 = 0; var4 < var3; var4++) {
            byte var5 = var1[var2 + var4] = (byte)(var1[var2 + var4] ^ this.hash >> 8);
            this.hash = this.hash * 498729871 + 85731 * var5;
        }

        return var3;
    }
}

