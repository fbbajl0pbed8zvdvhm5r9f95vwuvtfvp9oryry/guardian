import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class boe implements Callable {
    boe(boc var1, int var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        if (this.a == 0) {
            return "MISC_TEXTURE";
        } else if (this.a == 1) {
            return "TERRAIN_TEXTURE";
        } else if (this.a == 2) {
            return "ITEM_TEXTURE";
        } else {
            return this.a == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.a;
        }
    }
}

