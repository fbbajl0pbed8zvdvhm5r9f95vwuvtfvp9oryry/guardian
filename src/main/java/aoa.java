import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class aoa extends aju {
    @Environment(EnvType.CLIENT)
    protected qu N;

    protected aoa(ayc var1) {
        super(var1);
    }

    @Override
    public int b() {
        return 31;
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = var7 & 3;
        byte var9 = 0;
        switch (var3) {
            case c:
            case d:
                var9 = 8;
                break;
            case f:
            case e:
                var9 = 4;
                break;
            case b:
            case a:
                var9 = 0;
        }

        return var8 | var9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        int var3 = var2 & 12;
        int var4 = var2 & 3;
        if (var3 != 0 || var1 != de.b && var1 != de.a) {
            if (var3 != 4 || var1 != de.f && var1 != de.e) {
                return var3 != 8 || var1 != de.c && var1 != de.d ? this.b(var4) : this.d(var4);
            } else {
                return this.d(var4);
            }
        } else {
            return this.d(var4);
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract qu b(int i);

    @Environment(EnvType.CLIENT)
    protected qu d(int var1) {
        return this.N;
    }

    @Override
    public int a(int var1) {
        return var1 & 3;
    }

    public int j(int var1) {
        return var1 & 3;
    }

    @Override
    protected ado i(int var1) {
        return new ado(adm.a(this), 1, this.j(var1));
    }
}

