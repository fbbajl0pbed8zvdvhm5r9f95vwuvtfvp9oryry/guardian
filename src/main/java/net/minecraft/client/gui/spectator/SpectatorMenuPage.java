package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpectatorMenuPage {
    private final SpectatorMenuCategory category;
    private final List items;
    private final int selectedSlot;

    public SpectatorMenuPage(SpectatorMenuCategory var1, List var2, int var3) {
        this.category = var1;
        this.items = var2;
        this.selectedSlot = var3;
    }

    public SpectatorMenuItem getItem(int var1) {
        return var1 >= 0 && var1 < this.items.size()
            ? (SpectatorMenuItem)Objects.firstNonNull(this.items.get(var1), SpectatorMenu.EMPTY_SLOT)
            : SpectatorMenu.EMPTY_SLOT;
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }
}

