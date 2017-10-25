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
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.PackCompatibility;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class ResourcePackEntry extends EntryListWidget.Entry<ResourcePackEntry> {
    private static final Identifier RESOURCE_PACKS_LOCATION = new Identifier("textures/gui/resource_packs.png");
    private static final Text INCOMPATIBLE_GENERIC = new TranslatableText("resourcePack.incompatible");
    private static final Text INCOMPATIBLE_TOO_OLD = new TranslatableText("resourcePack.incompatible.confirm.title");
    protected final Minecraft minecraft;
    protected final ResourcePacksScreen parent;
    private final UnopenedResourcePack f_22857334;

    public ResourcePackEntry(ResourcePacksScreen resourcePacksScreen, UnopenedResourcePack unopenedResourcePack) {
        this.parent = resourcePacksScreen;
        this.minecraft = Minecraft.getInstance();
        this.f_22857334 = unopenedResourcePack;
    }

    public void m_01132539(AppliedResourcePackListWidget appliedResourcePackListWidget) {
        this.m_56391725().getPosition().insert(appliedResourcePackListWidget.children(), this, ResourcePackEntry::m_56391725, true);
    }

    protected void bindIcon() {
        this.f_22857334.bindIcon(this.minecraft.getTextureManager());
    }

    protected PackCompatibility m_54928400() {
        return this.f_22857334.getCompatibility();
    }

    protected String getDescription() {
        return this.f_22857334.getDescription().getFormattedString();
    }

    protected String getName() {
        return this.f_22857334.getTitle().getFormattedString();
    }

    public UnopenedResourcePack m_56391725() {
        return this.f_22857334;
    }

    @Override
    public void render(int i, int j, int k, int l, boolean bl, float f) {
        int m = this.getY();
        int n = this.getX();
        PackCompatibility packCompatibility = this.m_54928400();
        if (!packCompatibility.isCompatible()) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GuiElement.fill(n - 1, m - 1, n + i - 9, m + j + 1, -8978432);
        }

        this.bindIcon();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(n, m, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        String string = this.getName();
        String string2 = this.getDescription();
        if (this.m_94246781() && (this.minecraft.options.touchscreen || bl)) {
            this.minecraft.getTextureManager().bind(RESOURCE_PACKS_LOCATION);
            GuiElement.fill(n, m, n + 32, m + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int o = k - n;
            int p = l - m;
            if (!packCompatibility.isCompatible()) {
                string = INCOMPATIBLE_GENERIC.getFormattedString();
                string2 = packCompatibility.getDescription().getFormattedString();
            }

            if (this.canMoveRight()) {
                if (o < 32) {
                    GuiElement.drawTexture(n, m, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(n, m, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            } else {
                if (this.canMoveLeft()) {
                    if (o < 16) {
                        GuiElement.drawTexture(n, m, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(n, m, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveUp()) {
                    if (o < 32 && o > 16 && p < 16) {
                        GuiElement.drawTexture(n, m, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(n, m, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (this.canMoveDown()) {
                    if (o < 32 && o > 16 && p > 16) {
                        GuiElement.drawTexture(n, m, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(n, m, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        int q = this.minecraft.textRenderer.getWidth(string);
        if (q > 157) {
            string = this.minecraft.textRenderer.trim(string, 157 - this.minecraft.textRenderer.getWidth("...")) + "...";
        }

        this.minecraft.textRenderer.drawWithShadow(string, n + 32 + 2, m + 1, 16777215);
        List<String> list = this.minecraft.textRenderer.split(string2, 157);

        for (int r = 0; r < 2 && r < list.size(); r++) {
            this.minecraft.textRenderer.drawWithShadow(list.get(r), n + 32 + 2, m + 12 + 10 * r, 8421504);
        }
    }

    protected boolean m_94246781() {
        return !this.f_22857334.isFixed() || !this.f_22857334.isRequired();
    }

    protected boolean canMoveRight() {
        return !this.parent.isApplied(this);
    }

    protected boolean canMoveLeft() {
        return this.parent.isApplied(this) && !this.f_22857334.isRequired();
    }

    protected boolean canMoveUp() {
        List<ResourcePackEntry> list = this.getList().children();
        int i = list.indexOf(this);
        return i > 0 && !list.get(i - 1).f_22857334.isFixed();
    }

    protected boolean canMoveDown() {
        List<ResourcePackEntry> list = this.getList().children();
        int i = list.indexOf(this);
        return i >= 0 && i < list.size() - 1 && !list.get(i + 1).f_22857334.isFixed();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        double f = d - this.getX();
        double g = e - this.getY();
        if (this.m_94246781() && f <= 32.0) {
            if (this.canMoveRight()) {
                this.m_38990825().setChanged();
                PackCompatibility packCompatibility = this.m_54928400();
                if (packCompatibility.isCompatible()) {
                    this.m_38990825().m_50682501(this);
                } else {
                    String string = INCOMPATIBLE_TOO_OLD.getFormattedString();
                    String string2 = packCompatibility.getConfirmation().getFormattedString();
                    this.minecraft.openScreen(new ConfirmScreen(new ConfirmationListener() {
                        @Override
                        public void confirmResult(boolean bl, int ix) {
                            ResourcePackEntry.this.minecraft.openScreen(ResourcePackEntry.this.m_38990825());
                            if (bl) {
                                ResourcePackEntry.this.m_38990825().m_50682501(ResourcePackEntry.this);
                            }
                        }
                    }, string, string2, 0));
                }

                return true;
            }

            if (f < 16.0 && this.canMoveLeft()) {
                this.m_38990825().m_10605340(this);
                return true;
            }

            if (f > 16.0 && g < 16.0 && this.canMoveUp()) {
                List<ResourcePackEntry> list = this.getList().children();
                int j = list.indexOf(this);
                list.remove(this);
                list.add(j - 1, this);
                this.m_38990825().setChanged();
                return true;
            }

            if (f > 16.0 && g > 16.0 && this.canMoveDown()) {
                List<ResourcePackEntry> list2 = this.getList().children();
                int k = list2.indexOf(this);
                list2.remove(this);
                list2.add(k + 1, this);
                this.m_38990825().setChanged();
                return true;
            }
        }

        return false;
    }

    public ResourcePacksScreen m_38990825() {
        return this.parent;
    }
}

