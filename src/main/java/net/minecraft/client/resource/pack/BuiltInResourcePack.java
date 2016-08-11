package net.minecraft.client.resource.pack;

import com.google.common.base.CharMatcher;
import com.google.common.collect.ImmutableSet;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class BuiltInResourcePack implements ResourcePack {
    public static final Set<String> NAMESPACES = ImmutableSet.of("minecraft", "realms");
    private static final boolean f_71687997 = Utils.getOS() == Utils.OS.WINDOWS;
    private static final CharMatcher f_57496623 = CharMatcher.is('\\');
    private final AssetIndex assets;

    public BuiltInResourcePack(AssetIndex assetIndex) {
        this.assets = assetIndex;
    }

    @Override
    public InputStream getResource(Identifier identifier) throws IOException {
        InputStream inputStream = this.openResource(identifier);
        if (inputStream != null) {
            return inputStream;
        } else {
            InputStream inputStream2 = this.getAsset(identifier);
            if (inputStream2 != null) {
                return inputStream2;
            } else {
                throw new FileNotFoundException(identifier.getPath());
            }
        }
    }

    @Nullable
    public InputStream getAsset(Identifier identifier) throws FileNotFoundException {
        File file = this.assets.getFile(identifier);
        return file != null && file.isFile() ? new FileInputStream(file) : null;
    }

    @Nullable
    private InputStream openResource(Identifier identifier) {
        String string = "/assets/" + identifier.getNamespace() + "/" + identifier.getPath();

        try {
            URL uRL = BuiltInResourcePack.class.getResource(string);
            if (uRL != null) {
                String string2 = new File(uRL.getFile()).getCanonicalPath();
                if (f_71687997) {
                    string2 = f_57496623.replaceFrom(string2, '/');
                }

                if (string2.endsWith(string)) {
                    return BuiltInResourcePack.class.getResourceAsStream(string);
                }
            }

            return null;
        } catch (IOException iOException) {
            return BuiltInResourcePack.class.getResourceAsStream(string);
        }
    }

    @Override
    public boolean hasResource(Identifier identifier) {
        return this.openResource(identifier) != null || this.assets.hasFile(identifier);
    }

    @Override
    public Set<String> getNamespaces() {
        return NAMESPACES;
    }

    @Nullable
    @Override
    public <T extends ResourceMetadataSection> T getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string) throws IOException {
        try {
            InputStream inputStream = new FileInputStream(this.assets.getMetaFile());
            return CustomResourcePack.getMetadataSection(resourceMetadataSerializerRegistry, inputStream, string);
        } catch (RuntimeException runtimeException) {
            return null;
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        }
    }

    @Override
    public BufferedImage getIcon() throws IOException {
        return TextureUtil.readImage(BuiltInResourcePack.class.getResourceAsStream("/" + new Identifier("pack.png").getPath()));
    }

    @Override
    public String getName() {
        return "Default";
    }
}

