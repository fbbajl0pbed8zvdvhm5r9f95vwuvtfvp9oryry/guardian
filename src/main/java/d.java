import java.util.concurrent.Callable;

class d implements Callable {
    d(b var1) {
        this.a = var1;
    }

    public String a() {
        return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    }
}

