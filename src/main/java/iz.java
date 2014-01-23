import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class iz extends gf {
    private int a;
    private final List b = Lists.newArrayList();

    public iz() {
    }

    public iz(int var1, Collection var2) {
        this.a = var1;

        for (te var4 : var2) {
            this.b.add(new ja(this, var4.a().a(), var4.b(), var4.c()));
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            String var4 = var1.c(64);
            double var5 = var1.readDouble();
            ArrayList var7 = Lists.newArrayList();
            int var8 = var1.b();

            for (int var9 = 0; var9 < var8; var9++) {
                UUID var10 = var1.c();
                var7.add(new tf(var10, "Unknown synced attribute modifier", var1.readDouble(), var1.readByte()));
            }

            this.b.add(new ja(this, var4, var5, var7));
        }
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeInt(this.b.size());

        for (ja var3 : this.b) {
            var1.a(var3.a());
            var1.writeDouble(var3.b());
            var1.b(var3.c().size());

            for (tf var5 : var3.c()) {
                var1.a(var5.a());
                var1.writeDouble(var5.d());
                var1.writeByte(var5.c());
            }
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public List d() {
        return this.b;
    }
}

