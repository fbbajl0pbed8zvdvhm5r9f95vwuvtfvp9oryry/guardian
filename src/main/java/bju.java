import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bju implements bds {
    private static final bwp c = new bwp("textures/gui/resource_packs.png");
    protected final bby a;
    protected final bjt b;

    public bju(bjt var1) {
        this.b = var1;
        this.a = bby.B();
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        this.c();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bde.a(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        if ((this.a.u.y || var9) && this.d()) {
            this.a.P().a(c);
            bde.a(var2, var3, var2 + 32, var3 + 32, -1601138544);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int var10 = var7 - var2;
            int var11 = var8 - var3;
            if (this.e()) {
                if (var10 < 32) {
                    bde.a(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    bde.a(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.f()) {
                    if (var10 < 16) {
                        bde.a(var2, var3, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        bde.a(var2, var3, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.g()) {
                    if (var10 < 32 && var10 > 16 && var11 < 16) {
                        bde.a(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        bde.a(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.h()) {
                    if (var10 < 32 && var10 > 16 && var11 > 16) {
                        bde.a(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        bde.a(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        String var14 = this.b();
        int var15 = this.a.l.a(var14);
        if (var15 > 157) {
            var14 = this.a.l.a(var14, 157 - this.a.l.a("...")) + "...";
        }

        this.a.l.a(var14, var2 + 32 + 2, var3 + 1, 16777215);
        List var12 = this.a.l.c(this.a(), 157);

        for (int var13 = 0; var13 < 2 && var13 < var12.size(); var13++) {
            this.a.l.a((String)var12.get(var13), var2 + 32 + 2, var3 + 12 + 10 * var13, 8421504);
        }
    }

    protected abstract String a();

    protected abstract String b();

    protected abstract void c();

    protected boolean d() {
        return true;
    }

    protected boolean e() {
        return !this.b.a(this);
    }

    protected boolean f() {
        return this.b.a(this);
    }

    protected boolean g() {
        List var1 = this.b.b(this);
        int var2 = var1.indexOf(this);
        return var2 > 0 && ((bju)var1.get(var2 - 1)).d();
    }

    protected boolean h() {
        List var1 = this.b.b(this);
        int var2 = var1.indexOf(this);
        return var2 >= 0 && var2 < var1.size() - 1 && ((bju)var1.get(var2 + 1)).d();
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.d() && var5 <= 32) {
            if (this.e()) {
                this.b.b(this).remove(this);
                this.b.h().add(0, this);
                return true;
            }

            if (var5 < 16 && this.f()) {
                this.b.b(this).remove(this);
                this.b.g().add(0, this);
                return true;
            }

            if (var5 > 16 && var6 < 16 && this.g()) {
                List var9 = this.b.b(this);
                int var10 = var9.indexOf(this);
                var9.remove(this);
                var9.add(var10 - 1, this);
                return true;
            }

            if (var5 > 16 && var6 > 16 && this.h()) {
                List var7 = this.b.b(this);
                int var8 = var7.indexOf(this);
                var7.remove(this);
                var7.add(var8 + 1, this);
                return true;
            }
        }

        return false;
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

