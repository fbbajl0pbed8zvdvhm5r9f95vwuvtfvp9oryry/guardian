import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class aij {
    private final aim a;
    private long b;
    private pu c = new pu();
    private List d = Lists.newArrayList();

    public aij(aim var1) {
        this.a = var1;
    }

    public aik a(int var1, int var2) {
        var1 >>= 4;
        var2 >>= 4;
        long var3 = var1 & 4294967295L | (var2 & 4294967295L) << 32;
        aik var5 = (aik)this.c.a(var3);
        if (var5 == null) {
            var5 = new aik(this, var1, var2);
            this.c.a(var3, var5);
            this.d.add(var5);
        }

        var5.e = MinecraftServer.aq();
        return var5;
    }

    public aif a(int var1, int var2, aif var3) {
        aif var4 = this.a(var1, var2).a(var1, var2);
        return var4 == null ? var3 : var4;
    }

    public void a() {
        long var1 = MinecraftServer.aq();
        long var3 = var1 - this.b;
        if (var3 > 7500L || var3 < 0L) {
            this.b = var1;

            for (int var5 = 0; var5 < this.d.size(); var5++) {
                aik var6 = (aik)this.d.get(var5);
                long var7 = var1 - var6.e;
                if (var7 > 30000L || var7 < 0L) {
                    this.d.remove(var5--);
                    long var9 = var6.c & 4294967295L | (var6.d & 4294967295L) << 32;
                    this.c.d(var9);
                }
            }
        }
    }

    public aif[] c(int var1, int var2) {
        return this.a(var1, var2).b;
    }
}

