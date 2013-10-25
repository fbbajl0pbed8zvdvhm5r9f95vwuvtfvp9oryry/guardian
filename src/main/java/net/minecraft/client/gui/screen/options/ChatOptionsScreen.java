package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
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
    public void method_21947() {
        int var1 = 0;
        this.title = I18n.translate("options.chat.title");
        this.field_5058 = I18n.translate("options.multiplayer.title");

        for (GameOption var5 : field_1062) {
            if (var5.method_879()) {
                this.field_22537
                    .add(new OptionSliderWidget(var5.method_882(), this.field_22535 / 2 - 155 + var1 % 2 * 160, this.field_22536 / 6 + 24 * (var1 >> 1), var5));
            } else {
                this.field_22537
                    .add(
                        new OptionButtonWidget(
                            var5.method_882(),
                            this.field_22535 / 2 - 155 + var1 % 2 * 160,
                            this.field_22536 / 6 + 24 * (var1 >> 1),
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

        this.field_5059 = this.field_22536 / 6 + 24 * (var1 >> 1);
        var1 += 2;

        for (GameOption var10 : field_5057) {
            if (var10.method_879()) {
                this.field_22537
                    .add(
                        new OptionSliderWidget(var10.method_882(), this.field_22535 / 2 - 155 + var1 % 2 * 160, this.field_22536 / 6 + 24 * (var1 >> 1), var10)
                    );
            } else {
                this.field_22537
                    .add(
                        new OptionButtonWidget(
                            var10.method_882(),
                            this.field_22535 / 2 - 155 + var1 % 2 * 160,
                            this.field_22536 / 6 + 24 * (var1 >> 1),
                            var10,
                            this.options.getStringOption(var10)
                        )
                    );
            }

            var1++;
        }

        this.field_22537.add(new ButtonWidget(200, this.field_22535 / 2 - 100, this.field_22536 / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.field_22510 = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 200) {
                this.field_22534.options.save();
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 20, 16777215);
        this.method_21881(this.field_22540, this.field_5058, this.field_22535 / 2, this.field_5059 + 7, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

