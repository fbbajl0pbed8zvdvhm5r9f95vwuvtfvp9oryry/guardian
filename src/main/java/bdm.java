import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdm extends bde {
    protected int a;
    protected int f;
    public int g;
    public int h;
    private List k;
    private boolean l;
    public boolean j;
    private boolean m;
    private int n;
    private int o;
    private int p;
    private int q;
    private bdc r;
    private int s;

    public void a(bby var1, int var2, int var3) {
        if (this.j) {
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            this.b(var1, var2, var3);
            int var4 = this.h + this.f / 2 + this.s / 2;
            int var5 = var4 - this.k.size() * 10 / 2;

            for (int var6 = 0; var6 < this.k.size(); var6++) {
                if (this.l) {
                    this.a(this.r, (String)this.k.get(var6), this.g + this.a / 2, var5 + var6 * 10, this.n);
                } else {
                    this.b(this.r, (String)this.k.get(var6), this.g, var5 + var6 * 10, this.n);
                }
            }
        }
    }

    protected void b(bby var1, int var2, int var3) {
        if (this.m) {
            int var4 = this.a + this.s * 2;
            int var5 = this.f + this.s * 2;
            int var6 = this.g - this.s;
            int var7 = this.h - this.s;
            a(var6, var7, var6 + var4, var7 + var5, this.o);
            this.a(var6, var6 + var4, var7, this.p);
            this.a(var6, var6 + var4, var7 + var5, this.q);
            this.b(var6, var7, var7 + var5, this.p);
            this.b(var6 + var4, var7, var7 + var5, this.q);
        }
    }
}

