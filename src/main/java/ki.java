import com.mojang.authlib.GameProfile;

public class ki extends gf {
    private GameProfile a;

    public ki() {
    }

    public ki(GameProfile var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        String var2 = var1.c(36);
        String var3 = var1.c(16);
        this.a = new GameProfile(var2, var3);
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a.getId());
        var1.a(this.a.getName());
    }

    public void a(kh var1) {
        var1.a(this);
    }

    @Override
    public boolean a() {
        return true;
    }
}

