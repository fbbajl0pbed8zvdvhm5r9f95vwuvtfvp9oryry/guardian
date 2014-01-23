import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class sx extends so {
    public sy e;

    public sx(ahn var1) {
        super(var1);
    }

    public sx(ahn var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4);
        ArrayList var6 = Lists.newArrayList();

        for (sy var10 : sy.values()) {
            this.e = var10;
            this.a(de.b(var5));
            if (this.e()) {
                var6.add(var10);
            }
        }

        if (!var6.isEmpty()) {
            this.e = (sy)var6.get(this.Z.nextInt(var6.size()));
        }

        this.a(de.b(var5));
    }

    @Environment(EnvType.CLIENT)
    public sx(ahn var1, int var2, int var3, int var4, int var5, String var6) {
        this(var1, var2, var3, var4, var5);

        for (sy var10 : sy.values()) {
            if (var10.B.equals(var6)) {
                this.e = var10;
                break;
            }
        }

        this.a(de.b(var5));
    }

    @Override
    public void b(ea var1) {
        var1.a("Motive", this.e.B);
        super.b(var1);
    }

    @Override
    public void a(ea var1) {
        String var2 = var1.j("Motive");

        for (sy var6 : sy.values()) {
            if (var6.B.equals(var2)) {
                this.e = var6;
            }
        }

        if (this.e == null) {
            this.e = sy.a;
        }

        super.a(var1);
    }

    @Override
    public int f() {
        return this.e.C;
    }

    @Override
    public int g() {
        return this.e.D;
    }

    @Override
    public void b(ru var1) {
        if (var1 instanceof zh) {
            zh var2 = (zh)var1;
            if (var2.bE.d) {
                return;
            }
        }

        this.a(new ado(adp.an), 0.0F);
    }
}

