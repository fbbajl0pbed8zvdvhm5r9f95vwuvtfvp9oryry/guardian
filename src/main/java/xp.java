import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

class xp extends agz {
    xp(xo var1) {
        this.a = var1;
    }

    @Override
    public void f() {
        this.a.C().b(23, this.j());
        this.a.C().b(24, fw.a(this.i()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int g() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ByteBuf var1) {
        var1.writeInt(this.a.A());
    }

    @Override
    public cw e_() {
        return new cw(this.a.s, this.a.t + 0.5, this.a.u);
    }

    @Override
    public ahn d() {
        return this.a.o;
    }

    @Override
    public ru g_() {
        return this.a;
    }
}

