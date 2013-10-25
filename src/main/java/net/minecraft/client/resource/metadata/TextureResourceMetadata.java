package net.minecraft.client.resource.metadata;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;

@Environment(EnvType.CLIENT)
public class TextureResourceMetadata implements ResourceMetadataProvider {
    private final boolean field_6674;
    private final boolean field_6675;
    private final List field_8134;

    public TextureResourceMetadata(boolean var1, boolean var2, List var3) {
        this.field_6674 = var1;
        this.field_6675 = var2;
        this.field_8134 = var3;
    }

    public boolean method_5980() {
        return this.field_6674;
    }

    public boolean method_5981() {
        return this.field_6675;
    }

    public List method_7049() {
        return Collections.unmodifiableList(this.field_8134);
    }
}

