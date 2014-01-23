import java.util.concurrent.Callable;

final class k implements Callable {
    k(int var1, aju var2) {
        this.a = var1;
        this.b = var2;
    }

    public String a() {
        try {
            return String.format("ID #%d (%s // %s)", this.a, this.b.a(), this.b.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.a;
        }
    }
}

