package net.minecraft.server.rcon;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public class DataStreamHelper {
    private ByteArrayOutputStream byteArrayOutputStream;
    private DataOutputStream dataOutputStream;

    public DataStreamHelper(int var1) {
        this.byteArrayOutputStream = new ByteArrayOutputStream(var1);
        this.dataOutputStream = new DataOutputStream(this.byteArrayOutputStream);
    }

    public void write(byte[] var1) {
        this.dataOutputStream.write(var1, 0, var1.length);
    }

    public void writeBytes(String var1) {
        this.dataOutputStream.writeBytes(var1);
        this.dataOutputStream.write(0);
    }

    public void write(int var1) {
        this.dataOutputStream.write(var1);
    }

    public void writeShort(short var1) {
        this.dataOutputStream.writeShort(Short.reverseBytes(var1));
    }

    public byte[] bytes() {
        return this.byteArrayOutputStream.toByteArray();
    }

    public void reset() {
        this.byteArrayOutputStream.reset();
    }
}

