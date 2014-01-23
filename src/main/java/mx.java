import java.util.Vector;
import javax.swing.JList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.SERVER)
public class mx extends JList implements mk {
    private MinecraftServer a;
    private int b;

    public mx(MinecraftServer var1) {
        this.a = var1;
        var1.a(this);
    }

    @Override
    public void a() {
        if (this.b++ % 20 == 0) {
            Vector var1 = new Vector();

            for (int var2 = 0; var2 < this.a.ag().a.size(); var2++) {
                var1.add(((np)this.a.ag().a.get(var2)).b_());
            }

            this.setListData(var1);
        }
    }
}

