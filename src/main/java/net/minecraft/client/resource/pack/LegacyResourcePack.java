package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LegacyResourcePack implements ResourcePack {
    private final ResourcePack pack;

    public LegacyResourcePack(ResourcePack resourcePack) {
        this.pack = resourcePack;
    }

    @Override
    public InputStream getResource(Identifier identifier) throws IOException {
        return this.pack.getResource(this.fixId(identifier));
    }

    private Identifier fixId(Identifier identifier) {
        String string = identifier.getPath();
        if (!"lang/swg_de.lang".equals(string) && string.startsWith("lang/") && string.endsWith(".lang")) {
            int i = string.indexOf(95);
            if (i != -1) {
                final String string2 = string.substring(0, i + 1) + string.substring(i + 1, string.indexOf(46, i)).toUpperCase() + ".lang";
                return new Identifier(identifier.getNamespace(), "") {
                    @Override
                    public String getPath() {
                        return string2;
                    }
                };
            }
        }

        return identifier;
    }

    @Override
    public boolean hasResource(Identifier identifier) {
        return this.pack.hasResource(this.fixId(identifier));
    }

    @Override
    public Set<String> getNamespaces() {
        return this.pack.getNamespaces();
    }

    @Nullable
    @Override
    public <T extends ResourceMetadataSection> T getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string) throws IOException {
        return this.pack.getMetadataSection(resourceMetadataSerializerRegistry, string);
    }

    @Override
    public BufferedImage getIcon() throws IOException {
        return this.pack.getIcon();
    }

    @Override
    public String getName() {
        return this.pack.getName();
    }
}

