import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class arn implements arf, bbc {
    private static final Logger a = LogManager.getLogger();
    private List b = Lists.newArrayList();
    private Set c = Sets.newHashSet();
    private Object d = new Object();
    private final File e;

    public arn(File var1) {
        this.e = var1;
    }

    @Override
    public aqz a(ahn var1, int var2, int var3) {
        ea var4 = null;
        ahg var5 = new ahg(var2, var3);
        synchronized (this.d) {
            if (this.c.contains(var5)) {
                for (int var7 = 0; var7 < this.b.size(); var7++) {
                    if (((aro)this.b.get(var7)).a.equals(var5)) {
                        var4 = ((aro)this.b.get(var7)).b;
                        break;
                    }
                }
            }
        }

        if (var4 == null) {
            DataInputStream var10 = arm.c(this.e, var2, var3);
            if (var10 == null) {
                return null;
            }

            var4 = em.a(var10);
        }

        return this.a(var1, var2, var3, var4);
    }

    protected aqz a(ahn var1, int var2, int var3, ea var4) {
        if (!var4.b("Level", 10)) {
            a.error("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
            return null;
        }

        if (!var4.m("Level").b("Sections", 9)) {
            a.error("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
        }

        aqz var5 = this.a(var1, var4.m("Level"));
        if (!var5.a(var2, var3)) {
            a.error(
                "Chunk file at "
                    + var2
                    + ","
                    + var3
                    + " is in the wrong location; relocating. (Expected "
                    + var2
                    + ", "
                    + var3
                    + ", got "
                    + var5.a
                    + ", "
                    + var5.b
                    + ")"
            );
            var4.a("xPos", var2);
            var4.a("zPos", var3);
            var5 = this.a(var1, var4.m("Level"));
        }

        return var5;
    }

    @Override
    public void a(ahn var1, aqz var2) {
        var1.H();

        try {
            ea var3 = new ea();
            ea var4 = new ea();
            var3.a("Level", var4);
            this.a(var2, var1, var4);
            this.a(var2.j(), var3);
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    protected void a(ahg var1, ea var2) {
        synchronized (this.d) {
            if (this.c.contains(var1)) {
                for (int var4 = 0; var4 < this.b.size(); var4++) {
                    if (((aro)this.b.get(var4)).a.equals(var1)) {
                        this.b.set(var4, new aro(var1, var2));
                        return;
                    }
                }
            }

            this.b.add(new aro(var1, var2));
            this.c.add(var1);
            bbb.a.a(this);
        }
    }

    @Override
    public boolean c() {
        aro var1 = null;
        synchronized (this.d) {
            if (this.b.isEmpty()) {
                return false;
            }

            var1 = (aro)this.b.remove(0);
            this.c.remove(var1.a);
        }

        if (var1 != null) {
            try {
                this.a(var1);
            } catch (Exception var4) {
                var4.printStackTrace();
            }
        }

        return true;
    }

    private void a(aro var1) {
        DataOutputStream var2 = arm.d(this.e, var1.a.a, var1.a.b);
        em.a(var1.b, var2);
        var2.close();
    }

    @Override
    public void b(ahn var1, aqz var2) {
    }

    @Override
    public void a() {
    }

    @Override
    public void b() {
        while (this.c()) {
        }
    }

    private void a(aqz var1, ahn var2, ea var3) {
        var3.a("V", (byte)1);
        var3.a("xPos", var1.a);
        var3.a("zPos", var1.b);
        var3.a("LastUpdate", var2.J());
        var3.a("HeightMap", var1.q());
        var3.a("TerrainPopulated", var1.t());
        var3.a("LightPopulated", var1.u());
        var3.a("InhabitedTime", var1.w());
        arc[] var4 = var1.h();
        ei var5 = new ei();
        boolean var6 = !var2.s.p();

        for (arc var10 : var4) {
            if (var10 != null) {
                ea var11 = new ea();
                var11.a("Y", (byte)(var10.d() >> 4 & 0xFF));
                var11.a("Blocks", var10.g());
                if (var10.i() != null) {
                    var11.a("Add", var10.i().b());
                }

                var11.a("Data", var10.j().b());
                var11.a("BlockLight", var10.k().b());
                if (var6) {
                    var11.a("SkyLight", var10.l().b());
                } else {
                    var11.a("SkyLight", new byte[var10.k().b().length]);
                }

                var5.a(var11);
            }
        }

        var3.a("Sections", var5);
        var3.a("Biomes", var1.k());
        var1.g(false);
        ei var17 = new ei();

        for (int var18 = 0; var18 < var1.s().length; var18++) {
            for (ru var23 : var1.s()[var18]) {
                ea var26 = new ea();
                if (var23.d(var26)) {
                    var1.g(true);
                    var17.a(var26);
                }
            }
        }

        var3.a("Entities", var17);
        ei var19 = new ei();

        for (app var24 : var1.r().values()) {
            ea var27 = new ea();
            var24.b(var27);
            var19.a(var27);
        }

        var3.a("TileEntities", var19);
        List var22 = var2.a(var1, false);
        if (var22 != null) {
            long var25 = var2.J();
            ei var12 = new ei();

            for (aid var14 : var22) {
                ea var15 = new ea();
                String var16 = aju.c.c(var14.a());
                var15.a("i", var16 == null ? "" : var16);
                var15.a("x", var14.a.n());
                var15.a("y", var14.a.o());
                var15.a("z", var14.a.p());
                var15.a("t", (int)(var14.b - var25));
                var15.a("p", var14.c);
                var12.a(var15);
            }

            var3.a("TileTicks", var12);
        }
    }

    private aqz a(ahn var1, ea var2) {
        int var3 = var2.f("xPos");
        int var4 = var2.f("zPos");
        aqz var5 = new aqz(var1, var3, var4);
        var5.a(var2.l("HeightMap"));
        var5.d(var2.n("TerrainPopulated"));
        var5.e(var2.n("LightPopulated"));
        var5.c(var2.g("InhabitedTime"));
        ei var6 = var2.c("Sections", 10);
        byte var7 = 16;
        arc[] var8 = new arc[var7];
        boolean var9 = !var1.s.p();

        for (int var10 = 0; var10 < var6.c(); var10++) {
            ea var11 = var6.b(var10);
            byte var12 = var11.d("Y");
            arc var13 = new arc(var12 << 4, var9);
            var13.a(var11.k("Blocks"));
            if (var11.b("Add", 7)) {
                var13.a(new aqx(var11.k("Add"), 4));
            }

            var13.b(new aqx(var11.k("Data"), 4));
            var13.c(new aqx(var11.k("BlockLight"), 4));
            if (var9) {
                var13.d(new aqx(var11.k("SkyLight"), 4));
            }

            var13.e();
            var8[var12] = var13;
        }

        var5.a(var8);
        if (var2.b("Biomes", 7)) {
            var5.a(var2.k("Biomes"));
        }

        ei var17 = var2.c("Entities", 10);
        if (var17 != null) {
            for (int var18 = 0; var18 < var17.c(); var18++) {
                ea var20 = var17.b(var18);
                ru var23 = sc.a(var20, var1);
                var5.g(true);
                if (var23 != null) {
                    var5.a(var23);
                    ru var14 = var23;

                    for (ea var15 = var20; var15.b("Riding", 10); var15 = var15.m("Riding")) {
                        ru var16 = sc.a(var15.m("Riding"), var1);
                        if (var16 != null) {
                            var5.a(var16);
                            var14.a(var16);
                        }

                        var14 = var16;
                    }
                }
            }
        }

        ei var19 = var2.c("TileEntities", 10);
        if (var19 != null) {
            for (int var21 = 0; var21 < var19.c(); var21++) {
                ea var24 = var19.b(var21);
                app var26 = app.c(var24);
                if (var26 != null) {
                    var5.a(var26);
                }
            }
        }

        if (var2.b("TileTicks", 9)) {
            ei var22 = var2.c("TileTicks", 10);
            if (var22 != null) {
                for (int var25 = 0; var25 < var22.c(); var25++) {
                    ea var27 = var22.b(var25);
                    aju var28;
                    if (var27.b("i", 8)) {
                        var28 = aju.b(var27.j("i"));
                    } else {
                        var28 = aju.e(var27.f("i"));
                    }

                    var1.b(new cw(var27.f("x"), var27.f("y"), var27.f("z")), var28, var27.f("t"), var27.f("p"));
                }
            }
        }

        return var5;
    }
}

