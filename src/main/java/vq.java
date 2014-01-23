public class vq extends vn {
    private tc a;

    public vq(tc var1, Class var2, int var3, boolean var4) {
        super(var1, var2, var3, var4);
        this.a = var1;
    }

    @Override
    public boolean a() {
        return !this.a.ca() && super.a();
    }
}

