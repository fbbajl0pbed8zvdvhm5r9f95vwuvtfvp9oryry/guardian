package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class AvailableResourcePackListWidget extends ResourcePackListWidget {
    public AvailableResourcePackListWidget(MinecraftClient var1, int var2, int var3, List var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    protected String getTitle() {
        return I18n.translate("resourcePack.available.title");
    }
}

