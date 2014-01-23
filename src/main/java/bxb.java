import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.tuple.Pair;

@Environment(EnvType.CLIENT)
public class bxb {
    public static final bwp a = new bwp("textures/entity/steve.png");
    private final bvx b;
    private final File c;
    private final MinecraftSessionService d;

    public bxb(bvx var1, File var2, MinecraftSessionService var3) {
        this.b = var1;
        this.c = var2;
        this.d = var3;
    }

    public Pair a(MinecraftProfileTexture var1, Type var2) {
        if (var1 == null) {
            return Pair.of(a, null);
        }

        bwp var3 = new bwp("skins/" + var1.getHash());
        bvz var4 = this.b.b(var3);
        if (var4 != null) {
            return Pair.of(var3, (bvj)var4);
        }

        File var5 = new File(this.c, var1.getHash().substring(0, 2));
        File var6 = new File(var5, var1.getHash());
        bpr var7 = var2 == Type.SKIN ? new bpr() : null;
        bvj var8 = new bvj(var6, var1.getUrl(), a, var7);
        this.b.a(var3, var8);
        return Pair.of(var3, var8);
    }

    public Map a(GameProfile var1) {
        Map var2 = this.d.getTextures(var1);
        if (var2.isEmpty()) {
            var2.put(Type.SKIN, new bxc(this, bov.a(var1.getName()), var1));
            var2.put(Type.CAPE, new bxd(this, bov.b(var1.getName()), var1));
        }

        return var2;
    }
}

