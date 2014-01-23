import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

class apx extends agz {
    apx(apw var1) {
        this.a = var1;
    }

    @Override
    public cw e_() {
        return this.a.c;
    }

    @Override
    public ahn d() {
        return this.a.aG();
    }

    @Override
    public void a(String var1) {
        super.a(var1);
        this.a.f();
    }

    @Override
    public void f() {
        this.a.aG().i(this.a.c);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int g() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ByteBuf var1) {
        var1.writeInt(this.a.c.n());
        var1.writeInt(this.a.c.o());
        var1.writeInt(this.a.c.p());
    }

    @Override
    public ru g_() {
        return null;
    }
}

