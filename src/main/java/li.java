import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_75791876;

@Environment(EnvType.SERVER)
class li implements Callable {
    li(C_75791876 var1) {
        this.a = var1;
    }

    public String a() {
        return "Dedicated Server (map_server.txt)";
    }
}

