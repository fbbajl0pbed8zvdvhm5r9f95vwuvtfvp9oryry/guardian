package net.minecraft.client.gui.screen.resourcepack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class AvailableResourcePackListWidget extends ResourcePackListWidget {
    public AvailableResourcePackListWidget(Minecraft minecraft, int i, int j) {
        super(minecraft, i, j);
    }

    @Override
    protected String getTitle() {
        return I18n.translate("resourcePack.available.title");
    }
}

