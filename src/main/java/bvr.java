import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvr extends bvh implements bwc, qv {
    private static final Logger d = LogManager.getLogger();
    public static final bwp b = new bwp("textures/atlas/blocks.png");
    public static final bwp c = new bwp("textures/atlas/items.png");
    private final List e = Lists.newArrayList();
    private final Map f = Maps.newHashMap();
    private final Map g = Maps.newHashMap();
    private final int h;
    private final String i;
    private int j;
    private int k = 1;
    private final bvv l = new bvv("missingno");

    public bvr(int var1, String var2) {
        this.h = var1;
        this.i = var2;
        this.g();
    }

    private void f() {
        int[] var1;
        if (this.k > 1.0F) {
            byte var2 = 16;
            byte var3 = 32;
            byte var4 = 32;
            this.l.b(32);
            this.l.c(32);
            var1 = new int[1024];
            System.arraycopy(bwa.b, 0, var1, 0, bwa.b.length);
            bwa.a(var1, 16, 16, 8);
        } else {
            var1 = bwa.b;
            this.l.b(16);
            this.l.c(16);
        }

        int[][] var5 = new int[this.j + 1][];
        var5[0] = var1;
        this.l.a(Lists.newArrayList(var5));
    }

    @Override
    public void a(bwq var1) {
        this.f();
        this.c();
        this.b(var1);
    }

    public void b(bwq var1) {
        int var2 = bby.D();
        bvn var3 = new bvn(var2, var2, true, 0, this.j);
        this.g.clear();
        this.e.clear();
        int var4 = Integer.MAX_VALUE;

        for (Entry var6 : this.f.entrySet()) {
            bwp var7 = new bwp((String)var6.getKey());
            bvv var8 = (bvv)var6.getValue();
            bwp var9 = this.a(var7, 0);

            try {
                bwo var10 = var1.a(var9);
                BufferedImage[] var11 = new BufferedImage[1 + this.j];
                var11[0] = ImageIO.read(var10.b());
                bxx var12 = (bxx)var10.a("texture");
                if (var12 != null) {
                    List var13 = var12.c();
                    if (!var13.isEmpty()) {
                        int var14 = var11[0].getWidth();
                        int var15 = var11[0].getHeight();
                        if (py.b(var14) != var14 || py.b(var15) != var15) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int var39 : var13) {
                        if (var39 > 0 && var39 < var11.length - 1 && var11[var39] == null) {
                            bwp var16 = this.a(var7, var39);

                            try {
                                var11[var39] = ImageIO.read(var1.a(var16).b());
                            } catch (IOException var21) {
                                d.error("Unable to load miplevel {} from: {}", var39, var16, var21);
                            }
                        }
                    }
                }

                bxp var37 = (bxp)var10.a("animation");
                var8.a(var11, var37, this.k > 1.0F);
            } catch (RuntimeException var22) {
                d.error("Unable to parse metadata from " + var9, var22);
                continue;
            } catch (IOException var23) {
                d.error("Using missing texture, unable to load " + var9, var23);
                continue;
            }

            var4 = Math.min(var4, Math.min(var8.a(), var8.b()));
            var3.a(var8);
        }

        int var24 = py.c(var4);
        if (var24 < this.j) {
            d.debug("{}: dropping miplevel from {} to {}, because of minTexel: {}", this.i, this.j, var24, var4);
            this.j = var24;
        }

        for (bvv var27 : this.f.values()) {
            try {
                var27.d(this.j);
            } catch (Throwable var20) {
                b var32 = b.a(var20, "Applying mipmap");
                j var34 = var32.a("Sprite being mipmapped");
                var34.a("Sprite name", new bvs(this, var27));
                var34.a("Sprite size", new bvt(this, var27));
                var34.a("Sprite frames", new bvu(this, var27));
                var34.a("Mipmap levels", this.j);
                throw new q(var32);
            }
        }

        this.l.d(this.j);
        var3.a(this.l);

        try {
            var3.c();
        } catch (bvq var19) {
            throw var19;
        }

        d.info("Created: {}x{} {}-atlas", var3.a(), var3.b(), this.i);
        bwa.a(this.b(), this.j, var3.a(), var3.b(), this.k);
        HashMap var26 = Maps.newHashMap(this.f);

        for (bvv var30 : var3.d()) {
            String var33 = var30.g();
            var26.remove(var33);
            this.g.put(var33, var30);

            try {
                bwa.a(var30.a(0), var30.a(), var30.b(), var30.h(), var30.i(), false, false);
            } catch (Throwable var18) {
                b var35 = b.a(var18, "Stitching texture atlas");
                j var36 = var35.a("Texture being stitched together");
                var36.a("Atlas path", this.i);
                var36.a("Sprite", var30);
                throw new q(var35);
            }

            if (var30.m()) {
                this.e.add(var30);
            } else {
                var30.l();
            }
        }

        for (bvv var31 : var26.values()) {
            var31.a(this.l);
        }
    }

    private bwp a(bwp var1, int var2) {
        return var2 == 0
            ? new bwp(var1.b(), String.format("%s/%s%s", this.i, var1.a(), ".png"))
            : new bwp(var1.b(), String.format("%s/mipmaps/%s.%d%s", this.i, var1.a(), var2, ".png"));
    }

    private void g() {
        this.f.clear();
        if (this.h == 0) {
            for (aju var2 : aju.c) {
                if (var2.o() != ayc.a) {
                    var2.a(this);
                }
            }

            bby.B().g.a(this);
            bte.a.a(this);
        }

        for (adm var4 : adm.e) {
            if (var4 != null && var4.d() == this.h) {
                var4.a(this);
            }
        }
    }

    public bvv b(String var1) {
        bvv var2 = (bvv)this.g.get(var1);
        if (var2 == null) {
            var2 = this.l;
        }

        return var2;
    }

    public void d() {
        bwa.b(this.b());

        for (bvv var2 : this.e) {
            var2.j();
        }
    }

    @Override
    public qu a(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }

        var1 = var1.replaceAll("\\\\", "/");
        bvv var2 = (bvv)this.f.get(var1);
        if (var2 == null) {
            if (this.h == 1) {
                if ("clock".equals(var1)) {
                    var2 = new bwd(var1);
                } else if ("compass".equals(var1)) {
                    var2 = new bwe(var1);
                } else {
                    var2 = new bvv(var1);
                }
            } else {
                var2 = new bvv(var1);
            }

            this.f.put(var1, var2);
        }

        return var2;
    }

    public int a() {
        return this.h;
    }

    @Override
    public void e() {
        this.d();
    }

    public void a(int var1) {
        this.j = var1;
    }

    public void b(int var1) {
        this.k = var1;
    }
}

