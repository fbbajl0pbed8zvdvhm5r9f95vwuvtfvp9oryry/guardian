import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqy extends aqz {
    public aqy(ahn var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean a(int var1, int var2) {
        return var1 == this.a && var2 == this.b;
    }

    @Override
    public int b(int var1, int var2) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a() {
    }

    @Override
    public void b() {
    }

    @Override
    public aju a(cw var1) {
        return ajz.a;
    }

    @Override
    public int b(cw var1) {
        return 255;
    }

    @Override
    public boolean a(cw var1, aju var2, int var3) {
        return true;
    }

    @Override
    public int c(cw var1) {
        return 0;
    }

    @Override
    public boolean a(cw var1, int var2) {
        return false;
    }

    @Override
    public int a(ahy var1, cw var2) {
        return 0;
    }

    @Override
    public void a(ahy var1, cw var2, int var3) {
    }

    @Override
    public int b(cw var1, int var2) {
        return 0;
    }

    @Override
    public void a(ru var1) {
    }

    @Override
    public void b(ru var1) {
    }

    @Override
    public void a(ru var1, int var2) {
    }

    @Override
    public boolean d(cw var1) {
        return false;
    }

    @Override
    public app e(cw var1) {
        return null;
    }

    @Override
    public void a(app var1) {
    }

    @Override
    public void a(cw var1, app var2) {
    }

    @Override
    public void f(cw var1) {
    }

    @Override
    public void c() {
    }

    @Override
    public void d() {
    }

    @Override
    public void e() {
    }

    @Override
    public void a(ru var1, bbd var2, List var3, sf var4) {
    }

    @Override
    public void a(Class var1, bbd var2, List var3, sf var4) {
    }

    @Override
    public boolean a(boolean var1) {
        return false;
    }

    @Override
    public Random a(long var1) {
        return new Random(this.p().I() + this.a * this.a * 4987142 + this.a * 5947611 + this.b * this.b * 4392871L + this.b * 389711 ^ var1);
    }

    @Override
    public boolean f() {
        return true;
    }

    @Override
    public boolean c(int var1, int var2) {
        return true;
    }
}

