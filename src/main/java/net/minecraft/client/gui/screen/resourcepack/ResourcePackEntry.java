package net.minecraft.client.gui.screen.resourcepack;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackEntry implements EntryListWidget.Entry {
    private static final Identifier RESOURCE_PACKS_LOCATION = new Identifier("textures/gui/resource_packs.png");
    private static final Text INCOMPATIBLE_GENERIC = new TranslatableText("resourcePack.incompatible");
    private static final Text INCOMPATIBLE_TOO_OLD = new TranslatableText("resourcePack.incompatible.old");
    private static final Text INCOMPATIBLE_TOO_NEW = new TranslatableText("resourcePack.incompatible.new");
    protected final Minecraft minecraft;
    protected final ResourcePacksScreen parent;

    public ResourcePackEntry(ResourcePacksScreen resourcePacksScreen) {
        this.parent = resourcePacksScreen;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
        int p = this.getFormat();
        if (p != 3) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GuiElement.fill(j - 1, k - 1, j + l - 9, k + m + 1, -8978432);
        }

        this.bindIcon();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        String string = this.getName();
        String string2 = this.getDescription();
        if (this.canMove() && (this.minecraft.options.touchscreen || bl)) {
            this.minecraft.getTextureManager().bind(RESOURCE_PACKS_LOCATION);
            GuiElement.fill(j, k, j + 32, k + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int q = n - j;
            int r = o - k;
            if (p < 3) {
                string = INCOMPATIBLE_GENERIC.getFormattedString();
                string2 = INCOMPATIBLE_TOO_OLD.getFormattedString();
            } else if (p > 3) {
                string = INCOMPATIBLE_GENERIC.getFormattedString();
                string2 = INCOMPATIBLE_TOO_NEW.getFormattedString();
            }

            if (this.canMoveRight()) {
                if (q < 32) {
                    GuiElement.drawTexture(j, k, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.canMoveLeft()) {
                    if (q < 16) {
                        GuiElement.drawTexture(j, k, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveUp()) {
                    if (q < 32 && q > 16 && r < 16) {
                        GuiElement.drawTexture(j, k, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveDown()) {
                    if (q < 32 && q > 16 && r > 16) {
                        GuiElement.drawTexture(j, k, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(j, k, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        int s = this.minecraft.textRenderer.getWidth(string);
        if (s > 157) {
            string = this.minecraft.textRenderer.trim(string, 157 - this.minecraft.textRenderer.getWidth("...")) + "...";
        }

        this.minecraft.textRenderer.drawWithShadow(string, j + 32 + 2, k + 1, 16777215);
        List<String> list = this.minecraft.textRenderer.split(string2, 157);

        for (int t = 0; t < 2 && t < list.size(); t++) {
            this.minecraft.textRenderer.drawWithShadow(list.get(t), j + 32 + 2, k + 12 + 10 * t, 8421504);
        }
    }

    protected abstract int getFormat();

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
                this.parent.setChanged();
                final int o = this.parent.getAppliedPacks().get(0).m_42427629() ? 1 : 0;
                int p = this.getFormat();
                if (p == 3) {
                    this.parent.getSiblingPacks(this).remove(this);
                    this.parent.getAppliedPacks().add(o, this);
                } else {
                    String string = I18n.translate("resourcePack.incompatible.confirm.title");
                    String string2 = I18n.translate("resourcePack.incompatible.confirm." + (p > 3 ? "new" : "old"));
                    this.minecraft.openScreen(new ConfirmScreen(new ConfirmationListener() {
                        @Override
                        public void confirmResult(boolean bl, int ix) {
                            List<ResourcePackEntry> list = ResourcePackEntry.this.parent.getSiblingPacks(ResourcePackEntry.this);
                            ResourcePackEntry.this.minecraft.openScreen(ResourcePackEntry.this.parent);
                            if (bl) {
                                list.remove(ResourcePackEntry.this);
                                ResourcePackEntry.this.parent.getAppliedPacks().add(o, ResourcePackEntry.this);
                            }
                        }
                    }, string, string2, 0));
                }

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
                int q = list.indexOf(this);
                list.remove(this);
                list.add(q - 1, this);
                this.parent.setChanged();
                return true;
            }

            if (m > 16 && n > 16 && this.canMoveDown()) {
                List<ResourcePackEntry> list2 = this.parent.getSiblingPacks(this);
                int r = list2.indexOf(this);
                list2.remove(this);
                list2.add(r + 1, this);
                this.parent.setChanged();
                return true;
            }
        }

        return false;
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k, float f) {
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }

    public boolean m_42427629() {
        return false;
    }
}

