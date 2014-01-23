import java.util.concurrent.Callable;

class e implements Callable {
    e(b var1) {
        this.a = var1;
    }

    public String a() {
        return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    }
}

