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
public abstract class ResourcePackListWidget extends EntryListWidget<ResourcePackListWidget.C_7180889> {
    private static final Identifier f_6686520 = new Identifier("textures/gui/resource_packs.png");
    private static final Text f_9036684 = new TranslatableText("resourcePack.incompatible");
    private static final Text f_6683007 = new TranslatableText("resourcePack.incompatible.confirm.title");
    protected final Minecraft minecraft;
    private final Text f_9794494;

    public ResourcePackListWidget(Minecraft minecraft, int i, int j, Text text) {
        super(minecraft, i, j, 32, j - 55 + 4, 36);
        this.minecraft = minecraft;
        this.f_1988699 = false;
        this.setHeader(true, (int)(9.0F * 1.5F));
        this.f_9794494 = text;
    }

    @Override
    protected void m_0758571(int i, int j, Tessellator tessellator) {
        Text text = new LiteralText("").append(this.f_9794494).setFormatting(Formatting.UNDERLINE, Formatting.BOLD);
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
    protected int m_2063474() {
        return this.maxX - 6;
    }

    public void m_6223216(ResourcePackListWidget.C_7180889 c_7180889) {
        this.add(c_7180889);
        c_7180889.f_5057005 = this;
    }

    @Environment(EnvType.CLIENT)
    public static class C_7180889 extends EntryListWidget.Entry<ResourcePackListWidget.C_7180889> {
        private ResourcePackListWidget f_5057005;
        protected final Minecraft f_3026498;
        protected final ResourcePacksScreen f_5146434;
        private final UnopenedResourcePack f_7918279;

        public C_7180889(ResourcePackListWidget resourcePackListWidget, ResourcePacksScreen resourcePacksScreen, UnopenedResourcePack unopenedResourcePack) {
            this.f_5146434 = resourcePacksScreen;
            this.f_3026498 = Minecraft.getInstance();
            this.f_7918279 = unopenedResourcePack;
            this.f_5057005 = resourcePackListWidget;
        }

        public void m_5597144(AppliedResourcePackListWidget appliedResourcePackListWidget) {
            this.m_2675089().getPosition().insert(appliedResourcePackListWidget.children(), this, ResourcePackListWidget.C_7180889::m_2675089, true);
            this.f_5057005 = appliedResourcePackListWidget;
        }

        protected void m_7449834() {
            this.f_7918279.bindIcon(this.f_3026498.getTextureManager());
        }

        protected PackCompatibility m_9844100() {
            return this.f_7918279.getCompatibility();
        }

        protected String m_5775309() {
            return this.f_7918279.getDescription().getFormattedString();
        }

        protected String m_1931042() {
            return this.f_7918279.getTitle().getFormattedString();
        }

        public UnopenedResourcePack m_2675089() {
            return this.f_7918279;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            PackCompatibility packCompatibility = this.m_9844100();
            if (!packCompatibility.isCompatible()) {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GuiElement.fill(k - 1, j - 1, k + l - 9, j + m + 1, -8978432);
            }

            this.m_7449834();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GuiElement.blit(k, j, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
            String string = this.m_1931042();
            String string2 = this.m_5775309();
            if (this.m_0276493() && (this.f_3026498.options.touchscreen || bl)) {
                this.f_3026498.getTextureManager().bind(ResourcePackListWidget.f_6686520);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                int p = n - k;
                int q = o - j;
                if (!packCompatibility.isCompatible()) {
                    string = ResourcePackListWidget.f_9036684.getFormattedString();
                    string2 = packCompatibility.getDescription().getFormattedString();
                }

                if (this.m_2161682()) {
                    if (p < 32) {
                        GuiElement.blit(k, j, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.blit(k, j, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                } else {
                    if (this.m_3633685()) {
                        if (p < 16) {
                            GuiElement.blit(k, j, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.blit(k, j, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }

                    if (this.m_3259736()) {
                        if (p < 32 && p > 16 && q < 16) {
                            GuiElement.blit(k, j, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.blit(k, j, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }

                    if (this.m_0439693()) {
                        if (p < 32 && p > 16 && q > 16) {
                            GuiElement.blit(k, j, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                        } else {
                            GuiElement.blit(k, j, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                        }
                    }
                }
            }

            int r = this.f_3026498.textRenderer.getWidth(string);
            if (r > 157) {
                string = this.f_3026498.textRenderer.trim(string, 157 - this.f_3026498.textRenderer.getWidth("...")) + "...";
            }

            this.f_3026498.textRenderer.drawWithShadow(string, k + 32 + 2, j + 1, 16777215);
            List<String> list = this.f_3026498.textRenderer.split(string2, 157);

            for (int s = 0; s < 2 && s < list.size(); s++) {
                this.f_3026498.textRenderer.drawWithShadow(list.get(s), k + 32 + 2, j + 12 + 10 * s, 8421504);
            }
        }

        protected boolean m_0276493() {
            return !this.f_7918279.isFixed() || !this.f_7918279.isRequired();
        }

        protected boolean m_2161682() {
            return !this.f_5146434.isApplied(this);
        }

        protected boolean m_3633685() {
            return this.f_5146434.isApplied(this) && !this.f_7918279.isRequired();
        }

        protected boolean m_3259736() {
            List<ResourcePackListWidget.C_7180889> list = this.f_5057005.children();
            int i = list.indexOf(this);
            return i > 0 && !list.get(i - 1).f_7918279.isFixed();
        }

        protected boolean m_0439693() {
            List<ResourcePackListWidget.C_7180889> list = this.f_5057005.children();
            int i = list.indexOf(this);
            return i >= 0 && i < list.size() - 1 && !list.get(i + 1).f_7918279.isFixed();
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            double f = d - this.f_5057005.m_6865243();
            double g = e - this.f_5057005.m_8041804(this.f_5057005.children().indexOf(this));
            if (this.m_0276493() && f <= 32.0) {
                if (this.m_2161682()) {
                    this.m_8541841().setChanged();
                    PackCompatibility packCompatibility = this.m_9844100();
                    if (packCompatibility.isCompatible()) {
                        this.m_8541841().m_5700512(this);
                    } else {
                        Text text = packCompatibility.getConfirmation();
                        this.f_3026498.openScreen(new ConfirmScreen((bl, ix) -> {
                            this.f_3026498.openScreen(this.m_8541841());
                            if (bl) {
                                this.m_8541841().m_5700512(this);
                            }
                        }, ResourcePackListWidget.f_6683007, text, 0));
                    }

                    return true;
                }

                if (f < 16.0 && this.m_3633685()) {
                    this.m_8541841().m_0664469(this);
                    return true;
                }

                if (f > 16.0 && g < 16.0 && this.m_3259736()) {
                    List<ResourcePackListWidget.C_7180889> list = this.f_5057005.children();
                    int j = list.indexOf(this);
                    list.remove(this);
                    list.add(j - 1, this);
                    this.m_8541841().setChanged();
                    return true;
                }

                if (f > 16.0 && g > 16.0 && this.m_0439693()) {
                    List<ResourcePackListWidget.C_7180889> list2 = this.f_5057005.children();
                    int k = list2.indexOf(this);
                    list2.remove(this);
                    list2.add(k + 1, this);
                    this.m_8541841().setChanged();
                    return true;
                }
            }

            return false;
        }

        public ResourcePacksScreen m_8541841() {
            return this.f_5146434;
        }
    }
}

