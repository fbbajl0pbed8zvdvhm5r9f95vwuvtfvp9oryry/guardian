package net.minecraft.client.gui.screen.options;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0040056;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.unmapped.C_6274072;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected final Screen parent;
    private LanguageOptionsScreen.C_4364694 languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private C_0040056 f_3258648;
    private C_0818095 doneButton;

    public LanguageOptionsScreen(Screen screen, GameOptions gameOptions, LanguageManager languageManager) {
        super(new TranslatableText("options.language"));
        this.parent = screen;
        this.options = gameOptions;
        this.languageManager = languageManager;
    }

    @Override
    protected void init() {
        this.languageSelectionListWidget = new LanguageOptionsScreen.C_4364694(this.minecraft);
        this.children.add(this.languageSelectionListWidget);
        this.f_3258648 = this.addButton(
            new C_0040056(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.m_1698520(this.options), c_0818095 -> {
                    Option.FORCE_UNICODE_FONT.m_4316885(this.options);
                    this.options.save();
                    c_0818095.setMessage(Option.FORCE_UNICODE_FONT.m_1698520(this.options));
                    this.minecraft.onFramebufferResize();
                }
            )
        );
        this.doneButton = this.addButton(new C_0818095(this.width / 2 - 155 + 160, this.height - 38, 150, 20, I18n.translate("gui.done"), c_0818095 -> {
            LanguageOptionsScreen.C_4364694.C_9317755 c_9317755 = this.languageSelectionListWidget.getSelected();
            if (c_9317755 != null && !c_9317755.f_1822943.getCode().equals(this.languageManager.getLanguage().getCode())) {
                this.languageManager.setLanguage(c_9317755.f_1822943);
                this.options.language = c_9317755.f_1822943.getCode();
                this.minecraft.reloadResources();
                this.font.setBidirectional(this.languageManager.isBidirectional());
                this.doneButton.setMessage(I18n.translate("gui.done"));
                this.f_3258648.setMessage(Option.FORCE_UNICODE_FONT.m_1698520(this.options));
                this.options.save();
            }

            this.minecraft.openScreen(this.parent);
        }));
        super.init();
    }

    @Override
    public void render(int i, int j, float f) {
        this.languageSelectionListWidget.render(i, j, f);
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.font, "(" + I18n.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_4364694 extends C_6274072<LanguageOptionsScreen.C_4364694.C_9317755> {
        public C_4364694(Minecraft minecraft) {
            super(minecraft, LanguageOptionsScreen.this.width, LanguageOptionsScreen.this.height, 32, LanguageOptionsScreen.this.height - 65 + 4, 18);

            for (Language language : LanguageOptionsScreen.this.languageManager.getLanguages()) {
                LanguageOptionsScreen.C_4364694.C_9317755 c_9317755 = new LanguageOptionsScreen.C_4364694.C_9317755(language);
                this.addEntry(c_9317755);
                if (LanguageOptionsScreen.this.languageManager.getLanguage().getCode().equals(language.getCode())) {
                    this.setSelected(c_9317755);
                }
            }

            if (this.getSelected() != null) {
                this.centerScrollOn(this.getSelected());
            }
        }

        @Override
        protected int getScrollbarPosition() {
            return super.getScrollbarPosition() + 20;
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        public void setSelected(@Nullable LanguageOptionsScreen.C_4364694.C_9317755 c_9317755) {
            super.setSelected(c_9317755);
            if (c_9317755 != null) {
                NarratorChatListener.INSTANCE.m_5113231(new TranslatableText("narrator.select", c_9317755.f_1822943).getString());
            }
        }

        @Override
        protected void renderBackground() {
            LanguageOptionsScreen.this.renderBackground();
        }

        @Override
        protected boolean isFocused() {
            return LanguageOptionsScreen.this.getFocused() == this;
        }

        @Environment(EnvType.CLIENT)
        public class C_9317755 extends C_6274072.C_7057267<LanguageOptionsScreen.C_4364694.C_9317755> {
            private final Language f_1822943;

            public C_9317755(Language language) {
                this.f_1822943 = language;
            }

            @Override
            public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                LanguageOptionsScreen.this.font.setBidirectional(true);
                C_4364694.this.drawCenteredString(LanguageOptionsScreen.this.font, this.f_1822943.toString(), C_4364694.this.width / 2, j + 1, 16777215);
                LanguageOptionsScreen.this.font.setBidirectional(LanguageOptionsScreen.this.languageManager.getLanguage().isBidirectional());
            }

            @Override
            public boolean mouseClicked(double d, double e, int i) {
                if (i == 0) {
                    this.m_7925060();
                    return true;
                } else {
                    return false;
                }
            }

            private void m_7925060() {
                C_4364694.this.setSelected(this);
            }
        }
    }
}

