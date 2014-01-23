import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwl implements bwr {
    private static final bwp a = new bwp("textures/colormap/foliage.png");

    @Override
    public void a(bwq var1) {
        try {
            ahj.a(bwa.a(var1, a));
        } catch (IOException var3) {
        }
    }
}

