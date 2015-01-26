package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpectatorMenuPage {
    private final SpectatorMenuCategory category;
    private final List<SpectatorMenuItem> items;
    private final int selectedSlot;

    public SpectatorMenuPage(SpectatorMenuCategory spectatorMenuCategory, List<SpectatorMenuItem> list, int i) {
        this.category = spectatorMenuCategory;
        this.items = list;
        this.selectedSlot = i;
    }

    public SpectatorMenuItem getItem(int i) {
        return i >= 0 && i < this.items.size()
            ? (SpectatorMenuItem)Objects.firstNonNull(this.items.get(i), SpectatorMenu.EMPTY_SLOT)
            : SpectatorMenu.EMPTY_SLOT;
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }
}

