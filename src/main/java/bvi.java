import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bvi extends bvh {
    private final int[] b;
    private final int c;
    private final int d;

    public bvi(BufferedImage var1) {
        this(var1.getWidth(), var1.getHeight());
        var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), this.b, 0, var1.getWidth());
        this.a();
    }

    public bvi(int var1, int var2) {
        this.c = var1;
        this.d = var2;
        this.b = new int[var1 * var2];
        bwa.a(this.b(), var1, var2);
    }

    @Override
    public void a(bwq var1) {
    }

    public void a() {
        bwa.a(this.b(), this.b, this.c, this.d);
    }

    public int[] d() {
        return this.b;
    }
}

