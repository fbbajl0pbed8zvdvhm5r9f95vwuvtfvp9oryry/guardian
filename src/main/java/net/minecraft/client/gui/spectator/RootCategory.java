package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class RootCategory implements SpectatorMenuCategory {
    private final List<SpectatorMenuItem> items = Lists.newArrayList();

    public RootCategory() {
        this.items.add(new TeleportToPlayerCategory());
        this.items.add(new TeleportToTeamCategory());
    }

    @Override
    public List<SpectatorMenuItem> getItems() {
        return this.items;
    }

    @Override
    public Text getPrompt() {
        return new TranslatableText("spectatorMenu.root.prompt");
    }
}

