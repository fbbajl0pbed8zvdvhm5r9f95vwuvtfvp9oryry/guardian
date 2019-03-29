package net.minecraft.client.gui.screen.resourcepack;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.PackCompatibility;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public abstract class ResourcePackListWidget extends EntryListWidget<ResourcePackListWidget.C_71600243> {
    private static final Identifier f_26092138 = new Identifier("textures/gui/resource_packs.png");
    private static final Text f_35138007 = new TranslatableText("resourcePack.incompatible");
    private static final Text f_81657527 = new TranslatableText("resourcePack.incompatible.confirm.title");
    protected final Minecraft minecraft;
    private final Text f_29295691;

    public ResourcePackListWidget(Minecraft minecraft, int i, int j, Text text) {
        super(minecraft, i, j, 32, j - 55 + 4, 36);
        this.minecraft = minecraft;
        this.f_34096147 = false;
        this.setHeader(true, (int)(9.0F * 1.5F));
        this.f_29295691 = text;
    }

    @Override
    protected void m_75410398(int i, int j, Tessellator tessellator) {
        Text text = new LiteralText("").append(this.f_29295691).setFormatting(Formatting.UNDERLINE, Formatting.BOLD);
        this.minecraft
            .textRenderer
            .draw(
                text.getFormattedString(),
                i + this.width / 2 - this.minecraft.textRenderer.getWidth(text.getFormattedString()) / 2,
                Math.min(this.minY + 3, j),
                16777215
            );
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int m_16236042() {
        return this.maxX - 6;
    }

    public void m_37843945(ResourcePackListWidget.C_71600243 c_71600243) {
        this.add(c_71600243);
        c_71600243.f_67826051 = this;
    }

    @Environment(EnvType.CLIENT)
    public static class C_71600243 extends EntryListWidget.Entry<ResourcePackListWidget.C_71600243> {
        private ResourcePackListWidget f_67826051;
        protected final Minecraft f_65840762;
        protected final ResourcePacksScreen f_54040190;
        private final UnopenedResourcePack f_65545438;

        public C_71600243(ResourcePackListWidget resourcePackListWidget, ResourcePacksScreen resourcePacksScreen, UnopenedResourcePack unopenedResourcePack) {
            this.f_54040190 = resourcePacksScreen;
            this.f_65840762 = Minecraft.getInstance();
            this.f_65545438 = unopenedResourcePack;
            this.f_67826051 = resourcePackListWidget;
        }

        public void m_48182244(AppliedResourcePackListWidget appliedResourcePackListWidget) {
            this.m_79194509().getPosition().insert(appliedResourcePackListWidget.getChildren(), this, ResourcePackListWidget.C_71600243::m_79194509, true);
            this.f_67826051 = appliedResourcePackListWidget;
        }

        protected void m_54715731() {
            this.f_65545438.bindIcon(this.f_65840762.getTextureManager());
        }

        protected PackCompatibility m_73066712() {
            return this.f_65545438.getCompatibility();
        }

        protected String m_47489416() {
            return this.f_65545438.getDescription().getFormattedString();
        }

        protected String m_94632007() {
            return this.f_65545438.getTitle().getFormattedString();
        }

        public UnopenedResourcePack m_79194509() {
            return this.f_65545438;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            PackCompatibility packCompatibility = this.m_73066712();
            if (!packCompatibility.isCompatible()) {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GuiElement.fill(k - 1, j - 1, k + l - 9, j + m + 1, -8978432);
            }

            this.m_54715731();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GuiElement.drawTexture(k, j, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
            String string = this.m_94632007();
            String string2 = this.m_47489416();
            if (this.m_21147429() && (this.f_65840762.options.touchscreen || bl)) {
                this.f_65840762.getTextureManager().bind(ResourcePackListWidget.f_26092138);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                int p = n - k;
                int q = o - j;
                if (!packCompatibility.isCompatible()) {
                    string = ResourcePackListWidget.f_35138007.getFormattedString();
                    string2 = packCompatibility.getDescription().getFormattedString();
                }

                if (this.m_53580709()) {
                    if (p < 32) {
                        GuiElement.drawTexture(k, j, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(k, j, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                } else {
                    if (this.m_52256623()) {
                        if (p < 16) {
                            GuiElement.drawTexture(k, j, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.drawTexture(k, j, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }

                    if (this.m_18767859()) {
                        if (p < 32 && p > 16 && q < 16) {
                            GuiElement.drawTexture(k, j, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.drawTexture(k, j, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }

                    if (this.m_74101277()) {
                        if (p < 32 && p > 16 && q > 16) {
                            GuiElement.drawTexture(k, j, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.drawTexture(k, j, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }
                }
            }

            int r = this.f_65840762.textRenderer.getWidth(string);
            if (r > 157) {
                string = this.f_65840762.textRenderer.trim(string, 157 - this.f_65840762.textRenderer.getWidth("...")) + "...";
            }

            this.f_65840762.textRenderer.drawWithShadow(string, k + 32 + 2, j + 1, 16777215);
            List<String> list = this.f_65840762.textRenderer.split(string2, 157);

            for (int s = 0; s < 2 && s < list.size(); s++) {
                this.f_65840762.textRenderer.drawWithShadow(list.get(s), k + 32 + 2, j + 12 + 10 * s, 8421504);
            }
        }

        protected boolean m_21147429() {
            return !this.f_65545438.isFixed() || !this.f_65545438.isRequired();
        }

        protected boolean m_53580709() {
            return !this.f_54040190.isApplied(this);
        }

        protected boolean m_52256623() {
            return this.f_54040190.isApplied(this) && !this.f_65545438.isRequired();
        }

        protected boolean m_18767859() {
            List<ResourcePackListWidget.C_71600243> list = this.f_67826051.getChildren();
            int i = list.indexOf(this);
            return i > 0 && !list.get(i - 1).f_65545438.isFixed();
        }

        protected boolean m_74101277() {
            List<ResourcePackListWidget.C_71600243> list = this.f_67826051.getChildren();
            int i = list.indexOf(this);
            return i >= 0 && i < list.size() - 1 && !list.get(i + 1).f_65545438.isFixed();
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            double f = d - this.f_67826051.m_26712707();
            double g = e - this.f_67826051.m_07834828(this.f_67826051.getChildren().indexOf(this));
            if (this.m_21147429() && f <= 32.0) {
                if (this.m_53580709()) {
                    this.m_88486770().setChanged();
                    PackCompatibility packCompatibility = this.m_73066712();
                    if (packCompatibility.isCompatible()) {
                        this.m_88486770().m_50682501(this);
                    } else {
                        Text text = packCompatibility.getConfirmation();
                        this.f_65840762.openScreen(new ConfirmScreen((bl, ix) -> {
                            this.f_65840762.openScreen(this.m_88486770());
                            if (bl) {
                                this.m_88486770().m_50682501(this);
                            }
                        }, ResourcePackListWidget.f_81657527, text, 0));
                    }

                    return true;
                }

                if (f < 16.0 && this.m_52256623()) {
                    this.m_88486770().m_10605340(this);
                    return true;
                }

                if (f > 16.0 && g < 16.0 && this.m_18767859()) {
                    List<ResourcePackListWidget.C_71600243> list = this.f_67826051.getChildren();
                    int j = list.indexOf(this);
                    list.remove(this);
                    list.add(j - 1, this);
                    this.m_88486770().setChanged();
                    return true;
                }

                if (f > 16.0 && g > 16.0 && this.m_74101277()) {
                    List<ResourcePackListWidget.C_71600243> list2 = this.f_67826051.getChildren();
                    int k = list2.indexOf(this);
                    list2.remove(this);
                    list2.add(k + 1, this);
                    this.m_88486770().setChanged();
                    return true;
                }
            }

            return false;
        }

        public ResourcePacksScreen m_88486770() {
            return this.f_54040190;
        }
    }
}

