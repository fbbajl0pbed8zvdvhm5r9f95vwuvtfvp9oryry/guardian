import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bha {
    public static final bha a = new bha();
    private Random b = new Random();
    private String[] c = "the elder scrolls klaatu berata niktu xyzzy bless curse light darkness fire air earth water hot dry cold wet ignite snuff embiggen twist shorten stretch fiddle destroy imbue galvanize enchant free limited range of towards inside sphere cube self other ball mental physical grow shrink demon elemental spirit animal creature beast humanoid undead fresh stale "
        .split(" ");

    private bha() {
    }

    public String a() {
        int var1 = this.b.nextInt(2) + 3;
        String var2 = "";

        for (int var3 = 0; var3 < var1; var3++) {
            if (var3 > 0) {
                var2 = var2 + " ";
            }

            var2 = var2 + this.c[this.b.nextInt(this.c.length)];
        }

        return var2;
    }

    public void a(long var1) {
        this.b.setSeed(var1);
    }
}

