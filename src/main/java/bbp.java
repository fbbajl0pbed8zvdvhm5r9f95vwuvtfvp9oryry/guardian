import java.util.List;

public class bbp implements bbr {
    private final String g;

    public bbp(String var1) {
        this.g = var1;
        bbr.a.put(var1, this);
    }

    @Override
    public String a() {
        return this.g;
    }

    @Override
    public int a(List var1) {
        return 0;
    }

    @Override
    public boolean b() {
        return false;
    }
}

