import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bli {
    public float n;
    public boolean o;
    public List p = Lists.newArrayList();
    public boolean q = true;
    private Map a = Maps.newHashMap();
    public int r = 64;
    public int s = 32;

    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
    }

    public void a(sr var1, float var2, float var3, float var4) {
    }

    public bmo a(Random var1) {
        return (bmo)this.p.get(var1.nextInt(this.p.size()));
    }

    protected void a(String var1, int var2, int var3) {
        this.a.put(var1, new bmp(var2, var3));
    }

    public bmp a(String var1) {
        return (bmp)this.a.get(var1);
    }

    public static void a(bmo var0, bmo var1) {
        var1.f = var0.f;
        var1.g = var0.g;
        var1.h = var0.h;
        var1.c = var0.c;
        var1.d = var0.d;
        var1.e = var0.e;
    }
}

