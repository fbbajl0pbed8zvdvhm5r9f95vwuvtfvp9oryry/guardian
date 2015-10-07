package net.minecraft.client.render.platform;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class PngInfo {
    public final int width;
    public final int height;

    public PngInfo(InputStream inputStream) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        if (dataInputStream.readLong() != -8552249625308161526L) {
            throw new IOException("Bad PNG Signature");
        }

        if (dataInputStream.readInt() != 13) {
            throw new IOException("Bad length for IHDR chunk!");
        }

        if (dataInputStream.readInt() != 1229472850) {
            throw new IOException("Bad type for IHDR chunk!");
        }

        this.width = dataInputStream.readInt();
        this.height = dataInputStream.readInt();
        IOUtils.closeQuietly(dataInputStream);
    }

    public static PngInfo of(Resource resource) throws IOException {
        try {
            return new PngInfo(resource.asStream());
        } finally {
            IOUtils.closeQuietly(resource);
        }
    }
}

