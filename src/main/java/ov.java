public class ov extends oy {
    public ov(String var1, fv var2, pd var3) {
        super(var1, var2, var3);
    }

    public ov(String var1, fv var2) {
        super(var1, var2);
    }

    @Override
    public oy h() {
        super.h();
        pg.c.add(this);
        return this;
    }
}

