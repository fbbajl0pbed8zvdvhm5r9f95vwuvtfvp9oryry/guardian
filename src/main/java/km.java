import com.mojang.authlib.GameProfile;

public class km extends gf {
    private GameProfile a;

    public km() {
    }

    public km(GameProfile var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = new GameProfile(null, var1.c(16));
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a.getName());
    }

    public void a(kl var1) {
        var1.a(this);
    }

    public GameProfile c() {
        return this.a;
    }
}

