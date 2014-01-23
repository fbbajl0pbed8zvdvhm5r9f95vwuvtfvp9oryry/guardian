import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.tuple.Pair;

@Environment(EnvType.CLIENT)
public abstract class bov extends zh {
    public static final bwp a = new bwp("textures/entity/steve.png");
    private bwp b;
    private bwp c;
    private bvj d;
    private bvj e;

    public bov(ahn var1, GameProfile var2) {
        super(var1, var2);
        String var3 = this.b_();
        if (!var3.isEmpty()) {
            bxb var4 = bby.B().ac();
            Map var5 = var4.a(var2);
            Pair var6 = var4.a((MinecraftProfileTexture)var5.get(Type.SKIN), Type.SKIN);
            Pair var7 = var4.a((MinecraftProfileTexture)var5.get(Type.CAPE), Type.CAPE);
            this.b = (bwp)var6.getLeft();
            this.d = (bvj)var6.getRight();
            this.c = (bwp)var7.getLeft();
            this.e = (bvj)var7.getRight();
        }
    }

    public boolean a() {
        return this.e != null && this.e.d();
    }

    public boolean b() {
        return this.d.d();
    }

    public bwp f() {
        return this.b;
    }

    public bwp k() {
        return this.c;
    }

    public static bvj a(bwp var0, String var1) {
        return a(var0, var1, a, new bpr());
    }

    private static bvj a(bwp var0, String var1, bwp var2, bpm var3) {
        bvx var4 = bby.B().P();
        bvz var5 = var4.b(var0);
        if (var5 == null) {
            var5 = new bvj(null, a(var1), var2, var3);
            var4.a(var0, var5);
        }

        return (bvj)var5;
    }

    public static String a(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", qe.a(var0));
    }

    public static String b(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftCloaks/%s.png", qe.a(var0));
    }

    public static bwp c(String var0) {
        return new bwp("skins/" + qe.a(var0));
    }

    public static bwp d(String var0) {
        return new bwp("skull/" + qe.a(var0));
    }
}

