import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class bm extends v {
    @Override
    public String c() {
        return "op";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.op.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.H().ag().a(var2[0]);
            a(var1, "commands.op.success", var2[0]);
        } else {
            throw new cu("commands.op.usage");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            String var3 = var2[var2.length - 1];
            ArrayList var4 = Lists.newArrayList();

            for (String var8 : MinecraftServer.H().E()) {
                if (!MinecraftServer.H().ag().d(var8) && a(var3, var8)) {
                    var4.add(var8);
                }
            }

            return var4;
        } else {
            return null;
        }
    }
}

