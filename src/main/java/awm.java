import java.util.concurrent.Callable;

class awm implements Callable {
    awm(awl var1, int var2, int var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    public String a() {
        return this.c.a(this.a, this.b) ? "True" : "False";
    }
}

