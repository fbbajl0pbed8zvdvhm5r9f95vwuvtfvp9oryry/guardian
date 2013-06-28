package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_394;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ChatOptionsScreen extends Screen {
    private static final GameOption[] field_1062 = new GameOption[]{
        GameOption.CHAT_VISIBILITY,
        GameOption.CHAT_COLOR,
        GameOption.CHAT_LINKS,
        GameOption.CHAT_OPACITY,
        GameOption.CHAT_LINKS_PROMPT,
        GameOption.CHAT_SCALE,
        GameOption.CHAT_HEIGHT_FOCUSED,
        GameOption.CHAT_HEIGHT_UNFOCUSED,
        GameOption.CHAT_WIDTH
    };
    private static final GameOption[] field_5057 = new GameOption[]{GameOption.SHOW_CAPE};
    private final Screen parent;
    private final GameOptions options;
    private String title;
    private String field_5058;
    private int field_5059;

    public ChatOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.method_5933("options.chat.title");
        this.field_5058 = I18n.method_5933("options.multiplayer.title");

        for (GameOption var5 : field_1062) {
            if (var5.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var5.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var5,
                            this.options.getStringOption(var5),
                            this.options.getFLoatOption(var5)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var5.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var5,
                            this.options.getStringOption(var5)
                        )
                    );
            }

            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.field_5059 = this.height / 6 + 24 * (var1 >> 1);
        var1 += 2;

        for (GameOption var10 : field_5057) {
            if (var10.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var10.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var10,
                            this.options.getStringOption(var10),
                            this.options.getFLoatOption(var10)
                        )
                    );
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var10.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var10,
                            this.options.getStringOption(var10)
                        )
                    );
            }

            var1++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.method_5933("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.message = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 200) {
                this.client.options.save();
                this.client.setScreen(this.parent);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        this.drawCenteredString(this.textRenderer, this.field_5058, this.width / 2, this.field_5059 + 7, 16777215);
        super.render(var1, var2, var3);
    }
}

