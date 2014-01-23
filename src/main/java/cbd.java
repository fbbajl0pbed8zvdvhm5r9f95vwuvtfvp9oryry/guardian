import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cbd extends Exception {
    public final int a;
    public final String b;
    public final int c;
    public final String d;

    public cbd(int var1, String var2, int var3, String var4) {
        super(var2);
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public String toString() {
        return this.c != -1 ? "Realms ( ErrorCode: " + this.c + " ): " + this.d : "Realms: " + this.b;
    }
}

