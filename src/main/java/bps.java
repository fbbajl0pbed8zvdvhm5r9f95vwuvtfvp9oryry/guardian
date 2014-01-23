import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bps {
    public int a;
    public int b;
    public int c;
    private double d;
    private double e;
    private double f;
    private IntBuffer g = bbx.f(65536);
    private boolean h;
    private boolean i;

    public void a(int var1, int var2, int var3, double var4, double var6, double var8) {
        this.h = true;
        ((Buffer)this.g).clear();
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var6;
        this.f = var8;
    }

    public boolean a(int var1, int var2, int var3) {
        return !this.h ? false : var1 == this.a && var2 == this.b && var3 == this.c;
    }

    public void a(int var1) {
        this.g.put(var1);
        if (this.g.remaining() == 0) {
            this.a();
        }
    }

    public void a() {
        if (this.h) {
            if (!this.i) {
                ((Buffer)this.g).flip();
                this.i = true;
            }

            if (this.g.remaining() > 0) {
                GL11.glPushMatrix();
                GL11.glTranslatef((float)(this.a - this.d), (float)(this.b - this.e), (float)(this.c - this.f));
                GL11.glCallLists(this.g);
                GL11.glPopMatrix();
            }
        }
    }

    public void b() {
        this.h = false;
        this.i = false;
    }
}

