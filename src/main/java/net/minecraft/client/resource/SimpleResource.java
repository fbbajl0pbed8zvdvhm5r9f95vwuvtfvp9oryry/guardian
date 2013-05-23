package net.minecraft.client.resource;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleResource implements Resource {
    private final Identifier location;
    private final InputStream resource;
    private final InputStream metadata;

    public SimpleResource(Identifier var1, InputStream var2, InputStream var3) {
        this.location = var1;
        this.resource = var2;
        this.metadata = var3;
    }

    @Override
    public InputStream asStream() {
        return this.resource;
    }

    @Override
    public boolean hasMetadata() {
        return this.metadata != null;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof SimpleResource) {
            SimpleResource var2 = (SimpleResource)var1;
            return this.location != null ? this.location.equals(var2.location) : var2.location == null;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.location == null ? 0 : this.location.hashCode();
    }
}

