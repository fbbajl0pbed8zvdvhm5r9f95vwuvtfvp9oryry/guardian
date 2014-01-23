import org.apache.commons.lang3.StringUtils;

public class jd extends gf {
    private String a;

    public jd() {
    }

    public jd(String var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(32767);
    }

    @Override
    public void b(fk var1) {
        var1.a(StringUtils.substring(this.a, 0, 32767));
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public String c() {
        return this.a;
    }

    @Override
    public String b() {
        return String.format("message='%s'", this.a);
    }
}

