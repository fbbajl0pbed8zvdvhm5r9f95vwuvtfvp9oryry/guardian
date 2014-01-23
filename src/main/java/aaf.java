class aaf extends rb {
    aaf(aae var1, String var2, boolean var3, int var4) {
        super(var2, var3, var4);
        this.a = var1;
    }

    @Override
    public void f() {
        super.f();
        this.a.a(this);
    }
}

