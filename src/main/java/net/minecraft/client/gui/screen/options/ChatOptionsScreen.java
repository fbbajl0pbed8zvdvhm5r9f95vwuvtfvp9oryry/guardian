package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DoubleOptionSliderWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ChatOptionsScreen extends Screen {
    private static final GameOptions.Option[] CHAT_OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.CHAT_VISIBILITY,
        GameOptions.Option.CHAT_COLOR,
        GameOptions.Option.CHAT_LINKS,
        GameOptions.Option.CHAT_OPACITY,
        GameOptions.Option.CHAT_LINKS_PROMPT,
        GameOptions.Option.CHAT_SCALE,
        GameOptions.Option.CHAT_HEIGHT_FOCUSED,
        GameOptions.Option.CHAT_HEIGHT_UNFOCUSED,
        GameOptions.Option.CHAT_WIDTH,
        GameOptions.Option.REDUCED_DEBUG_INFO,
        GameOptions.Option.NARRATOR,
        GameOptions.Option.AUTO_SUGGESTIONS
    };
    private final Screen parent;
    private final GameOptions options;
    private String chatOptionsTitle;
    private OptionButtonWidget narratorToggleButton;

    public ChatOptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        this.chatOptionsTitle = I18n.translate("options.chat.title");
        int i = 0;

        for (GameOptions.Option option : CHAT_OPTIONS) {
            if (option.isFloat()) {
                this.addButton(
                    new DoubleOptionSliderWidget(this.minecraft, option.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option)
                );
            } else {
                OptionButtonWidget optionButtonWidget = new OptionButtonWidget(
                    option.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option, this.options.getAsString(option)
                ) {
                    @Override
                    public void click(double d, double e) {
                        ChatOptionsScreen.this.options.set(this.getOption(), 1);
                        this.setMessage(ChatOptionsScreen.this.options.getAsString(GameOptions.Option.byId(this.id)));
                    }
                };
                this.addButton(optionButtonWidget);
                if (option == GameOptions.Option.NARRATOR) {
                    this.narratorToggleButton = optionButtonWidget;
                    optionButtonWidget.active = NarratorChatListener.INSTANCE.isActive();
                }
            }

            i++;
        }

        this.addButton(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 144, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                ChatOptionsScreen.this.minecraft.options.save();
                ChatOptionsScreen.this.minecraft.openScreen(ChatOptionsScreen.this.parent);
            }
        });
    }

    @Override
    public void close() {
        this.minecraft.options.save();
        super.close();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.chatOptionsTitle, this.width / 2, 20, 16777215);
        super.render(i, j, f);
    }

    public void updateNarratorButtonText() {
        this.narratorToggleButton.setMessage(this.options.getAsString(GameOptions.Option.byId(this.narratorToggleButton.id)));
    }
}

