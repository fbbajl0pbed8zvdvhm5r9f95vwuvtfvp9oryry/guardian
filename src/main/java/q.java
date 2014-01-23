public class q extends RuntimeException {
    private final b a;

    public q(b var1) {
        this.a = var1;
    }

    public b a() {
        return this.a;
    }

    @Override
    public Throwable getCause() {
        return this.a.b();
    }

    @Override
    public String getMessage() {
        return this.a.a();
    }
}

