import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btm extends bub {
    private static final Map a = Maps.newHashMap();
    private static final bwp e = new bwp("textures/entity/horse/horse_white.png");
    private static final bwp f = new bwp("textures/entity/horse/mule.png");
    private static final bwp g = new bwp("textures/entity/horse/donkey.png");
    private static final bwp j = new bwp("textures/entity/horse/horse_zombie.png");
    private static final bwp k = new bwp("textures/entity/horse/horse_skeleton.png");

    public btm(blb var1, float var2) {
        super(var1, var2);
    }

    protected void a(wh var1, float var2) {
        float var3 = 1.0F;
        int var4 = var1.ca();
        if (var4 == 1) {
            var3 *= 0.87F;
        } else if (var4 == 2) {
            var3 *= 0.92F;
        }

        GL11.glScalef(var3, var3, var3);
        super.a(var1, var2);
    }

    protected bwp a(wh var1) {
        if (!var1.cy()) {
            switch (var1.ca()) {
                case 0:
                default:
                    return e;
                case 1:
                    return g;
                case 2:
                    return f;
                case 3:
                    return j;
                case 4:
                    return k;
            }
        } else {
            return this.b(var1);
        }
    }

    private bwp b(wh var1) {
        String var2 = var1.cz();
        bwp var3 = (bwp)a.get(var2);
        if (var3 == null) {
            var3 = new bwp(var2);
            bby.B().P().a(var3, new bvl(var1.cA()));
            a.put(var2, var3);
        }

        return var3;
    }
}

