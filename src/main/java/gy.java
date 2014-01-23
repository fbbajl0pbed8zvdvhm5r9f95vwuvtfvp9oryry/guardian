import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class gy extends gf {
    private static final Logger a = LogManager.getLogger();
    private ahg b;
    private byte[] c;
    private int d;

    public gy() {
    }

    public gy(int var1, short[] var2, aqz var3) {
        this.b = new ahg(var3.a, var3.b);
        this.d = var1;
        int var4 = 4 * var1;

        try {
            ByteArrayOutputStream var5 = new ByteArrayOutputStream(var4);
            DataOutputStream var6 = new DataOutputStream(var5);

            for (int var7 = 0; var7 < var1; var7++) {
                int var8 = var2[var7] >> 12 & 15;
                int var9 = var2[var7] >> 8 & 15;
                int var10 = var2[var7] & 255;
                var6.writeShort(var2[var7]);
                var6.writeShort((short)((aju.b(var3.a(var8, var10, var9)) & 4095) << 4 | var3.b(var8, var10, var9) & 15));
            }

            this.c = var5.toByteArray();
            if (this.c.length != var4) {
                throw new RuntimeException("Expected length " + var4 + " doesn't match received length " + this.c.length);
            }
        } catch (IOException var11) {
            a.error("Couldn't create bulk block update packet", var11);
            this.c = null;
        }
    }

    @Override
    public void a(fk var1) {
        this.b = new ahg(var1.readInt(), var1.readInt());
        this.d = var1.readShort() & '\uffff';
        int var2 = var1.readInt();
        if (var2 > 0) {
            this.c = new byte[var2];
            var1.readBytes(this.c);
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.b.a);
        var1.writeInt(this.b.b);
        var1.writeShort((short)this.d);
        if (this.c != null) {
            var1.writeInt(this.c.length);
            var1.writeBytes(this.c);
        } else {
            var1.writeInt(0);
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("xc=%d, zc=%d, count=%d", this.b.a, this.b.b, this.d);
    }

    @Environment(EnvType.CLIENT)
    public ahg c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public byte[] d() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.d;
    }
}

