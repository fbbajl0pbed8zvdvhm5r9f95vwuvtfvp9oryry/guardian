import com.mojang.authlib.GameProfile;
import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bym extends mg {
    private ea d;

    public bym(byn var1) {
        super(var1);
        this.a(10);
    }

    @Override
    protected void b(np var1) {
        if (var1.b_().equals(this.s().L())) {
            this.d = new ea();
            var1.e(this.d);
        }

        super.b(var1);
    }

    @Override
    public String a(SocketAddress var1, GameProfile var2) {
        return var2.getName().equalsIgnoreCase(this.s().L()) && this.e(var2.getName()) != null ? "That name is already taken." : super.a(var1, var2);
    }

    public byn s() {
        return (byn)super.p();
    }

    @Override
    public ea q() {
        return this.d;
    }
}

