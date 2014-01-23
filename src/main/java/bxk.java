import com.google.gson.JsonDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface bxk extends JsonDeserializer {
    String a();
}

