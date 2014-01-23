import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileProperty;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class go extends gf {
    private int a;
    private GameProfile b;
    private int c;
    private int d;
    private int e;
    private byte f;
    private byte g;
    private int h;
    private ta i;
    private List j;

    public go() {
    }

    public go(zh var1) {
        this.a = var1.A();
        this.b = var1.bK();
        this.c = py.c(var1.s * 32.0);
        this.d = py.c(var1.t * 32.0);
        this.e = py.c(var1.u * 32.0);
        this.f = (byte)(var1.y * 256.0F / 360.0F);
        this.g = (byte)(var1.z * 256.0F / 360.0F);
        ado var2 = var1.bm.j();
        this.h = var2 == null ? 0 : adm.b(var2.b());
        this.i = var1.C();
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = new GameProfile(var1.c(36), var1.c(16));
        int var2 = var1.b();

        for (int var3 = 0; var3 < var2; var3++) {
            String var4 = var1.c(32767);
            String var5 = var1.c(32767);
            String var6 = var1.c(32767);
            this.b.getProperties().put(var4, new ProfileProperty(var4, var5, var6));
        }

        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readInt();
        this.f = var1.readByte();
        this.g = var1.readByte();
        this.h = var1.readShort();
        this.j = ta.b(var1);
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.a(this.b.getId());
        var1.a(this.b.getName());
        var1.b(this.b.getProperties().size());

        for (ProfileProperty var3 : this.b.getProperties().values()) {
            var1.a(var3.getName());
            var1.a(var3.getValue());
            var1.a(var3.getSignature());
        }

        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeInt(this.e);
        var1.writeByte(this.f);
        var1.writeByte(this.g);
        var1.writeShort(this.h);
        this.i.a(var1);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public List c() {
        if (this.j == null) {
            this.j = this.i.c();
        }

        return this.j;
    }

    @Override
    public String b() {
        return String.format(
            "id=%d, gameProfile='%s', x=%.2f, y=%.2f, z=%.2f, carried=%d", this.a, this.b, this.c / 32.0F, this.d / 32.0F, this.e / 32.0F, this.h
        );
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public GameProfile e() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public int h() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public byte i() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public byte j() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public int k() {
        return this.h;
    }
}

