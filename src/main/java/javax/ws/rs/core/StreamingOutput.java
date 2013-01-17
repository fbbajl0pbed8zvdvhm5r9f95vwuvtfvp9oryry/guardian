package javax.ws.rs.core;

import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface StreamingOutput {
    void write(OutputStream outputStream);
}

