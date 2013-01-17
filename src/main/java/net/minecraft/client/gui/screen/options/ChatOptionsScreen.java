package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.locale.Language;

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
    private int seperatorWidth = 0;

    public ChatOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        int var2 = 0;
        this.chatOptionsTitle = var1.translate("options.chat.title");
        this.multiplayerOptionsTitle = var1.translate("options.multiplayer.title");

        for (GameOptions__Option var6 : CHAT_OPTIONS) {
            if (var6.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var6.getId(),
                            this.width / 2 - 155 + var2 % 2 * 160,
                            this.height / 6 + 24 * (var2 >> 1),
                            var6,
                            this.options.getAsString(var6),
                            this.options.getFloat(var6)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var6.getId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var6, this.options.getAsString(var6)
                        )
                    );
            }

            var2++;
        }

        if (var2 % 2 == 1) {
            var2++;
        }

        this.seperatorWidth = this.height / 6 + 24 * (var2 >> 1);
        var2 += 2;

        for (GameOptions__Option var11 : CAPE_OPTIONS) {
            if (var11.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var11.getId(),
                            this.width / 2 - 155 + var2 % 2 * 160,
                            this.height / 6 + 24 * (var2 >> 1),
                            var11,
                            this.options.getAsString(var11),
                            this.options.getFloat(var11)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var11.getId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var11, this.options.getAsString(var11)
                        )
                    );
            }

            var2++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, var1.translate("gui.done")));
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

