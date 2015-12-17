package net.minecraft.client.gui.screen.resourcepack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ResourcePacksScreen;

@Environment(EnvType.CLIENT)
public class DefaultResourcePackEntry extends ServerResourcePackEntry {
    public DefaultResourcePackEntry(ResourcePacksScreen resourcePacksScreen) {
        super(resourcePacksScreen, Minecraft.getInstance().getResourcePacks().defaultPack);
    }

    @Override
    protected String getName() {
        return "Default";
    }

    @Override
    public boolean m_42427629() {
        return false;
    }
}

