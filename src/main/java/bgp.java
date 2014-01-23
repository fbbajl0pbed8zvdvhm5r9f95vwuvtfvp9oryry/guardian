import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bgp extends bdj {
    private final boolean o;

    public bgp(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 23, 13, "");
        this.o = var4;
    }

    @Override
    public void a(bby var1, int var2, int var3) {
        if (this.m) {
            boolean var4 = var2 >= this.h && var3 >= this.i && var2 < this.h + this.f && var3 < this.i + this.g;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var1.P().a(bgo.g());
            byte var5 = 0;
            short var6 = 192;
            if (var4) {
                var5 += 23;
            }

            if (!this.o) {
                var6 += 13;
            }

            this.b(this.h, this.i, var5, var6, 23, 13);
        }
    }
}

