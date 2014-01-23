import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class bcp {
    public static boolean a() {
        return GLContext.getCapabilities().GL_ARB_occlusion_query;
    }
}

