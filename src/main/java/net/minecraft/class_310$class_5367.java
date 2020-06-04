package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ServerResourceManager;
import net.minecraft.world.SaveProperties;

@Environment(EnvType.CLIENT)
public final class class_310$class_5367 implements AutoCloseable {
    private final ResourcePackManager<ResourcePackProfile> field_25439;
    private final ServerResourceManager field_25440;
    private final SaveProperties field_25441;

    private class_310$class_5367(
        ResourcePackManager<ResourcePackProfile> resourcePackManager, ServerResourceManager serverResourceManager, SaveProperties saveProperties
    ) {
        this.field_25439 = resourcePackManager;
        this.field_25440 = serverResourceManager;
        this.field_25441 = saveProperties;
    }

    public ResourcePackManager<ResourcePackProfile> method_29612() {
        return this.field_25439;
    }

    public ServerResourceManager method_29613() {
        return this.field_25440;
    }

    public SaveProperties method_29614() {
        return this.field_25441;
    }

    @Override
    public void close() {
        this.field_25439.close();
        this.field_25440.close();
    }
}

