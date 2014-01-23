public class je extends gf {
    private String a;

    public je() {
    }

    public je(String var1) {
        if (var1.length() > 100) {
            var1 = var1.substring(0, 100);
        }

        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(100);
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("message='%s'", this.a);
    }

    public String c() {
        return this.a;
    }
}

