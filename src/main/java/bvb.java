import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import javax.vecmath.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bvb {
    private final bpv a;
    private final bwq b;
    private final String c;
    private final List d = Lists.newArrayList();
    private final Map e = Maps.newHashMap();
    private final List f = Lists.newArrayList();
    private Matrix4f g;
    private int h;
    private int i;
    private float j;
    private float k;

    public bvb(bvx var1, bwq var2, bpv var3, bwp var4) {
        this.b = var2;
        this.a = var3;
        this.j = 0.0F;
        this.k = 0.0F;
        this.h = var3.c;
        this.i = var3.d;
        this.c = var4.toString();
        this.c();
        this.a(var1, var4);
    }

    public void a(bvx var1, bwp var2) {
        JsonParser var3 = new JsonParser();
        InputStream var4 = null;

        try {
            bwo var5 = this.b.a(var2);
            var4 = var5.b();
            JsonObject var22 = var3.parse(IOUtils.toString(var4, Charsets.UTF_8)).getAsJsonObject();
            if (pl.d(var22, "targets")) {
                JsonArray var7 = var22.getAsJsonArray("targets");
                int var8 = 0;

                for (JsonElement var10 : var7) {
                    try {
                        this.a(var10);
                    } catch (Exception var19) {
                        lv var12 = lv.a(var19);
                        var12.a("targets[" + var8 + "]");
                        throw var12;
                    }

                    var8++;
                }
            }

            if (pl.d(var22, "passes")) {
                JsonArray var23 = var22.getAsJsonArray("passes");
                int var24 = 0;

                for (JsonElement var26 : var23) {
                    try {
                        this.a(var1, var26);
                    } catch (Exception var18) {
                        lv var27 = lv.a(var18);
                        var27.a("passes[" + var24 + "]");
                        throw var27;
                    }

                    var24++;
                }
            }
        } catch (Exception var20) {
            lv var6 = lv.a(var20);
            var6.b(var2.a());
            throw var6;
        } finally {
            IOUtils.closeQuietly(var4);
        }
    }

    private void a(JsonElement var1) {
        if (pl.a(var1)) {
            this.a(var1.getAsString(), this.h, this.i);
        } else {
            JsonObject var2 = pl.l(var1, "target");
            String var3 = pl.h(var2, "name");
            int var4 = pl.a(var2, "width", this.h);
            int var5 = pl.a(var2, "height", this.i);
            if (this.e.containsKey(var3)) {
                throw new lv(var3 + " is already defined");
            }

            this.a(var3, var4, var5);
        }
    }

    private void a(bvx var1, JsonElement var2) {
        JsonObject var3 = pl.l(var2, "pass");
        String var4 = pl.h(var3, "name");
        String var5 = pl.h(var3, "intarget");
        String var6 = pl.h(var3, "outtarget");
        bpv var7 = this.a(var5);
        bpv var8 = this.a(var6);
        if (var7 == null) {
            throw new lv("Input target '" + var5 + "' does not exist");
        }

        if (var8 == null) {
            throw new lv("Output target '" + var6 + "' does not exist");
        }

        bvc var9 = this.a(var4, var7, var8);
        JsonArray var10 = pl.a(var3, "auxtargets", (JsonArray)null);
        if (var10 != null) {
            int var11 = 0;

            for (JsonElement var13 : var10) {
                try {
                    JsonObject var14 = pl.l(var13, "auxtarget");
                    String var30 = pl.h(var14, "name");
                    String var16 = pl.h(var14, "id");
                    bpv var17 = this.a(var16);
                    if (var17 == null) {
                        bwp var18 = new bwp("textures/effect/" + var16 + ".png");

                        try {
                            this.b.a(var18);
                        } catch (FileNotFoundException var24) {
                            throw new lv("Render target or texture '" + var16 + "' does not exist");
                        }

                        var1.a(var18);
                        bvz var19 = var1.b(var18);
                        int var20 = pl.m(var14, "width");
                        int var21 = pl.m(var14, "height");
                        boolean var22 = pl.i(var14, "bilinear");
                        if (var22) {
                            GL11.glTexParameteri(3553, 10241, 9729);
                            GL11.glTexParameteri(3553, 10240, 9729);
                        } else {
                            GL11.glTexParameteri(3553, 10241, 9728);
                            GL11.glTexParameteri(3553, 10240, 9728);
                        }

                        var9.a(var30, var19.b(), var20, var21);
                    } else {
                        var9.a(var30, var17, var17.a, var17.b);
                    }
                } catch (Exception var25) {
                    lv var15 = lv.a(var25);
                    var15.a("auxtargets[" + var11 + "]");
                    throw var15;
                }

                var11++;
            }
        }

        JsonArray var26 = pl.a(var3, "uniforms", (JsonArray)null);
        if (var26 != null) {
            int var27 = 0;

            for (JsonElement var29 : var26) {
                try {
                    this.b(var29);
                } catch (Exception var23) {
                    lv var31 = lv.a(var23);
                    var31.a("uniforms[" + var27 + "]");
                    throw var31;
                }

                var27++;
            }
        }
    }

    private void b(JsonElement var1) {
        JsonObject var2 = pl.l(var1, "uniform");
        String var3 = pl.h(var2, "name");
        bvg var4 = ((bvc)this.d.get(this.d.size() - 1)).c().a(var3);
        if (var4 == null) {
            throw new lv("Uniform '" + var3 + "' does not exist");
        }

        float[] var5 = new float[4];
        int var6 = 0;

        for (JsonElement var9 : pl.t(var2, "values")) {
            try {
                var5[var6] = pl.d(var9, "value");
            } catch (Exception var12) {
                lv var11 = lv.a(var12);
                var11.a("values[" + var6 + "]");
                throw var11;
            }

            var6++;
        }

        switch (var6) {
            case 0:
            default:
                break;
            case 1:
                var4.a(var5[0]);
                break;
            case 2:
                var4.a(var5[0], var5[1]);
                break;
            case 3:
                var4.a(var5[0], var5[1], var5[2]);
                break;
            case 4:
                var4.a(var5[0], var5[1], var5[2], var5[3]);
        }
    }

    public void a(String var1, int var2, int var3) {
        bpv var4 = new bpv(var2, var3, true);
        var4.a(0.0F, 0.0F, 0.0F, 0.0F);
        this.e.put(var1, var4);
        if (var2 == this.h && var3 == this.i) {
            this.f.add(var4);
        }
    }

    public void a() {
        for (bpv var2 : this.e.values()) {
            var2.a();
        }

        for (bvc var4 : this.d) {
            var4.b();
        }

        this.d.clear();
    }

    public bvc a(String var1, bpv var2, bpv var3) {
        bvc var4 = new bvc(this.b, var1, var2, var3);
        this.d.add(this.d.size(), var4);
        return var4;
    }

    private void c() {
        this.g = new Matrix4f();
        this.g.setIdentity();
        this.g.m00 = 2.0F / this.a.a;
        this.g.m11 = 2.0F / -this.a.b;
        this.g.m22 = -0.0020001999F;
        this.g.m33 = 1.0F;
        this.g.m03 = -1.0F;
        this.g.m13 = 1.0F;
        this.g.m23 = -1.0001999F;
    }

    public void a(int var1, int var2) {
        this.h = this.a.a;
        this.i = this.a.b;
        this.c();

        for (bvc var4 : this.d) {
            var4.a(this.g);
        }

        for (bpv var6 : this.f) {
            var6.a(var1, var2);
        }
    }

    public void a(float var1) {
        if (var1 < this.k) {
            this.j = this.j + (1.0F - this.k);
            this.j += var1;
        } else {
            this.j = this.j + (var1 - this.k);
        }

        this.k = var1;

        while (this.j > 20.0F) {
            this.j -= 20.0F;
        }

        for (bvc var3 : this.d) {
            var3.a(this.j / 20.0F);
        }
    }

    public final String b() {
        return this.c;
    }

    private bpv a(String var1) {
        if (var1 == null) {
            return null;
        } else {
            return var1.equals("minecraft:main") ? this.a : (bpv)this.e.get(var1);
        }
    }
}

