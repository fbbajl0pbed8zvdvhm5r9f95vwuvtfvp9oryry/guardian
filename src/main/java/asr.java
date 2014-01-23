import java.util.Random;

public abstract class asr {
    private final boolean a;

    public asr() {
        this(false);
    }

    public asr(boolean var1) {
        this.a = var1;
    }

    public abstract boolean a(ahn var1, Random random, cw comparable);

    public void e() {
    }

    protected void a(ahn var1, cw var2, aju var3) {
        this.a(var1, var2, var3, 0);
    }

    protected void a(ahn var1, cw var2, aju var3, int var4) {
        if (this.a) {
            var1.d(var2, var3, var4, 3);
        } else {
            var1.d(var2, var3, var4, 2);
        }
    }
}

