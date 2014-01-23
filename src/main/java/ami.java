public class ami extends app {
    private ado a;

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("RecordItem", 10)) {
            this.a(ado.a(var1.m("RecordItem")));
        } else if (var1.f("Record") > 0) {
            this.a(new ado(adm.d(var1.f("Record")), 1, 0));
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.a() != null) {
            var1.a("RecordItem", this.a().b(new ea()));
        }
    }

    public ado a() {
        return this.a;
    }

    public void a(ado var1) {
        this.a = var1;
        this.f();
    }
}

