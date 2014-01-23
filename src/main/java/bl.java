import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class bl extends v {
    @Override
    public String c() {
        return "tellraw";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.tellraw.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu("commands.tellraw.usage");
        }

        np var3 = a(var1, var2[0]);
        String var4 = a(var2, 1);

        try {
            fv var5 = fw.a(var4);
            var3.a(var5);
        } catch (JsonParseException var6) {
            throw new cr("commands.tellraw.jsonException", ExceptionUtils.getRootCause(var6).getMessage());
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, MinecraftServer.H().E()) : null;
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

