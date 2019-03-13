package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected final Screen parent;
    private LanguageOptionsScreen.C_4364694 languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget f_3258648;
    private C_0818095 doneButton;
    private int f_3718766 = -1;

    public LanguageOptionsScreen(Screen screen, GameOptions gameOptions, LanguageManager languageManager) {
        this.parent = screen;
        this.options = gameOptions;
        this.languageManager = languageManager;
    }

    @Override
    protected void init() {
        this.languageSelectionListWidget = new LanguageOptionsScreen.C_4364694(this.minecraft);
        this.children.add(this.languageSelectionListWidget);
        this.f_3258648 = this.addButton(
            new OptionButtonWidget(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.m_1698520(this.options)
            ) {
                @Override
                public void m_9319498() {
                    Option.FORCE_UNICODE_FONT.m_4316885(LanguageOptionsScreen.this.options);
                    LanguageOptionsScreen.this.options.save();
                    this.setMessage(Option.FORCE_UNICODE_FONT.m_1698520(LanguageOptionsScreen.this.options));
                    LanguageOptionsScreen.this.m_2881622();
                }
            }
        );
        this.doneButton = this.addButton(
            new C_0818095(this.width / 2 - 155 + 160, this.height - 38, 150, 20, I18n.translate("gui.done")) {
                @Override
                public void m_9319498() {
                    if (LanguageOptionsScreen.this.f_3718766 > -1) {
                        LanguageOptionsScreen.C_1427824 c_1427824 = LanguageOptionsScreen.this.languageSelectionListWidget
                            .getChildren()
                            .get(LanguageOptionsScreen.this.f_3718766);
                        if (!c_1427824.f_1822943.getCode().equals(LanguageOptionsScreen.this.languageManager.getLanguage().getCode())) {
                            LanguageOptionsScreen.this.languageManager.setLanguage(c_1427824.f_1822943);
                            LanguageOptionsScreen.this.options.language = c_1427824.f_1822943.getCode();
                            LanguageOptionsScreen.this.minecraft.reloadResources();
                            LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.isBidirectional());
                            LanguageOptionsScreen.this.doneButton.setMessage(I18n.translate("gui.done"));
                            LanguageOptionsScreen.this.f_3258648.setMessage(Option.FORCE_UNICODE_FONT.m_1698520(LanguageOptionsScreen.this.options));
                            LanguageOptionsScreen.this.options.save();
                        }
                    }

                    LanguageOptionsScreen.this.minecraft.openScreen(LanguageOptionsScreen.this.parent);
                }
            }
        );
        super.init();
    }

    private void m_2881622() {
        this.minecraft.onFramebufferResize();
    }

    @Override
    public void render(int i, int j, float f) {
        this.languageSelectionListWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, I18n.translate("options.language"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + I18n.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    public class C_1427824 extends EntryListWidget.Entry<LanguageOptionsScreen.C_1427824> {
        private final Language f_1822943;

        public C_1427824(Language language) {
            this.f_1822943 = language;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            LanguageOptionsScreen.this.textRenderer.setBidirectional(true);
            LanguageOptionsScreen.this.drawCenteredString(
                LanguageOptionsScreen.this.textRenderer, this.f_1822943.toString(), LanguageOptionsScreen.this.width / 2, this.getY() + 1, 16777215
            );
            LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.getLanguage().isBidirectional());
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
            LanguageOptionsScreen.this.f_3718766 = this.list.getChildren().indexOf(this);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_4364694 extends EntryListWidget<LanguageOptionsScreen.C_1427824> {
        public C_4364694(Minecraft minecraft) {
            super(minecraft, LanguageOptionsScreen.this.width, LanguageOptionsScreen.this.height, 32, LanguageOptionsScreen.this.height - 65 + 4, 18);

            for (Language language : LanguageOptionsScreen.this.languageManager.getLanguages()) {
                LanguageOptionsScreen.C_1427824 c_1427824 = LanguageOptionsScreen.this.new C_1427824(language);
                int i = this.add(c_1427824);
                if (LanguageOptionsScreen.this.languageManager.getLanguage().getCode().equals(language.getCode())) {
                    LanguageOptionsScreen.this.f_3718766 = i;
                }
            }

            if (LanguageOptionsScreen.this.f_3718766 >= 0) {
                this.scrollToEntry(LanguageOptionsScreen.this.f_3718766);
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == LanguageOptionsScreen.this.f_3718766;
        }

        @Override
        public boolean m_9957849() {
            return true;
        }

        @Override
        protected void m_4868929(int i) {
            LanguageOptionsScreen.this.f_3718766 = MathHelper.clamp(LanguageOptionsScreen.this.f_3718766 + i, 0, this.size() - 1);
            if (LanguageOptionsScreen.this.f_3718766 >= 0) {
                this.m_2598063(this.getChildren().get(LanguageOptionsScreen.this.f_3718766));
            }
        }

        @Override
        protected void renderBackground() {
            LanguageOptionsScreen.this.renderBackground();
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && LanguageOptionsScreen.this.f_3718766 < 0 && this.size() > 0) {
                LanguageOptionsScreen.this.f_3718766 = 0;
            }
        }

        @Override
        protected boolean m_5773187() {
            return LanguageOptionsScreen.this.getFocused() == this;
        }
    }
}

