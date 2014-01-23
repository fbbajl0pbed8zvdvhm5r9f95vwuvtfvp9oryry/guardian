import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bhh extends bdj {
    private final boolean o;

    public bhh(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 12, 19, "");
        this.o = var4;
    }

    @Override
    public void a(bby var1, int var2, int var3) {
        if (this.m) {
            var1.P().a(bhg.h());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.h && var3 >= this.i && var2 < this.h + this.f && var3 < this.i + this.g;
            int var5 = 0;
            int var6 = 176;
            if (!this.l) {
                var6 += this.f * 2;
            } else if (var4) {
                var6 += this.f;
            }

            if (!this.o) {
                var5 += this.g;
            }

            this.b(this.h, this.i, var6, var5, this.f, this.g);
        }
    }
}

