import java.util.concurrent.Callable;

class aps implements Callable {
    aps(app var1) {
        this.a = var1;
    }

    public String a() {
        int var1 = this.a.b.g(this.a.c);
        if (var1 < 0) {
            return "Unknown? (Got " + var1 + ")";
        }

        String var2 = String.format("%4s", Integer.toBinaryString(var1)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var1, var2);
    }
}

