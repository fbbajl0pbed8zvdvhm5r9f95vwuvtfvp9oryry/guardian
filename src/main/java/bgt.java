import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgt extends bgh {
    private static final bwp u = new bwp("textures/gui/container/crafting_table.png");

    public bgt(zf var1, ahn var2) {
        this(var1, var2, cw.a);
    }

    public bgt(zf var1, ahn var2, cw var3) {
        super(new aap(var1, var2, var3));
    }

    @Override
    protected void b(int var1, int var2) {
        this.q.b(bxe.a("container.crafting"), 28, 6, 4210752);
        this.q.b(bxe.a("container.inventory"), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(u);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
    }
}

