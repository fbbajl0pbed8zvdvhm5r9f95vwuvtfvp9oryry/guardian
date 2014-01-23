import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bge implements bds {
    private final String b;
    private final int c;

    public bge(bgc var1, String var2) {
        this.a = var1;
        this.b = bxe.a(var2);
        this.c = bgc.a(var1).l.a(this.b);
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        bgc.a(this.a).l.b(this.b, bgc.a(this.a).n.l / 2 - this.c / 2, var3 + var5 - bgc.a(this.a).l.a - 1, 16777215);
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

