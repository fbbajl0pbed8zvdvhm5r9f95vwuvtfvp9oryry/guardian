import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@Environment(EnvType.CLIENT)
public class bva {
    private static final Logger a = LogManager.getLogger();
    private static final buz b = new buz();
    private static bva c = null;
    private static int d = -1;
    private static boolean e = true;
    private final Map f = Maps.newHashMap();
    private final List g = Lists.newArrayList();
    private final List h = Lists.newArrayList();
    private final List i = Lists.newArrayList();
    private final List j = Lists.newArrayList();
    private final Map k = Maps.newHashMap();
    private final int l;
    private final String m;
    private final boolean n;
    private boolean o;
    private final buy p;
    private final List q;
    private final List r;
    private final bvd s;
    private final bvd t;

    public bva(bwq var1, String var2) {
        JsonParser var3 = new JsonParser();
        bwp var4 = new bwp("shaders/program/" + var2 + ".json");
        this.m = var2;
        InputStream var5 = null;

        try {
            var5 = var1.a(var4).b();
            JsonObject var6 = var3.parse(IOUtils.toString(var5, Charsets.UTF_8)).getAsJsonObject();
            String var7 = pl.h(var6, "vertex");
            String var28 = pl.h(var6, "fragment");
            JsonArray var9 = pl.a(var6, "samplers", (JsonArray)null);
            if (var9 != null) {
                int var10 = 0;

                for (JsonElement var12 : var9) {
                    try {
                        this.a(var12);
                    } catch (Exception var25) {
                        lv var14 = lv.a(var25);
                        var14.a("samplers[" + var10 + "]");
                        throw var14;
                    }

                    var10++;
                }
            }

            JsonArray var29 = pl.a(var6, "attributes", (JsonArray)null);
            if (var29 != null) {
                int var30 = 0;
                this.q = Lists.newArrayListWithCapacity(var29.size());
                this.r = Lists.newArrayListWithCapacity(var29.size());

                for (JsonElement var13 : var29) {
                    try {
                        this.r.add(pl.a(var13, "attribute"));
                    } catch (Exception var24) {
                        lv var15 = lv.a(var24);
                        var15.a("attributes[" + var30 + "]");
                        throw var15;
                    }

                    var30++;
                }
            } else {
                this.q = null;
                this.r = null;
            }

            JsonArray var31 = pl.a(var6, "uniforms", (JsonArray)null);
            if (var31 != null) {
                int var33 = 0;

                for (JsonElement var37 : var31) {
                    try {
                        this.b(var37);
                    } catch (Exception var23) {
                        lv var16 = lv.a(var23);
                        var16.a("uniforms[" + var33 + "]");
                        throw var16;
                    }

                    var33++;
                }
            }

            this.p = buy.a(pl.a(var6, "blend", (JsonObject)null));
            this.n = pl.a(var6, "cull", true);
            this.s = bvd.a(var1, bve.a, var7);
            this.t = bvd.a(var1, bve.b, var28);
            this.l = bvf.b().c();
            bvf.b().b(this);
            this.i();
            if (this.r != null) {
                for (String var36 : this.r) {
                    int var38 = cbj.b(this.l, var36);
                    this.q.add(var38);
                }
            }
        } catch (Exception var26) {
            lv var8 = lv.a(var26);
            var8.b(var4.a());
            throw var8;
        } finally {
            IOUtils.closeQuietly(var5);
        }

        this.d();
    }

    public void a() {
        bvf.b().a(this);
    }

    public void b() {
        cbj.d(0);
        d = -1;
        c = null;
        e = true;

        for (int var1 = 0; var1 < this.h.size(); var1++) {
            if (this.f.get(this.g.get(var1)) != null) {
                GL13.glActiveTexture(33984 + var1);
                GL11.glBindTexture(3553, 0);
            }
        }
    }

    public void c() {
        this.o = false;
        c = this;
        this.p.a();
        if (this.l != d) {
            cbj.d(this.l);
            d = this.l;
        }

        if (e != this.n) {
            e = this.n;
            if (this.n) {
                GL11.glEnable(2884);
            } else {
                GL11.glDisable(2884);
            }
        }

        for (int var1 = 0; var1 < this.h.size(); var1++) {
            if (this.f.get(this.g.get(var1)) != null) {
                GL13.glActiveTexture(33984 + var1);
                GL11.glEnable(3553);
                Object var2 = this.f.get(this.g.get(var1));
                int var3 = -1;
                if (var2 instanceof bpv) {
                    var3 = ((bpv)var2).g;
                } else if (var2 instanceof bvz) {
                    var3 = ((bvz)var2).b();
                } else if (var2 instanceof Integer) {
                    var3 = (Integer)var2;
                }

                if (var3 != -1) {
                    GL11.glBindTexture(3553, var3);
                    cbj.f(cbj.a(this.l, (CharSequence)this.g.get(var1)), var1);
                }
            }
        }

        for (bvg var5 : this.i) {
            var5.b();
        }
    }

    public void d() {
        this.o = true;
    }

    public bvg a(String var1) {
        return this.k.containsKey(var1) ? (bvg)this.k.get(var1) : null;
    }

    public bvg b(String var1) {
        return this.k.containsKey(var1) ? (bvg)this.k.get(var1) : b;
    }

    private void i() {
        int var1 = 0;

        for (int var2 = 0; var1 < this.g.size(); var2++) {
            String var3 = (String)this.g.get(var1);
            int var4 = cbj.a(this.l, var3);
            if (var4 == -1) {
                a.warn("Shader " + this.m + "could not find sampler named " + var3 + " in the specified shader program.");
                this.f.remove(var3);
                this.g.remove(var2);
                var2--;
            } else {
                this.h.add(var4);
            }

            var1++;
        }

        for (bvg var6 : this.i) {
            String var7 = var6.a();
            int var8 = cbj.a(this.l, var7);
            if (var8 == -1) {
                a.warn("Could not find uniform named " + var7 + " in the specified" + " shader program.");
            } else {
                this.j.add(var8);
                var6.b(var8);
                this.k.put(var7, var6);
            }
        }
    }

    private void a(JsonElement var1) {
        JsonObject var2 = pl.l(var1, "sampler");
        String var3 = pl.h(var2, "name");
        if (!pl.a(var2, "file")) {
            this.f.put(var3, null);
            this.g.add(var3);
        } else {
            this.g.add(var3);
        }
    }

    public void a(String var1, Object var2) {
        if (this.f.containsKey(var1)) {
            this.f.remove(var1);
        }

        this.f.put(var1, var2);
        this.d();
    }

    private void b(JsonElement var1) {
        JsonObject var2 = pl.l(var1, "uniform");
        String var3 = pl.h(var2, "name");
        int var4 = bvg.a(pl.h(var2, "type"));
        int var5 = pl.m(var2, "count");
        float[] var6 = new float[Math.max(var5, 16)];
        JsonArray var7 = pl.t(var2, "values");
        if (var7.size() != var5 && var7.size() > 1) {
            throw new lv("Invalid amount of values specified (expected " + var5 + ", found " + var7.size() + ")");
        }

        int var8 = 0;

        for (JsonElement var10 : var7) {
            try {
                var6[var8] = pl.d(var10, "value");
            } catch (Exception var13) {
                lv var12 = lv.a(var13);
                var12.a("values[" + var8 + "]");
                throw var12;
            }

            var8++;
        }

        if (var5 > 1 && var7.size() == 1) {
            while (var8 < var5) {
                var6[var8] = var6[0];
                var8++;
            }
        }

        int var14 = var5 > 1 && var5 <= 4 && var4 < 8 ? var5 - 1 : 0;
        bvg var15 = new bvg(var3, var4 + var14, var5, this);
        if (var4 <= 3) {
            var15.a((int)var6[0], (int)var6[1], (int)var6[2], (int)var6[3]);
        } else if (var4 <= 7) {
            var15.b(var6[0], var6[1], var6[2], var6[3]);
        } else {
            var15.a(var6);
        }

        this.i.add(var15);
    }

    public bvd e() {
        return this.s;
    }

    public bvd f() {
        return this.t;
    }

    public int h() {
        return this.l;
    }
}

