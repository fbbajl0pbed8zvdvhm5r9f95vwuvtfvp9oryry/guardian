import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jl extends gf {
    private int a;

    public jl() {
    }

    @Environment(EnvType.CLIENT)
    public jl(int var1) {
        this.a = var1;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
    }
}

