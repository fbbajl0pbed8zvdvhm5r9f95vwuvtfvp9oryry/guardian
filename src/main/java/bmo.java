import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bmo {
    public float a = 64.0F;
    public float b = 32.0F;
    private int r;
    private int s;
    public float c;
    public float d;
    public float e;
    public float f;
    public float g;
    public float h;
    private boolean t;
    private int u;
    public boolean i;
    public boolean j = true;
    public boolean k;
    public List l = Lists.newArrayList();
    public List m;
    public final String n;
    private bli v;
    public float o;
    public float p;
    public float q;

    public bmo(bli var1, String var2) {
        this.v = var1;
        var1.p.add(this);
        this.n = var2;
        this.b(var1.r, var1.s);
    }

    public bmo(bli var1) {
        this(var1, null);
    }

    public bmo(bli var1, int var2, int var3) {
        this(var1);
        this.a(var2, var3);
    }

    public void a(bmo var1) {
        if (this.m == null) {
            this.m = Lists.newArrayList();
        }

        this.m.add(var1);
    }

    public bmo a(int var1, int var2) {
        this.r = var1;
        this.s = var2;
        return this;
    }

    public bmo a(String var1, float var2, float var3, float var4, int var5, int var6, int var7) {
        var1 = this.n + "." + var1;
        bmp var8 = this.v.a(var1);
        this.a(var8.a, var8.b);
        this.l.add(new bmj(this, this.r, this.s, var2, var3, var4, var5, var6, var7, 0.0F).a(var1));
        return this;
    }

    public bmo a(float var1, float var2, float var3, int var4, int var5, int var6) {
        this.l.add(new bmj(this, this.r, this.s, var1, var2, var3, var4, var5, var6, 0.0F));
        return this;
    }

    public void a(float var1, float var2, float var3, int var4, int var5, int var6, float var7) {
        this.l.add(new bmj(this, this.r, this.s, var1, var2, var3, var4, var5, var6, var7));
    }

    public void a(float var1, float var2, float var3) {
        this.c = var1;
        this.d = var2;
        this.e = var3;
    }

    public void a(float var1) {
        if (!this.k) {
            if (this.j) {
                if (!this.t) {
                    this.d(var1);
                }

                GL11.glTranslatef(this.o, this.p, this.q);
                if (this.f != 0.0F || this.g != 0.0F || this.h != 0.0F) {
                    GL11.glPushMatrix();
                    GL11.glTranslatef(this.c * var1, this.d * var1, this.e * var1);
                    if (this.h != 0.0F) {
                        GL11.glRotatef(this.h * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.g != 0.0F) {
                        GL11.glRotatef(this.g * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.f != 0.0F) {
                        GL11.glRotatef(this.f * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }

                    GL11.glCallList(this.u);
                    if (this.m != null) {
                        for (int var4 = 0; var4 < this.m.size(); var4++) {
                            ((bmo)this.m.get(var4)).a(var1);
                        }
                    }

                    GL11.glPopMatrix();
                } else if (this.c == 0.0F && this.d == 0.0F && this.e == 0.0F) {
                    GL11.glCallList(this.u);
                    if (this.m != null) {
                        for (int var3 = 0; var3 < this.m.size(); var3++) {
                            ((bmo)this.m.get(var3)).a(var1);
                        }
                    }
                } else {
                    GL11.glTranslatef(this.c * var1, this.d * var1, this.e * var1);
                    GL11.glCallList(this.u);
                    if (this.m != null) {
                        for (int var2 = 0; var2 < this.m.size(); var2++) {
                            ((bmo)this.m.get(var2)).a(var1);
                        }
                    }

                    GL11.glTranslatef(-this.c * var1, -this.d * var1, -this.e * var1);
                }

                GL11.glTranslatef(-this.o, -this.p, -this.q);
            }
        }
    }

    public void b(float var1) {
        if (!this.k) {
            if (this.j) {
                if (!this.t) {
                    this.d(var1);
                }

                GL11.glPushMatrix();
                GL11.glTranslatef(this.c * var1, this.d * var1, this.e * var1);
                if (this.g != 0.0F) {
                    GL11.glRotatef(this.g * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.f != 0.0F) {
                    GL11.glRotatef(this.f * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.h != 0.0F) {
                    GL11.glRotatef(this.h * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                }

                GL11.glCallList(this.u);
                GL11.glPopMatrix();
            }
        }
    }

    public void c(float var1) {
        if (!this.k) {
            if (this.j) {
                if (!this.t) {
                    this.d(var1);
                }

                if (this.f != 0.0F || this.g != 0.0F || this.h != 0.0F) {
                    GL11.glTranslatef(this.c * var1, this.d * var1, this.e * var1);
                    if (this.h != 0.0F) {
                        GL11.glRotatef(this.h * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.g != 0.0F) {
                        GL11.glRotatef(this.g * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.f != 0.0F) {
                        GL11.glRotatef(this.f * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }
                } else if (this.c != 0.0F || this.d != 0.0F || this.e != 0.0F) {
                    GL11.glTranslatef(this.c * var1, this.d * var1, this.e * var1);
                }
            }
        }
    }

    private void d(float var1) {
        this.u = bbx.a(1);
        GL11.glNewList(this.u, 4864);
        bpw var2 = bpw.a;

        for (int var3 = 0; var3 < this.l.size(); var3++) {
            ((bmj)this.l.get(var3)).a(var2, var1);
        }

        GL11.glEndList();
        this.t = true;
    }

    public bmo b(int var1, int var2) {
        this.a = var1;
        this.b = var2;
        return this;
    }
}

