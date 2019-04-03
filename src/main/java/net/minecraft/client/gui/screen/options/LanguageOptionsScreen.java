package net.minecraft.client.gui.screen.options;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_10331675;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected final Screen parent;
    private LanguageOptionsScreen.C_07646499 languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private C_10331675 f_51203792;
    private C_01559903 doneButton;

    public LanguageOptionsScreen(Screen screen, GameOptions gameOptions, LanguageManager languageManager) {
        super(new TranslatableText("options.language"));
        this.parent = screen;
        this.options = gameOptions;
        this.languageManager = languageManager;
    }

    @Override
    protected void init() {
        this.languageSelectionListWidget = new LanguageOptionsScreen.C_07646499(this.minecraft);
        this.children.add(this.languageSelectionListWidget);
        this.f_51203792 = this.addButton(
            new C_10331675(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.m_71416015(this.options), c_01559903 -> {
                    Option.FORCE_UNICODE_FONT.m_79837481(this.options);
                    this.options.save();
                    c_01559903.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(this.options));
                    this.minecraft.onFramebufferResize();
                }
            )
        );
        this.doneButton = this.addButton(new C_01559903(this.width / 2 - 155 + 160, this.height - 38, 150, 20, I18n.translate("gui.done"), c_01559903 -> {
            LanguageOptionsScreen.C_07646499.C_65618544 c_65618544 = this.languageSelectionListWidget.getSelected();
            if (c_65618544 != null && !c_65618544.f_48348392.getCode().equals(this.languageManager.getLanguage().getCode())) {
                this.languageManager.setLanguage(c_65618544.f_48348392);
                this.options.language = c_65618544.f_48348392.getCode();
                this.minecraft.reloadResources();
                this.textRenderer.setBidirectional(this.languageManager.isBidirectional());
                this.doneButton.setMessage(I18n.translate("gui.done"));
                this.f_51203792.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(this.options));
                this.options.save();
            }

            this.minecraft.openScreen(this.parent);
        }));
        super.init();
    }

    @Override
    public void render(int i, int j, float f) {
        this.languageSelectionListWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + I18n.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_07646499 extends EntryListWidget<LanguageOptionsScreen.C_07646499.C_65618544> {
        public C_07646499(Minecraft minecraft) {
            super(minecraft, LanguageOptionsScreen.this.width, LanguageOptionsScreen.this.height, 32, LanguageOptionsScreen.this.height - 65 + 4, 18);

            for (Language language : LanguageOptionsScreen.this.languageManager.getLanguages()) {
                LanguageOptionsScreen.C_07646499.C_65618544 c_65618544 = new LanguageOptionsScreen.C_07646499.C_65618544(language);
                this.add(c_65618544);
                if (LanguageOptionsScreen.this.languageManager.getLanguage().getCode().equals(language.getCode())) {
                    this.setSelected(c_65618544);
                }
            }

            if (this.getSelected() != null) {
                this.m_47225689(this.getSelected());
            }
        }

        @Override
        protected int m_16236042() {
            return super.m_16236042() + 20;
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        public void setSelected(@Nullable LanguageOptionsScreen.C_07646499.C_65618544 c_65618544) {
            super.setSelected(c_65618544);
            if (c_65618544 != null) {
                NarratorChatListener.INSTANCE.m_23498058(new TranslatableText("narrator.select", c_65618544.f_48348392).getString());
            }
        }

        @Override
        protected void m_73025081() {
            LanguageOptionsScreen.this.renderBackground();
        }

        @Override
        protected boolean m_11149223() {
            return LanguageOptionsScreen.this.m_47978329() == this;
        }

        @Environment(EnvType.CLIENT)
        public class C_65618544 extends EntryListWidget.Entry<LanguageOptionsScreen.C_07646499.C_65618544> {
            private final Language f_48348392;

            public C_65618544(Language language) {
                this.f_48348392 = language;
            }

            @Override
            public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                LanguageOptionsScreen.this.textRenderer.setBidirectional(true);
                C_07646499.this.drawCenteredString(
                    LanguageOptionsScreen.this.textRenderer, this.f_48348392.toString(), C_07646499.this.width / 2, j + 1, 16777215
                );
                LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.getLanguage().isBidirectional());
            }

            @Override
            public boolean mouseClicked(double d, double e, int i) {
                if (i == 0) {
                    this.m_82371784();
                    return true;
                } else {
                    return false;
                }
            }

            private void m_82371784() {
                C_07646499.this.setSelected(this);
            }
        }
    }
}

