package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SpectatorMenu {
    private static final SpectatorMenuItem CLOSE_HUD = new SpectatorMenu__CloseMenuItem(null);
    private static final SpectatorMenuItem SCROLL_LEFT = new SpectatorMenu__PaginationMenuItem(-1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_ENABLED = new SpectatorMenu__PaginationMenuItem(1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_DISABLED = new SpectatorMenu__PaginationMenuItem(1, false);
    public static final SpectatorMenuItem EMPTY_SLOT = new SpectatorMenu__53806397();
    private final SpectatorMenuListener listener;
    private final List previousPages = Lists.newArrayList();
    private SpectatorMenuCategory category;
    private int selectedSlot = -1;
    private int page;

    public SpectatorMenu(SpectatorMenuListener var1) {
        this.category = new RootCategory();
        this.listener = var1;
    }

    public SpectatorMenuItem getItem(int var1) {
        int var2 = var1 + this.page * 6;
        if (this.page > 0 && var1 == 0) {
            return SCROLL_LEFT;
        } else if (var1 == 7) {
            return var2 < this.category.getItems().size() ? SCROLL_RIGHT_ENABLED : SCROLL_RIGHT_DISABLED;
        } else if (var1 == 8) {
            return CLOSE_HUD;
        } else {
            return var2 >= 0 && var2 < this.category.getItems().size()
                ? (SpectatorMenuItem)Objects.firstNonNull(this.category.getItems().get(var2), EMPTY_SLOT)
                : EMPTY_SLOT;
        }
    }

    public List getItems() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 <= 8; var2++) {
            var1.add(this.getItem(var2));
        }

        return var1;
    }

    public SpectatorMenuItem getSelectedItem() {
        return this.getItem(this.selectedSlot);
    }

    public SpectatorMenuCategory getCategory() {
        return this.category;
    }

    public void selectSlot(int var1) {
        SpectatorMenuItem var2 = this.getItem(var1);
        if (var2 != EMPTY_SLOT) {
            if (this.selectedSlot == var1 && var2.isEnabled()) {
                var2.select(this);
            } else {
                this.selectedSlot = var1;
            }
        }
    }

    public void close() {
        this.listener.onSpectatorMenuClosed(this);
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }

    public void setCategory(SpectatorMenuCategory var1) {
        this.previousPages.add(this.getSelectedPage());
        this.category = var1;
        this.selectedSlot = -1;
        this.page = 0;
    }

    public SpectatorMenuPage getSelectedPage() {
        return new SpectatorMenuPage(this.category, this.getItems(), this.selectedSlot);
    }
}

