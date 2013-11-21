package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1813;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.StreamError;
import net.minecraft.client.twitch.TwitchAuth;
import net.minecraft.text.TranslatableText;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class SettingsScreen extends Screen {
    private static final GameOption[] field_1216 = new GameOption[]{GameOption.FOV, GameOption.DIFFICULTY};
    private final Screen parent;
    private final GameOptions options;
    protected String title = "Options";

    public SettingsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void method_21947() {
        int var1 = 0;
        this.title = I18n.translate("options.title");

        for (GameOption var5 : field_1216) {
            if (var5.method_879()) {
                this.field_22537
                    .add(
                        new OptionSliderWidget(
                            var5.method_882(), this.field_22535 / 2 - 155 + var1 % 2 * 160, this.field_22536 / 6 - 12 + 24 * (var1 >> 1), var5
                        )
                    );
            } else {
                OptionButtonWidget var6 = new OptionButtonWidget(
                    var5.method_882(),
                    this.field_22535 / 2 - 155 + var1 % 2 * 160,
                    this.field_22536 / 6 - 12 + 24 * (var1 >> 1),
                    var5,
                    this.options.getStringOption(var5)
                );
                if (var5 == GameOption.DIFFICULTY && this.field_22534.world != null && this.field_22534.world.getLevelProperties().isHardcore()) {
                    var6.field_22511 = false;
                    var6.field_22510 = I18n.translate("options.difficulty") + ": " + I18n.translate("options.difficulty.hardcore");
                }

                this.field_22537.add(var6);
            }

            var1++;
        }

        this.field_22537.add(new class_1813(this, 8675309, this.field_22535 / 2 + 2, this.field_22536 / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
        this.field_22537.add(new ButtonWidget(106, this.field_22535 / 2 - 152, this.field_22536 / 6 + 72 - 6, 150, 20, I18n.translate("options.sounds")));
        this.field_22537.add(new ButtonWidget(107, this.field_22535 / 2 + 2, this.field_22536 / 6 + 72 - 6, 150, 20, I18n.translate("options.stream")));
        this.field_22537.add(new ButtonWidget(101, this.field_22535 / 2 - 152, this.field_22536 / 6 + 96 - 6, 150, 20, I18n.translate("options.video")));
        this.field_22537.add(new ButtonWidget(100, this.field_22535 / 2 + 2, this.field_22536 / 6 + 96 - 6, 150, 20, I18n.translate("options.controls")));
        this.field_22537.add(new ButtonWidget(102, this.field_22535 / 2 - 152, this.field_22536 / 6 + 120 - 6, 150, 20, I18n.translate("options.language")));
        this.field_22537
            .add(new ButtonWidget(103, this.field_22535 / 2 + 2, this.field_22536 / 6 + 120 - 6, 150, 20, I18n.translate("options.multiplayer.title")));
        this.field_22537
            .add(new ButtonWidget(105, this.field_22535 / 2 - 152, this.field_22536 / 6 + 144 - 6, 150, 20, I18n.translate("options.resourcepack")));
        this.field_22537.add(new ButtonWidget(104, this.field_22535 / 2 + 2, this.field_22536 / 6 + 144 - 6, 150, 20, I18n.translate("options.snooper.view")));
        this.field_22537.add(new ButtonWidget(200, this.field_22535 / 2 - 100, this.field_22536 / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.field_22510 = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 8675309) {
                this.field_22534.gameRenderer.superSecretSettings();
            }

            if (var1.id == 101) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new LanguageOptionsScreen(this, this.options, this.field_22534.getLanguageManager()));
            }

            if (var1.id == 103) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.field_22534.options.save();
                this.field_22534.setScreen(this.parent);
            }

            if (var1.id == 105) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new ResourcePackScreen(this));
            }

            if (var1.id == 106) {
                this.field_22534.options.save();
                this.field_22534.setScreen(new SoundsScreen(this, this.options));
            }

            if (var1.id == 107) {
                this.field_22534.options.save();
                TwitchAuth var2 = this.field_22534.getTwitchStreamProvider();
                if (!var2.method_7243()) {
                    if (var2.method_7244() == ErrorCode.TTV_EC_OS_TOO_OLD) {
                        if (MinecraftClient.IS_MAC) {
                            this.field_22534.setScreen(new TwitchErrorScreen(this, StreamError.UNSUPPORTED_MAC));
                        } else {
                            this.field_22534.setScreen(new TwitchErrorScreen(this, StreamError.UNSUPPORTED_OS));
                        }
                    } else {
                        this.field_22534
                            .setScreen(
                                new TwitchErrorScreen(
                                    this,
                                    StreamError.INITIALIZATION_FAILURE,
                                    new TranslatableText("stream.unavailable.initializationFailure.extra", ErrorCode.getString(var2.method_7244()))
                                )
                            );
                    }
                } else if (!var2.method_7245()) {
                    this.field_22534.setScreen(new TwitchErrorScreen(this, StreamError.NOT_ONLINE));
                } else if (var2.method_7255()) {
                    this.field_22534.setScreen(new StreamScreen(this, this.options));
                } else if (this.field_22534.getSession().getSessionId().length() <= 2) {
                    this.field_22534.setScreen(new TwitchErrorScreen(this, StreamError.NOT_ONLINE));
                } else {
                    this.field_22534.setScreen(new TwitchErrorScreen(this, StreamError.NOT_LOGGED_IN));
                }
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 15, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

