import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bvh implements bvz {
    protected int a = -1;

    @Override
    public int b() {
        if (this.a == -1) {
            this.a = bwa.a();
        }

        return this.a;
    }

    public void c() {
        if (this.a != -1) {
            bwa.a(this.a);
            this.a = -1;
        }
    }
}

