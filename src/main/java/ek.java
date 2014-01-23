public class ek {
    public static final ek a = new el(0);
    private int b;
    private int c;

    public ek(int var1) {
        this.b = var1;
    }

    public void a(int var1) {
        this.c += var1 / 8;
        if (this.c > this.b) {
            throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + this.c + "bytes where max allowed: " + this.b);
        }
    }
}

