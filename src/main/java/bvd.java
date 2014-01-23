import java.io.BufferedInputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public class bvd {
    private final bve a;
    private final String b;
    private int c;
    private int d = 0;

    private bvd(bve var1, int var2, String var3) {
        this.a = var1;
        this.c = var2;
        this.b = var3;
    }

    public void a(bva var1) {
        this.d++;
        cbj.b(var1.h(), this.c);
    }

    public void b(bva var1) {
        this.d--;
        if (this.d <= 0) {
            cbj.a(this.c);
            this.a.d().remove(this.b);
        }
    }

    public String a() {
        return this.b;
    }

    public static bvd a(bwq var0, bve var1, String var2) {
        bvd var3 = (bvd)var1.d().get(var2);
        if (var3 == null) {
            bwp var4 = new bwp("shaders/program/" + var2 + var1.b());
            BufferedInputStream var5 = new BufferedInputStream(var0.a(var4).b());
            byte[] var6 = IOUtils.toByteArray(var5);
            ByteBuffer var7 = BufferUtils.createByteBuffer(var6.length);
            var7.put(var6);
            ((Buffer)var7).position(0);
            int var8 = cbj.b(var1.c());
            cbj.a(var8, var7);
            cbj.c(var8);
            if (cbj.c(var8, cbj.p) == 0) {
                String var9 = StringUtils.trim(cbj.d(var8, 32768));
                lv var10 = new lv("Couldn't compile " + var1.a() + " program: " + var9);
                var10.b(var4.a());
                throw var10;
            }

            var3 = new bvd(var1, var8, var2);
            var1.d().put(var2, var3);
        }

        return var3;
    }
}

