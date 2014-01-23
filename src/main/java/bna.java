import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bna implements Callable {
    bna(bmw var1) {
        this.a = var1;
    }

    public String a() {
        return bmw.c(this.a).H() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
    }
}

