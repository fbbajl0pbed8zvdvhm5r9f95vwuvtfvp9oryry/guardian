import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bxz implements byj {
    protected final bwp a;
    protected float b = 1.0F;
    protected float c = 1.0F;
    protected float d;
    protected float e;
    protected float f;
    protected boolean g = false;
    protected int h = 0;
    protected byk i = byk.b;

    protected bxz(bwp var1) {
        this.a = var1;
    }

    @Override
    public bwp b() {
        return this.a;
    }

    @Override
    public boolean c() {
        return this.g;
    }

    @Override
    public int d() {
        return this.h;
    }

    @Override
    public float e() {
        return this.b;
    }

    @Override
    public float f() {
        return this.c;
    }

    @Override
    public float g() {
        return this.d;
    }

    @Override
    public float h() {
        return this.e;
    }

    @Override
    public float i() {
        return this.f;
    }

    @Override
    public byk j() {
        return this.i;
    }
}

