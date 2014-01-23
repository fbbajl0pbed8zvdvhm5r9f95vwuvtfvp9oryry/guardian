import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpv {
    public int a;
    public int b;
    public int c;
    public int d;
    public boolean e;
    public int f;
    public int g;
    public int h;
    public float[] i;
    public int j;

    public bpv(int var1, int var2, boolean var3) {
        this.e = var3;
        this.f = -1;
        this.g = -1;
        this.h = -1;
        this.i = new float[4];
        this.i[0] = 1.0F;
        this.i[1] = 1.0F;
        this.i[2] = 1.0F;
        this.i[3] = 0.0F;
        this.a(var1, var2);
    }

    public void a(int var1, int var2) {
        if (!cbj.g()) {
            this.c = var1;
            this.d = var2;
        } else {
            GL11.glEnable(2929);
            if (this.f >= 0) {
                this.a();
            }

            this.b(var1, var2);
            this.b();
            cbj.g(cbj.e, 0);
        }
    }

    public void a() {
        if (cbj.g()) {
            this.d();
            this.e();
            if (this.h > -1) {
                cbj.g(this.h);
                this.h = -1;
            }

            if (this.g > -1) {
                bwa.a(this.g);
                this.g = -1;
            }

            if (this.f > -1) {
                cbj.g(cbj.e, 0);
                cbj.h(this.f);
                this.f = -1;
            }
        }
    }

    public void b(int var1, int var2) {
        this.c = var1;
        this.d = var2;
        this.a = var1;
        this.b = var2;
        if (!cbj.g()) {
            this.f();
        } else {
            this.f = cbj.e();
            this.g = bwa.a();
            if (this.e) {
                this.h = cbj.f();
            }

            this.a(9728);
            GL11.glBindTexture(3553, this.g);
            GL11.glTexImage2D(3553, 0, 32856, this.a, this.b, 0, 6408, 5121, (ByteBuffer)null);
            cbj.g(cbj.e, this.f);
            cbj.a(cbj.e, cbj.g, 3553, this.g, 0);
            if (this.e) {
                cbj.h(cbj.f, this.h);
                cbj.a(cbj.f, 33190, this.a, this.b);
                cbj.b(cbj.e, cbj.h, cbj.f, this.h);
            }

            this.f();
            this.d();
        }
    }

    public void a(int var1) {
        if (cbj.g()) {
            this.j = var1;
            GL11.glBindTexture(3553, this.g);
            GL11.glTexParameterf(3553, 10241, var1);
            GL11.glTexParameterf(3553, 10240, var1);
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            GL11.glBindTexture(3553, 0);
        }
    }

    public void b() {
        int var1 = cbj.i(cbj.e);
        if (var1 != cbj.i) {
            if (var1 == cbj.j) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT");
            } else if (var1 == cbj.k) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT");
            } else if (var1 == cbj.l) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER");
            } else if (var1 == cbj.m) {
                throw new RuntimeException("GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER");
            } else {
                throw new RuntimeException("glCheckFramebufferStatus returned unknown status:" + var1);
            }
        }
    }

    public void c() {
        if (cbj.g()) {
            GL11.glBindTexture(3553, this.g);
        }
    }

    public void d() {
        if (cbj.g()) {
            GL11.glBindTexture(3553, 0);
        }
    }

    public void a(boolean var1) {
        if (cbj.g()) {
            cbj.g(cbj.e, this.f);
            if (var1) {
                GL11.glViewport(0, 0, this.c, this.d);
            }
        }
    }

    public void e() {
        if (cbj.g()) {
            cbj.g(cbj.e, 0);
        }
    }

    public void a(float var1, float var2, float var3, float var4) {
        this.i[0] = var1;
        this.i[1] = var2;
        this.i[2] = var3;
        this.i[3] = var4;
    }

    public void c(int var1, int var2) {
        if (cbj.g()) {
            GL11.glColorMask(true, true, true, false);
            GL11.glDisable(2929);
            GL11.glDepthMask(false);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, var1, var2, 0.0, 1000.0, 3000.0);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
            GL11.glViewport(0, 0, var1, var2);
            GL11.glEnable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(3008);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(2903);
            this.c();
            float var3 = var1;
            float var4 = var2;
            float var5 = (float)this.c / this.a;
            float var6 = (float)this.d / this.b;
            bpw var7 = bpw.a;
            var7.b();
            var7.c(-1);
            var7.a(0.0, var4, 0.0, 0.0, 0.0);
            var7.a(var3, var4, 0.0, var5, 0.0);
            var7.a(var3, 0.0, 0.0, var5, var6);
            var7.a(0.0, 0.0, 0.0, 0.0, var6);
            var7.a();
            this.d();
            GL11.glDepthMask(true);
            GL11.glColorMask(true, true, true, true);
        }
    }

    public void f() {
        this.a(true);
        GL11.glClearColor(this.i[0], this.i[1], this.i[2], this.i[3]);
        short var1 = 16384;
        if (this.e) {
            GL11.glClearDepth(1.0);
            var1 |= 256;
        }

        GL11.glClear(var1);
        this.e();
    }
}

