import java.util.Vector;
import javax.swing.JList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.Tickable;

@Environment(EnvType.SERVER)
public class jc extends JList implements Tickable {
    private MinecraftServer a;
    private int b;

    public jc(MinecraftServer var1) {
        this.a = var1;
        var1.a(this);
    }

    @Override
    public void tick() {
        if (this.b++ % 20 == 0) {
            Vector var1 = new Vector();

            for (int var2 = 0; var2 < this.a.getPlayerManager().players.size(); var2++) {
                var1.add(((ServerPlayerEntity)this.a.getPlayerManager().players.get(var2)).getCommandSourceName());
            }

            this.setListData(var1);
        }
    }
}

