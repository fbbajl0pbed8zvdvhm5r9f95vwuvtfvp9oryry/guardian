import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsw extends bun {
    private static final bwp a = new bwp("textures/entity/spider/cave_spider.png");

    public bsw() {
        this.c *= 0.7F;
    }

    protected void a(xz var1, float var2) {
        GL11.glScalef(0.7F, 0.7F, 0.7F);
    }

    protected bwp a(xz var1) {
        return a;
    }
}

