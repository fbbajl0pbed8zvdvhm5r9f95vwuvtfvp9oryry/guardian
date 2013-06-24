package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ChatOptionsScreen extends Screen {
    private static final GameOptions__Option[] CHAT_OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.CHAT_VISIBILITY,
        GameOptions__Option.CHAT_COLOR,
        GameOptions__Option.CHAT_LINKS,
        GameOptions__Option.CHAT_OPACITY,
        GameOptions__Option.CHAT_LINKS_PROMPT,
        GameOptions__Option.CHAT_SCALE,
        GameOptions__Option.CHAT_HEIGHT_FOCUSED,
        GameOptions__Option.CHAT_HEIGHT_UNFOCUSED,
        GameOptions__Option.CHAT_WIDTH
    };
    private static final GameOptions__Option[] CAPE_OPTIONS = new GameOptions__Option[]{GameOptions__Option.SHOW_CAPE};
    private final Screen parent;
    private final GameOptions options;
    private String chatOptionsTitle;
    private String multiplayerOptionsTitle;
    private int seperatorWidth;

    public ChatOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.chatOptionsTitle = I18n.translate("options.chat.title");
        this.multiplayerOptionsTitle = I18n.translate("options.multiplayer.title");

        for (GameOptions__Option var5 : CHAT_OPTIONS) {
            if (var5.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var5.getId(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var5,
                            this.options.getAsString(var5),
                            this.options.getFloat(var5)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var5, this.options.getAsString(var5)
                        )
                    );
            }

            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.seperatorWidth = this.height / 6 + 24 * (var1 >> 1);
        var1 += 2;

        for (GameOptions__Option var10 : CAPE_OPTIONS) {
            if (var10.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var10.getId(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var10,
                            this.options.getAsString(var10),
                            this.options.getFloat(var10)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var10.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var10, this.options.getAsString(var10)
                        )
                    );
            }

            var1++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.set(((OptionButtonWidget)var1).getOption(), 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.chatOptionsTitle, this.width / 2, 20, 16777215);
        this.drawCenteredString(this.textRenderer, this.multiplayerOptionsTitle, this.width / 2, this.seperatorWidth + 7, 16777215);
        super.render(var1, var2, var3);
    }
}

