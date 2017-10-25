package net.minecraft.resource.pack.metadata;

import net.minecraft.client.resource.metadata.serializer.PackMetadataSerializer;
import net.minecraft.text.Text;

public class PackMetadataSection {
    public static final PackMetadataSerializer SERIALIZER = new PackMetadataSerializer();
    private final Text description;
    private final int format;

    public PackMetadataSection(Text text, int i) {
        this.description = text;
        this.format = i;
    }

    public Text getDescription() {
        return this.description;
    }

    public int getFormat() {
        return this.format;
    }
}

