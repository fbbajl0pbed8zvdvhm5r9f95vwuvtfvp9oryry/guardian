package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.screen.SoundsScreen;
import net.minecraft.client.gui.screen.StreamUnavailableScreen;
import net.minecraft.client.gui.screen.StreamUnavailableScreen__Reason;
import net.minecraft.client.gui.screen.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.Twitch;
import net.minecraft.text.TranslatableText;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class OptionsScreen extends Screen {
    private static final GameOptions__Option[] RENDER_OPTIONS = new GameOptions__Option[]{GameOptions__Option.FOV, GameOptions__Option.DIFFICULTY};
    private final Screen parent;
    private final GameOptions options;
    protected String title = "Options";

    public OptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.title");

        for (GameOptions__Option var5 : RENDER_OPTIONS) {
            if (var5.isFloat()) {
                this.buttons.add(new OptionSliderWidget(var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5));
            } else {
                OptionButtonWidget var6 = new OptionButtonWidget(
                    var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5, this.options.getAsString(var5)
                );
                if (var5 == GameOptions__Option.DIFFICULTY && this.minecraft.world != null && this.minecraft.world.getData().isHardcore()) {
                    var6.active = false;
                    var6.message = I18n.translate("options.difficulty") + ": " + I18n.translate("options.difficulty.hardcore");
                }

                this.buttons.add(var6);
            }

            var1++;
        }

        this.buttons.add(new OptionsScreen__90763435(this, 8675309, this.width / 2 + 2, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
        this.buttons.add(new ButtonWidget(106, this.width / 2 - 152, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.sounds")));
        this.buttons.add(new ButtonWidget(107, this.width / 2 + 2, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.stream")));
        this.buttons.add(new ButtonWidget(101, this.width / 2 - 152, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.video")));
        this.buttons.add(new ButtonWidget(100, this.width / 2 + 2, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.controls")));
        this.buttons.add(new ButtonWidget(102, this.width / 2 - 152, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.language")));
        this.buttons.add(new ButtonWidget(103, this.width / 2 + 2, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.multiplayer.title")));
        this.buttons.add(new ButtonWidget(105, this.width / 2 - 152, this.height / 6 + 144 - 6, 150, 20, I18n.translate("options.resourcepack")));
        this.buttons.add(new ButtonWidget(104, this.width / 2 + 2, this.height / 6 + 144 - 6, 150, 20, I18n.translate("options.snooper.view")));
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.set(((OptionButtonWidget)var1).getOption(), 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
            }

            if (var1.id == 8675309) {
                this.minecraft.gameRenderer.nextShader();
            }

            if (var1.id == 101) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new LanguageOptionsScreen(this, this.options, this.minecraft.getLanguageManager()));
            }

            if (var1.id == 103) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }

            if (var1.id == 105) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ResourcePacksScreen(this));
            }

            if (var1.id == 106) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new SoundsScreen(this, this.options));
            }

            if (var1.id == 107) {
                this.minecraft.options.save();
                Twitch var2 = this.minecraft.getTwitchStream();
                if (!var2.m_47846141()) {
                    if (var2.m_95287937() == ErrorCode.TTV_EC_OS_TOO_OLD) {
                        if (Minecraft.IS_MAC) {
                            this.minecraft.openScreen(new StreamUnavailableScreen(this, StreamUnavailableScreen__Reason.UNSUPPORTED_MAC));
                        } else {
                            this.minecraft.openScreen(new StreamUnavailableScreen(this, StreamUnavailableScreen__Reason.UNSUPPORTED_OS));
                        }
                    } else {
                        this.minecraft
                            .openScreen(
                                new StreamUnavailableScreen(
                                    this,
                                    StreamUnavailableScreen__Reason.INITIALIZATION_FAILURE,
                                    new TranslatableText("stream.unavailable.initializationFailure.extra", ErrorCode.getString(var2.m_95287937()))
                                )
                            );
                    }
                } else if (!var2.m_43446256()) {
                    this.minecraft.openScreen(new StreamUnavailableScreen(this, StreamUnavailableScreen__Reason.NOT_ONLINE));
                } else if (var2.m_17239018()) {
                    this.minecraft.openScreen(new TwitchOptionsScreen(this, this.options));
                } else if (this.minecraft.getSession().getSessionId().length() <= 2) {
                    this.minecraft.openScreen(new StreamUnavailableScreen(this, StreamUnavailableScreen__Reason.NOT_ONLINE));
                } else {
                    this.minecraft.openScreen(new StreamUnavailableScreen(this, StreamUnavailableScreen__Reason.NOT_LOGGED_IN));
                }
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 15, 16777215);
        super.render(var1, var2, var3);
    }
}

