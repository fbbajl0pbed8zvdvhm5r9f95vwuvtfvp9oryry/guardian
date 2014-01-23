import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdp extends bdj {
    private boolean o = false;

    public bdp(int var1, int var2, int var3) {
        super(var1, var2, var3, 20, 20, "");
    }

    public boolean c() {
        return this.o;
    }

    public void b(boolean var1) {
        this.o = var1;
    }

    @Override
    public void a(bby var1, int var2, int var3) {
        if (this.m) {
            var1.P().a(bdj.a);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.h && var3 >= this.i && var2 < this.h + this.f && var3 < this.i + this.g;
            bdq var5;
            if (this.o) {
                if (!this.l) {
                    var5 = bdq.c;
                } else if (var4) {
                    var5 = bdq.b;
                } else {
                    var5 = bdq.a;
                }
            } else if (!this.l) {
                var5 = bdq.f;
            } else if (var4) {
                var5 = bdq.e;
            } else {
                var5 = bdq.d;
            }

            this.b(this.h, this.i, var5.a(), var5.b(), this.f, this.g);
        }
    }
}

