package net.minecraft.client.gui.screen.resourcepack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1659;
import net.minecraft.client.gui.screen.ResourcePackScreen;

@Environment(EnvType.CLIENT)
public class ResourcePackEntryWidget extends ResourcePackWidget {
    private final class_1659 field_7856;

    public ResourcePackEntryWidget(ResourcePackScreen var1, class_1659 var2) {
        super(var1);
        this.field_7856 = var2;
    }

    @Override
    protected void bindIcon() {
        this.field_7856.method_5911(this.client.getTextureManager());
    }

    @Override
    protected String getDescription() {
        return this.field_7856.method_5915();
    }

    @Override
    protected String getName() {
        return this.field_7856.method_5914();
    }

    public class_1659 method_6807() {
        return this.field_7856;
    }
}

