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
import net.minecraft.unmapped.C_01559903;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected final Screen parent;
    private LanguageOptionsScreen.C_07646499 languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget f_51203792;
    private C_01559903 doneButton;
    private int f_33090021 = -1;

    public LanguageOptionsScreen(Screen screen, GameOptions gameOptions, LanguageManager languageManager) {
        this.parent = screen;
        this.options = gameOptions;
        this.languageManager = languageManager;
    }

    @Override
    protected void init() {
        this.languageSelectionListWidget = new LanguageOptionsScreen.C_07646499(this.minecraft);
        this.children.add(this.languageSelectionListWidget);
        this.f_51203792 = this.addButton(
            new OptionButtonWidget(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.m_71416015(this.options)
            ) {
                @Override
                public void m_83430595() {
                    Option.FORCE_UNICODE_FONT.m_79837481(LanguageOptionsScreen.this.options);
                    LanguageOptionsScreen.this.options.save();
                    this.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(LanguageOptionsScreen.this.options));
                    LanguageOptionsScreen.this.m_42796362();
                }
            }
        );
        this.doneButton = this.addButton(
            new C_01559903(this.width / 2 - 155 + 160, this.height - 38, 150, 20, I18n.translate("gui.done")) {
                @Override
                public void m_83430595() {
                    if (LanguageOptionsScreen.this.f_33090021 > -1) {
                        LanguageOptionsScreen.C_65618544 c_65618544 = LanguageOptionsScreen.this.languageSelectionListWidget
                            .getChildren()
                            .get(LanguageOptionsScreen.this.f_33090021);
                        if (!c_65618544.f_48348392.getCode().equals(LanguageOptionsScreen.this.languageManager.getLanguage().getCode())) {
                            LanguageOptionsScreen.this.languageManager.setLanguage(c_65618544.f_48348392);
                            LanguageOptionsScreen.this.options.language = c_65618544.f_48348392.getCode();
                            LanguageOptionsScreen.this.minecraft.reloadResources();
                            LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.isBidirectional());
                            LanguageOptionsScreen.this.doneButton.setMessage(I18n.translate("gui.done"));
                            LanguageOptionsScreen.this.f_51203792.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(LanguageOptionsScreen.this.options));
                            LanguageOptionsScreen.this.options.save();
                        }
                    }

                    LanguageOptionsScreen.this.minecraft.openScreen(LanguageOptionsScreen.this.parent);
                }
            }
        );
        super.init();
    }

    private void m_42796362() {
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
    class C_07646499 extends EntryListWidget<LanguageOptionsScreen.C_65618544> {
        public C_07646499(Minecraft minecraft) {
            super(minecraft, LanguageOptionsScreen.this.width, LanguageOptionsScreen.this.height, 32, LanguageOptionsScreen.this.height - 65 + 4, 18);

            for (Language language : LanguageOptionsScreen.this.languageManager.getLanguages()) {
                LanguageOptionsScreen.C_65618544 c_65618544 = LanguageOptionsScreen.this.new C_65618544(language);
                int i = this.add(c_65618544);
                if (LanguageOptionsScreen.this.languageManager.getLanguage().getCode().equals(language.getCode())) {
                    LanguageOptionsScreen.this.f_33090021 = i;
                }
            }

            if (LanguageOptionsScreen.this.f_33090021 >= 0) {
                this.scrollToEntry(LanguageOptionsScreen.this.f_33090021);
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == LanguageOptionsScreen.this.f_33090021;
        }

        @Override
        public boolean m_09071144() {
            return true;
        }

        @Override
        protected void m_59847856(int i) {
            LanguageOptionsScreen.this.f_33090021 = MathHelper.clamp(LanguageOptionsScreen.this.f_33090021 + i, 0, this.size() - 1);
            if (LanguageOptionsScreen.this.f_33090021 >= 0) {
                this.m_05038732(this.getChildren().get(LanguageOptionsScreen.this.f_33090021));
            }
        }

        @Override
        protected void renderBackground() {
            LanguageOptionsScreen.this.renderBackground();
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && LanguageOptionsScreen.this.f_33090021 < 0 && this.size() > 0) {
                LanguageOptionsScreen.this.f_33090021 = 0;
            }
        }

        @Override
        protected boolean m_19054968() {
            return LanguageOptionsScreen.this.getFocused() == this;
        }
    }

    @Environment(EnvType.CLIENT)
    public class C_65618544 extends EntryListWidget.Entry<LanguageOptionsScreen.C_65618544> {
        private final Language f_48348392;

        public C_65618544(Language language) {
            this.f_48348392 = language;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            LanguageOptionsScreen.this.textRenderer.setBidirectional(true);
            LanguageOptionsScreen.this.drawCenteredString(
                LanguageOptionsScreen.this.textRenderer, this.f_48348392.toString(), LanguageOptionsScreen.this.width / 2, this.getY() + 1, 16777215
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
            LanguageOptionsScreen.this.f_33090021 = this.list.getChildren().indexOf(this);
        }
    }
}

