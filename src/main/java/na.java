import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

@Environment(EnvType.SERVER)
public class na implements CommandSource {
    public static final na a = new na();
    private StringBuffer b = new StringBuffer();

    public void e() {
        this.b.setLength(0);
    }

    public String f() {
        return this.b.toString();
    }

    @Override
    public String getName() {
        return "Rcon";
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    @Override
    public void sendMessage(Text var1) {
        this.b.append(var1.toString());
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(0, 0, 0);
    }

    @Override
    public World getCommandSourceWorld() {
        return MinecraftServer.getInstance().getCommandSourceWorld();
    }
}

