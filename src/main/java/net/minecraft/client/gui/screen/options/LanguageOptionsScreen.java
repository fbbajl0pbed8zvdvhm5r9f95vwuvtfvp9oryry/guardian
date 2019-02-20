package net.minecraft.client.gui.screen.options;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.language.LanguageManager;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected final Screen parent;
    private LanguageOptionsScreen.LanguageSelectionListWidget languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget f_51203792;
    private ButtonWidget doneButton;

    public LanguageOptionsScreen(Screen screen, GameOptions gameOptions, LanguageManager languageManager) {
        this.parent = screen;
        this.options = gameOptions;
        this.languageManager = languageManager;
    }

    @Override
    public GuiEventListener getFocused() {
        return this.languageSelectionListWidget;
    }

    @Override
    protected void init() {
        this.languageSelectionListWidget = new LanguageOptionsScreen.LanguageSelectionListWidget(this.minecraft);
        this.children.add(this.languageSelectionListWidget);
        this.f_51203792 = this.addButton(
            new OptionButtonWidget(
                this.width / 2 - 155, this.height - 38, 150, 20, Option.FORCE_UNICODE_FONT, Option.FORCE_UNICODE_FONT.m_71416015(this.options)
            ) {
                @Override
                public void click(double d, double e) {
                    Option.FORCE_UNICODE_FONT.m_79837481(LanguageOptionsScreen.this.options);
                    LanguageOptionsScreen.this.options.save();
                    this.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(LanguageOptionsScreen.this.options));
                    LanguageOptionsScreen.this.m_42796362();
                }
            }
        );
        this.doneButton = this.addButton(new ButtonWidget(this.width / 2 - 155 + 160, this.height - 38, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                LanguageOptionsScreen.this.minecraft.openScreen(LanguageOptionsScreen.this.parent);
            }
        });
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
    class LanguageSelectionListWidget extends ListWidget {
        private final List<String> languageCodes = Lists.newArrayList();
        private final Map<String, Language> languages = Maps.newHashMap();

        public LanguageSelectionListWidget(Minecraft minecraft) {
            super(minecraft, LanguageOptionsScreen.this.width, LanguageOptionsScreen.this.height, 32, LanguageOptionsScreen.this.height - 65 + 4, 18);

            for (Language language : LanguageOptionsScreen.this.languageManager.getLanguages()) {
                this.languages.put(language.getCode(), language);
                this.languageCodes.add(language.getCode());
            }
        }

        @Override
        protected int size() {
            return this.languageCodes.size();
        }

        @Override
        protected boolean entryClicked(int i, int j, double d, double e) {
            Language language = this.languages.get(this.languageCodes.get(i));
            LanguageOptionsScreen.this.languageManager.setLanguage(language);
            LanguageOptionsScreen.this.options.language = language.getCode();
            this.minecraft.reloadResources();
            LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.isBidirectional());
            LanguageOptionsScreen.this.doneButton.setMessage(I18n.translate("gui.done"));
            LanguageOptionsScreen.this.f_51203792.setMessage(Option.FORCE_UNICODE_FONT.m_71416015(LanguageOptionsScreen.this.options));
            LanguageOptionsScreen.this.options.save();
            LanguageOptionsScreen.this.m_42796362();
            return true;
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return this.languageCodes.get(i).equals(LanguageOptionsScreen.this.languageManager.getLanguage().getCode());
        }

        @Override
        protected int getHeight() {
            return this.size() * 18;
        }

        @Override
        protected void renderBackground() {
            LanguageOptionsScreen.this.renderBackground();
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            LanguageOptionsScreen.this.textRenderer.setBidirectional(true);
            this.drawCenteredString(
                LanguageOptionsScreen.this.textRenderer, this.languages.get(this.languageCodes.get(i)).toString(), this.width / 2, k + 1, 16777215
            );
            LanguageOptionsScreen.this.textRenderer.setBidirectional(LanguageOptionsScreen.this.languageManager.getLanguage().isBidirectional());
        }
    }
}

