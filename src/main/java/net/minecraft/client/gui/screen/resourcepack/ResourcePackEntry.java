package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackEntry implements EntryListWidget.Entry {
    private static final Identifier RESOURCE_PACKS_LOCATION = new Identifier("textures/gui/resource_packs.png");
    protected final Minecraft minecraft;
    protected final ResourcePacksScreen parent;

    public ResourcePackEntry(ResourcePacksScreen resourcePacksScreen) {
        this.parent = resourcePacksScreen;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl) {
        this.bindIcon();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        if ((this.minecraft.options.touchscreen || bl) && this.canMove()) {
            this.minecraft.getTextureManager().bind(RESOURCE_PACKS_LOCATION);
            GuiElement.fill(j, k, j + 32, k + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int p = n - j;
            int q = o - k;
            if (this.canMoveRight()) {
                if (p < 32) {
                    GuiElement.drawTexture(j, k, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.canMoveLeft()) {
                    if (p < 16) {
                        GuiElement.drawTexture(j, k, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveUp()) {
                    if (p < 32 && p > 16 && q < 16) {
                        GuiElement.drawTexture(j, k, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveDown()) {
                    if (p < 32 && p > 16 && q > 16) {
                        GuiElement.drawTexture(j, k, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        String string = this.getName();
        int r = this.minecraft.textRenderer.getWidth(string);
        if (r > 157) {
            string = this.minecraft.textRenderer.trim(string, 157 - this.minecraft.textRenderer.getWidth("...")) + "...";
        }

        this.minecraft.textRenderer.drawWithShadow(string, j + 32 + 2, k + 1, 16777215);
        List<String> list = this.minecraft.textRenderer.split(this.getDescription(), 157);

        for (int s = 0; s < 2 && s < list.size(); s++) {
            this.minecraft.textRenderer.drawWithShadow(list.get(s), j + 32 + 2, k + 12 + 10 * s, 8421504);
        }
    }

    protected abstract String getDescription();

    protected abstract String getName();

    protected abstract void bindIcon();

    protected boolean canMove() {
        return true;
    }

    protected boolean canMoveRight() {
        return !this.parent.isApplied(this);
    }

    protected boolean canMoveLeft() {
        return this.parent.isApplied(this);
    }

    protected boolean canMoveUp() {
        List<ResourcePackEntry> list = this.parent.getSiblingPacks(this);
        int i = list.indexOf(this);
        return i > 0 && list.get(i - 1).canMove();
    }

    protected boolean canMoveDown() {
        List<ResourcePackEntry> list = this.parent.getSiblingPacks(this);
        int i = list.indexOf(this);
        return i >= 0 && i < list.size() - 1 && list.get(i + 1).canMove();
    }

    @Override
    public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
        if (this.canMove() && m <= 32) {
            if (this.canMoveRight()) {
                this.parent.getSiblingPacks(this).remove(this);
                this.parent.getAppliedPacks().add(0, this);
                this.parent.setChanged();
                return true;
            }

            if (m < 16 && this.canMoveLeft()) {
                this.parent.getSiblingPacks(this).remove(this);
                this.parent.getAvailablePacks().add(0, this);
                this.parent.setChanged();
                return true;
            }

            if (m > 16 && n < 16 && this.canMoveUp()) {
                List<ResourcePackEntry> list = this.parent.getSiblingPacks(this);
                int o = list.indexOf(this);
                list.remove(this);
                list.add(o - 1, this);
                this.parent.setChanged();
                return true;
            }

            if (m > 16 && n > 16 && this.canMoveDown()) {
                List<ResourcePackEntry> list2 = this.parent.getSiblingPacks(this);
                int p = list2.indexOf(this);
                list2.remove(this);
                list2.add(p + 1, this);
                this.parent.setChanged();
                return true;
            }
        }

        return false;
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k) {
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }
}

