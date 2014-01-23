import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bxc extends MinecraftProfileTexture {
    bxc(bxb var1, String var2, GameProfile var3) {
        super(var2);
        this.b = var1;
        this.a = var3;
    }

    @Override
    public String getHash() {
        return "legacy-skin-" + this.a.getName();
    }
}

