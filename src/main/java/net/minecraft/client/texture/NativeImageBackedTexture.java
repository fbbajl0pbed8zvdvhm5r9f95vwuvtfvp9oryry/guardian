package net.minecraft.client.texture;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class NativeImageBackedTexture extends AbstractTexture implements DynamicTexture {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Nullable
    private NativeImage image;

    public NativeImageBackedTexture(Supplier<String> supplier, NativeImage image) {
        this.image = image;
        this.field_56974 = new DrawableTexture(supplier, TextureType.RGBA8, this.image.getWidth(), this.image.getHeight(), 1);
        this.upload();
    }

    public NativeImageBackedTexture(String string, int i, int j, boolean bl) {
        this.image = new NativeImage(i, j, bl);
        this.field_56974 = new DrawableTexture(string, TextureType.RGBA8, this.image.getWidth(), this.image.getHeight(), 1);
    }

    public NativeImageBackedTexture(Supplier<String> supplier, int i, int j, boolean bl) {
        this.image = new NativeImage(i, j, bl);
        this.field_56974 = new DrawableTexture(supplier, TextureType.RGBA8, this.image.getWidth(), this.image.getHeight(), 1);
    }

    public void upload() {
        if (this.image != null && this.field_56974 != null) {
            this.field_56974.replaceImage(this.image);
        } else {
            LOGGER.warn("Trying to upload disposed texture {}", this.get().getDebugName());
        }
    }

    @Nullable
    public NativeImage getImage() {
        return this.image;
    }

    public void setImage(NativeImage image) {
        if (this.image != null) {
            this.image.close();
        }

        this.image = image;
    }

    @Override
    public void close() {
        if (this.image != null) {
            this.image.close();
            this.image = null;
        }

        super.close();
    }

    @Override
    public void save(Identifier id, Path path) throws IOException {
        if (this.image != null) {
            String string = id.toUnderscoreSeparatedString() + ".png";
            Path path2 = path.resolve(string);
            this.image.writeTo(path2);
        }
    }
}

