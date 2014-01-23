import com.google.common.collect.Lists;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class is extends gf {
    private String a = "";
    private String b = "";
    private String c = "";
    private String d = "";
    private Collection e = Lists.newArrayList();
    private int f;
    private int g;

    public is() {
    }

    public is(bbi var1, int var2) {
        this.a = var1.b();
        this.f = var2;
        if (var2 == 0 || var2 == 2) {
            this.b = var1.c();
            this.c = var1.e();
            this.d = var1.f();
            this.g = var1.i();
        }

        if (var2 == 0) {
            this.e.addAll(var1.d());
        }
    }

    public is(bbi var1, Collection var2, int var3) {
        if (var3 != 3 && var3 != 4) {
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        }

        if (var2 != null && !var2.isEmpty()) {
            this.f = var3;
            this.a = var1.b();
            this.e.addAll(var2);
        } else {
            throw new IllegalArgumentException("Players cannot be null/empty");
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(16);
        this.f = var1.readByte();
        if (this.f == 0 || this.f == 2) {
            this.b = var1.c(32);
            this.c = var1.c(16);
            this.d = var1.c(16);
            this.g = var1.readByte();
        }

        if (this.f == 0 || this.f == 3 || this.f == 4) {
            int var2 = var1.b();

            for (int var3 = 0; var3 < var2; var3++) {
                this.e.add(var1.c(16));
            }
        }
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeByte(this.f);
        if (this.f == 0 || this.f == 2) {
            var1.a(this.b);
            var1.a(this.c);
            var1.a(this.d);
            var1.writeByte(this.g);
        }

        if (this.f == 0 || this.f == 3 || this.f == 4) {
            var1.b(this.e.size());

            for (String var3 : this.e) {
                var1.a(var3);
            }
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public String d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public String e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public String f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public Collection g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public int h() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public int i() {
        return this.g;
    }
}

