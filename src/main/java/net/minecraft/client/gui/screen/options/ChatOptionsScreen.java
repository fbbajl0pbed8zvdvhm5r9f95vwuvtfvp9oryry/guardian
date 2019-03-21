package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class ChatOptionsScreen extends Screen {
    private static final Option[] CHAT_OPTIONS = new Option[]{
        Option.CHAT_VISIBILITY,
        Option.CHAT_COLOR,
        Option.CHAT_LINKS,
        Option.CHAT_LINKS_PROMPT,
        Option.CHAT_OPACITY,
        Option.TEXT_BACKGROUND_OPACITY,
        Option.CHAT_SCALE,
        Option.CHAT_WIDTH,
        Option.CHAT_HEIGHT_FOCUSED,
        Option.CHAT_HEIGHT_UNFOCUSED,
        Option.REDUCED_DEBUG_INFO,
        Option.AUTO_SUGGESTIONS,
        Option.NARRATOR
    };
    private final Screen parent;
    private final GameOptions options;
    private ButtonWidget narratorToggleButton;

    public ChatOptionsScreen(Screen screen, GameOptions gameOptions) {
        super(new TranslatableText("options.chat.title"));
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        int i = 0;

        for (Option option : CHAT_OPTIONS) {
            int j = this.width / 2 - 155 + i % 2 * 160;
            int k = this.height / 6 + 24 * (i >> 1);
            ButtonWidget buttonWidget = this.addButton(option.createButton(this.minecraft.options, j, k, 150));
            if (option == Option.NARRATOR) {
                this.narratorToggleButton = buttonWidget;
                buttonWidget.active = NarratorChatListener.INSTANCE.isActive();
            }

            i++;
        }

        this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                this.height / 6 + 24 * (i + 1) / 2,
                200,
                20,
                I18n.translate("gui.done"),
                c_01559903 -> this.minecraft.openScreen(this.parent)
            )
        );
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, 16777215);
        super.render(i, j, f);
    }

    public void updateNarratorButtonText() {
        this.narratorToggleButton.setMessage(Option.NARRATOR.m_98884569(this.options));
    }
}

