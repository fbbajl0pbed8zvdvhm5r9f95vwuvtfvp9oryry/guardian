import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bp extends v {
    private static final String[] a = new String[]{
        "hugeexplosion",
        "largeexplode",
        "fireworksSpark",
        "bubble",
        "suspended",
        "depthsuspend",
        "townaura",
        "crit",
        "magicCrit",
        "smoke",
        "mobSpell",
        "mobSpellAmbient",
        "spell",
        "instantSpell",
        "witchMagic",
        "note",
        "portal",
        "enchantmenttable",
        "explode",
        "flame",
        "lava",
        "footstep",
        "splash",
        "wake",
        "largesmoke",
        "cloud",
        "reddust",
        "snowballpoof",
        "dripWater",
        "dripLava",
        "snowshovel",
        "slime",
        "heart",
        "angryVillager",
        "happyVillager"
    };

    @Override
    public String c() {
        return "particle";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.particle.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 8) {
            double var3 = var1.e_().n();
            double var5 = var1.e_().o();
            double var7 = var1.e_().p();
            ru var9 = var1.g_();
            if (var9 != null) {
                var3 = var9.s;
                var5 = var9.t;
                var7 = var9.u;
            }

            if (var2.length > 9) {
                sr var10 = (sr)a(var1, var2[9], sr.class);
                if (var10 != null) {
                    var3 = var10.s;
                    var5 = var10.t;
                    var7 = var10.u;
                }
            }

            String var28 = var2[0];
            double var11 = (float)b(var3, var2[1], true);
            double var13 = (float)b(var5, var2[2], true);
            double var15 = (float)b(var7, var2[3], true);
            double var17 = (float)b(var2[4]);
            double var19 = (float)b(var2[5]);
            double var21 = (float)b(var2[6]);
            double var23 = (float)b(var2[7]);
            int var25 = 0;
            if (var2.length > 8) {
                var25 = a(var2[8], 0);
            }

            ahn var26 = var1.d();
            if (var26 instanceof nm) {
                nm var27 = (nm)var26;
                var27.a(var28, var11, var13, var15, var25, var17, var19, var21, var23);
                a(var1, "commands.particle.success", var28, Math.max(var25, 1));
            }
        } else {
            throw new cu("commands.particle.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 9) {
            return a(var2, MinecraftServer.H().E());
        } else {
            return var2.length == 1 ? a(var2, a) : null;
        }
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 9;
    }
}

