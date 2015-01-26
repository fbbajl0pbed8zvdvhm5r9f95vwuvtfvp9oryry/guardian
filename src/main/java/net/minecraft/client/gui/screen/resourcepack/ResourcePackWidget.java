package net.minecraft.client.gui.screen.resourcepack;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ResourcePackScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackWidget implements EntryListWidget.Entry {
    private static final Identifier RESOURCE_PACKS_TEX = new Identifier("textures/gui/resource_packs.png");
    protected final MinecraftClient client;
    protected final ResourcePackScreen screen;

    public ResourcePackWidget(ResourcePackScreen resourcePackScreen) {
        this.screen = resourcePackScreen;
        this.client = MinecraftClient.getInstance();
    }

    @Override
    public void render(int index, int x, int y, int rowWidth, int rowHeight, int mouseX, int mouseY, boolean hovered) {
        this.bindIcon();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        DrawableHelper.drawTexture(x, y, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        if ((this.client.options.touchscreen || hovered) && this.isVisible()) {
            this.client.getTextureManager().bindTexture(RESOURCE_PACKS_TEX);
            DrawableHelper.fill(x, y, x + 32, y + 32, -1601138544);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int i = mouseX - x;
            int j = mouseY - y;
            if (this.isNotSelected()) {
                if (i < 32) {
                    DrawableHelper.drawTexture(x, y, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    DrawableHelper.drawTexture(x, y, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.isSelected()) {
                    if (i < 16) {
                        DrawableHelper.drawTexture(x, y, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(x, y, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canSortUp()) {
                    if (i < 32 && i > 16 && j < 16) {
                        DrawableHelper.drawTexture(x, y, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(x, y, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canSortDown()) {
                    if (i < 32 && i > 16 && j > 16) {
                        DrawableHelper.drawTexture(x, y, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        DrawableHelper.drawTexture(x, y, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        String string = this.getName();
        int k = this.client.textRenderer.getStringWidth(string);
        if (k > 157) {
            string = this.client.textRenderer.trimToWidth(string, 157 - this.client.textRenderer.getStringWidth("...")) + "...";
        }

        this.client.textRenderer.drawWithShadow(string, x + 32 + 2, y + 1, 16777215);
        List<String> list = this.client.textRenderer.wrapLines(this.getDescription(), 157);

        for (int l = 0; l < 2 && l < list.size(); l++) {
            this.client.textRenderer.drawWithShadow(list.get(l), x + 32 + 2, y + 12 + 10 * l, 8421504);
        }
    }

    protected abstract String getDescription();

    protected abstract String getName();

    protected abstract void bindIcon();

    protected boolean isVisible() {
        return true;
    }

    protected boolean isNotSelected() {
        return !this.screen.isPackSelected(this);
    }

    protected boolean isSelected() {
        return this.screen.isPackSelected(this);
    }

    protected boolean canSortUp() {
        List<ResourcePackWidget> list = this.screen.getContainingList(this);
        int i = list.indexOf(this);
        return i > 0 && list.get(i - 1).isVisible();
    }

    protected boolean canSortDown() {
        List<ResourcePackWidget> list = this.screen.getContainingList(this);
        int i = list.indexOf(this);
        return i >= 0 && i < list.size() - 1 && list.get(i + 1).isVisible();
    }

    @Override
    public boolean mouseClicked(int index, int mouseX, int mouseY, int button, int x, int y) {
        if (this.isVisible() && x <= 32) {
            if (this.isNotSelected()) {
                this.screen.getContainingList(this).remove(this);
                this.screen.getSelectedPacks().add(0, this);
                this.screen.markDirty();
                return true;
            }

            if (x < 16 && this.isSelected()) {
                this.screen.getContainingList(this).remove(this);
                this.screen.getAvailablePacks().add(0, this);
                this.screen.markDirty();
                return true;
            }

            if (x > 16 && y < 16 && this.canSortUp()) {
                List<ResourcePackWidget> list = this.screen.getContainingList(this);
                int i = list.indexOf(this);
                list.remove(this);
                list.add(i - 1, this);
                this.screen.markDirty();
                return true;
            }

            if (x > 16 && y > 16 && this.canSortDown()) {
                List<ResourcePackWidget> list2 = this.screen.getContainingList(this);
                int j = list2.indexOf(this);
                list2.remove(this);
                list2.add(j + 1, this);
                this.screen.markDirty();
                return true;
            }
        }

        return false;
    }

    @Override
    public void updatePosition(int index, int x, int y) {
    }

    @Override
    public void mouseReleased(int index, int mouseX, int mouseY, int button, int x, int y) {
    }
}

