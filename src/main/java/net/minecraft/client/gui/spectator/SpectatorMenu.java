package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class SpectatorMenu {
    private static final SpectatorMenuItem CLOSE_HUD = new SpectatorMenu.CloseMenuItem();
    private static final SpectatorMenuItem SCROLL_LEFT = new SpectatorMenu.PaginationMenuItem(-1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_ENABLED = new SpectatorMenu.PaginationMenuItem(1, true);
    private static final SpectatorMenuItem SCROLL_RIGHT_DISABLED = new SpectatorMenu.PaginationMenuItem(1, false);
    public static final SpectatorMenuItem EMPTY_SLOT = new SpectatorMenuItem() {
        @Override
        public void select(SpectatorMenu spectatorMenu) {
        }

        @Override
        public Text getDisplayName() {
            return new LiteralText("");
        }

        @Override
        public void render(float f, int i) {
        }

        @Override
        public boolean isEnabled() {
            return false;
        }
    };
    private final SpectatorMenuListener listener;
    private final List<SpectatorMenuPage> previousPages = Lists.newArrayList();
    private SpectatorMenuCategory category;
    private int selectedSlot = -1;
    private int page;

    public SpectatorMenu(SpectatorMenuListener spectatorMenuListener) {
        this.category = new RootCategory();
        this.listener = spectatorMenuListener;
    }

    public SpectatorMenuItem getItem(int i) {
        int j = i + this.page * 6;
        if (this.page > 0 && i == 0) {
            return SCROLL_LEFT;
        } else if (i == 7) {
            return j < this.category.getItems().size() ? SCROLL_RIGHT_ENABLED : SCROLL_RIGHT_DISABLED;
        } else if (i == 8) {
            return CLOSE_HUD;
        } else {
            return j >= 0 && j < this.category.getItems().size()
                ? (SpectatorMenuItem)Objects.firstNonNull(this.category.getItems().get(j), EMPTY_SLOT)
                : EMPTY_SLOT;
        }
    }

    public List<SpectatorMenuItem> getItems() {
        List<SpectatorMenuItem> list = Lists.newArrayList();

        for (int i = 0; i <= 8; i++) {
            list.add(this.getItem(i));
        }

        return list;
    }

    public SpectatorMenuItem getSelectedItem() {
        return this.getItem(this.selectedSlot);
    }

    public SpectatorMenuCategory getCategory() {
        return this.category;
    }

    public void selectSlot(int i) {
        SpectatorMenuItem spectatorMenuItem = this.getItem(i);
        if (spectatorMenuItem != EMPTY_SLOT) {
            if (this.selectedSlot == i && spectatorMenuItem.isEnabled()) {
                spectatorMenuItem.select(this);
            } else {
                this.selectedSlot = i;
            }
        }
    }

    public void close() {
        this.listener.onSpectatorMenuClosed(this);
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }

    public void setCategory(SpectatorMenuCategory spectatorMenuCategory) {
        this.previousPages.add(this.getSelectedPage());
        this.category = spectatorMenuCategory;
        this.selectedSlot = -1;
        this.page = 0;
    }

    public SpectatorMenuPage getSelectedPage() {
        return new SpectatorMenuPage(this.category, this.getItems(), this.selectedSlot);
    }

    @Environment(EnvType.CLIENT)
    static class CloseMenuItem implements SpectatorMenuItem {
        private CloseMenuItem() {
        }

        @Override
        public void select(SpectatorMenu spectatorMenu) {
            spectatorMenu.close();
        }

        @Override
        public Text getDisplayName() {
            return new TranslatableText("spectatorMenu.close");
        }

        @Override
        public void render(float f, int i) {
            Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
            GuiElement.drawTexture(0, 0, 128.0F, 0.0F, 16, 16, 256.0F, 256.0F);
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    static class PaginationMenuItem implements SpectatorMenuItem {
        private final int slot;
        private final boolean enabled;

        public PaginationMenuItem(int i, boolean bl) {
            this.slot = i;
            this.enabled = bl;
        }

        @Override
        public void select(SpectatorMenu spectatorMenu) {
            spectatorMenu.page = spectatorMenu.page + this.slot;
        }

        @Override
        public Text getDisplayName() {
            return this.slot < 0 ? new TranslatableText("spectatorMenu.previous_page") : new TranslatableText("spectatorMenu.next_page");
        }

        @Override
        public void render(float f, int i) {
            Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
            if (this.slot < 0) {
                GuiElement.drawTexture(0, 0, 144.0F, 0.0F, 16, 16, 256.0F, 256.0F);
            } else {
                GuiElement.drawTexture(0, 0, 160.0F, 0.0F, 16, 16, 256.0F, 256.0F);
            }
        }

        @Override
        public boolean isEnabled() {
            return this.enabled;
        }
    }
}

