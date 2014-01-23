import com.google.common.collect.Lists;
import java.util.List;
import javax.vecmath.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bvc {
    private final bva c;
    public final bpv a;
    public final bpv b;
    private final List d = Lists.newArrayList();
    private final List e = Lists.newArrayList();
    private final List f = Lists.newArrayList();
    private final List g = Lists.newArrayList();
    private Matrix4f h;

    public bvc(bwq var1, String var2, bpv var3, bpv var4) {
        this.c = new bva(var1, var2);
        this.a = var3;
        this.b = var4;
    }

    public void b() {
        this.c.a();
    }

    public void a(String var1, Object var2, int var3, int var4) {
        this.e.add(this.e.size(), var1);
        this.d.add(this.d.size(), var2);
        this.f.add(this.f.size(), var3);
        this.g.add(this.g.size(), var4);
    }

    private void d() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glDisable(2929);
        GL11.glDisable(3008);
        GL11.glDisable(2912);
        GL11.glDisable(2896);
        GL11.glDisable(2903);
        GL11.glEnable(3553);
        GL11.glBindTexture(3553, 0);
    }

    public void a(Matrix4f var1) {
        this.h = var1;
    }

    public void a(float var1) {
        this.d();
        this.a.e();
        float var2 = this.b.a;
        float var3 = this.b.b;
        GL11.glViewport(0, 0, (int)var2, (int)var3);
        this.c.a("DiffuseSampler", this.a);

        for (int var4 = 0; var4 < this.d.size(); var4++) {
            this.c.a((String)this.e.get(var4), this.d.get(var4));
            this.c.b("AuxSize" + var4).a(((Integer)this.f.get(var4)).intValue(), ((Integer)this.g.get(var4)).intValue());
        }

        this.c.b("ProjMat").a(this.h);
        this.c.b("InSize").a(this.a.a, this.a.b);
        this.c.b("OutSize").a(var2, var3);
        this.c.b("Time").a(var1);
        bby var8 = bby.B();
        this.c.b("ScreenSize").a(var8.d, var8.e);
        this.c.c();
        this.b.f();
        this.b.a(false);
        GL11.glDepthMask(false);
        GL11.glColorMask(true, true, true, false);
        bpw var5 = bpw.a;
        var5.b();
        var5.c(-1);
        var5.a(0.0, var3, 500.0);
        var5.a(var2, var3, 500.0);
        var5.a(var2, 0.0, 500.0);
        var5.a(0.0, 0.0, 500.0);
        var5.a();
        GL11.glDepthMask(true);
        GL11.glColorMask(true, true, true, true);
        this.c.b();
        this.b.e();
        this.a.d();

        for (Object var7 : this.d) {
            if (var7 instanceof bpv) {
                ((bpv)var7).d();
            }
        }
    }

    public bva c() {
        return this.c;
    }
}

