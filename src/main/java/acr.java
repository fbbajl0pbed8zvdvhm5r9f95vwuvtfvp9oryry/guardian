import com.google.common.collect.Multimap;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class acr extends adm {
    private Set c;
    protected float a = 4.0F;
    private float d;
    protected adn b;

    protected acr(float var1, adn var2, Set var3) {
        this.b = var2;
        this.c = var3;
        this.h = 1;
        this.f(var2.a());
        this.a = var2.b();
        this.d = var1 + var2.c();
        this.a(ace.i);
    }

    @Override
    public float a(ado var1, aju var2) {
        return this.c.contains(var2) ? this.a : 1.0F;
    }

    @Override
    public boolean a(ado var1, sr var2, sr var3) {
        var1.a(2, var3);
        return true;
    }

    @Override
    public boolean a(ado var1, ahn var2, aju var3, cw var4, sr var5) {
        if (var3.e(var2, var4) != 0.0) {
            var1.a(1, var5);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f() {
        return true;
    }

    public adn i() {
        return this.b;
    }

    @Override
    public int c() {
        return this.b.e();
    }

    public String j() {
        return this.b.toString();
    }

    @Override
    public boolean a(ado var1, ado var2) {
        return this.b.f() == var2.b() ? true : super.a(var1, var2);
    }

    @Override
    public Multimap k() {
        Multimap var1 = super.k();
        var1.put(yk.e.a(), new tf(f, "Tool modifier", this.d, 0));
        return var1;
    }
}

