import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;

@Environment(EnvType.CLIENT)
class byp implements Callable {
    byp(byn var1) {
        this.a = var1;
    }

    public String a() {
        String var1 = ClientBrandRetriever.getClientModName();
        if (!var1.equals("vanilla")) {
            return "Definitely; Client brand changed to '" + var1 + "'";
        } else {
            var1 = this.a.getServerModName();
            if (!var1.equals("vanilla")) {
                return "Definitely; Server brand changed to '" + var1 + "'";
            } else {
                return bby.class.getSigners() == null
                    ? "Very likely; Jar signature invalidated"
                    : "Probably not. Jar signature remains and both client + server brands are untouched.";
            }
        }
    }
}

