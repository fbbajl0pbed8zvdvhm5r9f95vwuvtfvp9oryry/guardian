import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpw {
    private ByteBuffer b;
    private IntBuffer c;
    private FloatBuffer d;
    private ShortBuffer e;
    private int[] f;
    private int g;
    private double h;
    private double i;
    private int j;
    private int k;
    private boolean l;
    private boolean m;
    private boolean n;
    private boolean o;
    private int p;
    private int q;
    private boolean r;
    private int s;
    private double t;
    private double u;
    private double v;
    private int w;
    public static final bpw a = new bpw(2097152);
    private boolean x;
    private int y;

    private bpw(int var1) {
        this.y = var1;
        this.b = bbx.c(var1 * 4);
        this.c = this.b.asIntBuffer();
        this.d = this.b.asFloatBuffer();
        this.e = this.b.asShortBuffer();
        this.f = new int[var1];
    }

    public int a() {
        if (!this.x) {
            throw new IllegalStateException("Not tesselating!");
        }

        this.x = false;
        if (this.g > 0) {
            ((Buffer)this.c).clear();
            this.c.put(this.f, 0, this.p);
            ((Buffer)this.b).position(0);
            ((Buffer)this.b).limit(this.p * 4);
            if (this.m) {
                ((Buffer)this.d).position(3);
                GL11.glTexCoordPointer(2, 32, this.d);
                GL11.glEnableClientState(32888);
            }

            if (this.n) {
                cbj.k(cbj.c);
                ((Buffer)this.e).position(14);
                GL11.glTexCoordPointer(2, 32, this.e);
                GL11.glEnableClientState(32888);
                cbj.k(cbj.b);
            }

            if (this.l) {
                ((Buffer)this.b).position(20);
                GL11.glColorPointer(4, true, 32, this.b);
                GL11.glEnableClientState(32886);
            }

            if (this.o) {
                ((Buffer)this.b).position(24);
                GL11.glNormalPointer(32, this.b);
                GL11.glEnableClientState(32885);
            }

            ((Buffer)this.d).position(0);
            GL11.glVertexPointer(3, 32, this.d);
            GL11.glEnableClientState(32884);
            GL11.glDrawArrays(this.s, 0, this.g);
            GL11.glDisableClientState(32884);
            if (this.m) {
                GL11.glDisableClientState(32888);
            }

            if (this.n) {
                cbj.k(cbj.c);
                GL11.glDisableClientState(32888);
                cbj.k(cbj.b);
            }

            if (this.l) {
                GL11.glDisableClientState(32886);
            }

            if (this.o) {
                GL11.glDisableClientState(32885);
            }
        }

        int var1 = this.p * 4;
        this.d();
        return var1;
    }

    public bpx a(float var1, float var2, float var3) {
        int[] var4 = new int[this.p];
        PriorityQueue var5 = new PriorityQueue(this.p, new bpt(this.f, (float)(var1 + this.t), (float)(var2 + this.u), (float)(var3 + this.v)));
        byte var6 = 32;

        for (byte var7 = 0; var7 < this.p; var7 += var6) {
            var5.add(Integer.valueOf(var7));
        }

        for (byte var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
                var4[var10 + var9] = this.f[var8 + var9];
            }
        }

        System.arraycopy(var4, 0, this.f, 0, var4.length);
        return new bpx(var4, this.p, this.g, this.m, this.n, this.o, this.l);
    }

    public void a(bpx var1) {
        System.arraycopy(var1.a(), 0, this.f, 0, var1.a().length);
        this.p = var1.b();
        this.g = var1.c();
        this.m = var1.d();
        this.n = var1.e();
        this.l = var1.g();
        this.o = var1.f();
    }

    private void d() {
        this.g = 0;
        ((Buffer)this.b).clear();
        this.p = 0;
        this.q = 0;
    }

    public void b() {
        this.a(7);
    }

    public void a(int var1) {
        if (this.x) {
            throw new IllegalStateException("Already tesselating!");
        }

        this.x = true;
        this.d();
        this.s = var1;
        this.o = false;
        this.l = false;
        this.m = false;
        this.n = false;
        this.r = false;
    }

    public void a(double var1, double var3) {
        this.m = true;
        this.h = var1;
        this.i = var3;
    }

    public void b(int var1) {
        this.n = true;
        this.j = var1;
    }

    public void b(float var1, float var2, float var3) {
        this.a((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F));
    }

    public void a(float var1, float var2, float var3, float var4) {
        this.a((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
    }

    public void a(int var1, int var2, int var3) {
        this.a(var1, var2, var3, 255);
    }

    public void a(int var1, int var2, int var3, int var4) {
        if (!this.r) {
            if (var1 > 255) {
                var1 = 255;
            }

            if (var2 > 255) {
                var2 = 255;
            }

            if (var3 > 255) {
                var3 = 255;
            }

            if (var4 > 255) {
                var4 = 255;
            }

            if (var1 < 0) {
                var1 = 0;
            }

            if (var2 < 0) {
                var2 = 0;
            }

            if (var3 < 0) {
                var3 = 0;
            }

            if (var4 < 0) {
                var4 = 0;
            }

            this.l = true;
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                this.k = var4 << 24 | var3 << 16 | var2 << 8 | var1;
            } else {
                this.k = var1 << 24 | var2 << 16 | var3 << 8 | var4;
            }
        }
    }

    public void a(double var1, double var3, double var5, double var7, double var9) {
        this.a(var7, var9);
        this.a(var1, var3, var5);
    }

    public void a(double var1, double var3, double var5) {
        this.q++;
        if (this.m) {
            this.f[this.p + 3] = Float.floatToRawIntBits((float)this.h);
            this.f[this.p + 4] = Float.floatToRawIntBits((float)this.i);
        }

        if (this.n) {
            this.f[this.p + 7] = this.j;
        }

        if (this.l) {
            this.f[this.p + 5] = this.k;
        }

        if (this.o) {
            this.f[this.p + 6] = this.w;
        }

        this.f[this.p + 0] = Float.floatToRawIntBits((float)(var1 + this.t));
        this.f[this.p + 1] = Float.floatToRawIntBits((float)(var3 + this.u));
        this.f[this.p + 2] = Float.floatToRawIntBits((float)(var5 + this.v));
        this.p += 8;
        this.g++;
        if (this.g % 4 == 0 && this.p >= this.y - 32) {
            this.a();
            this.x = true;
        }
    }

    public void c(int var1) {
        int var2 = var1 >> 16 & 0xFF;
        int var3 = var1 >> 8 & 0xFF;
        int var4 = var1 & 0xFF;
        this.a(var2, var3, var4);
    }

    public void a(int var1, int var2) {
        int var3 = var1 >> 16 & 0xFF;
        int var4 = var1 >> 8 & 0xFF;
        int var5 = var1 & 0xFF;
        this.a(var3, var4, var5, var2);
    }

    public void c() {
        this.r = true;
    }

    public void c(float var1, float var2, float var3) {
        this.o = true;
        byte var4 = (byte)(var1 * 127.0F);
        byte var5 = (byte)(var2 * 127.0F);
        byte var6 = (byte)(var3 * 127.0F);
        this.w = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
    }

    public void b(double var1, double var3, double var5) {
        this.t = var1;
        this.u = var3;
        this.v = var5;
    }

    public void d(float var1, float var2, float var3) {
        this.t += var1;
        this.u += var2;
        this.v += var3;
    }
}

