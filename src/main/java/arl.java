import java.io.ByteArrayOutputStream;

class arl extends ByteArrayOutputStream {
    private int b;
    private int c;

    public arl(ark var1, int var2, int var3) {
        super(8096);
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void close() {
        this.a.a(this.b, this.c, this.buf, this.count);
    }
}

