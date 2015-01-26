package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StreamIngestScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class TwitchOptionsScreen extends Screen {
    private static final GameOptions.Option[] STREAMING_OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.STREAM_BYTES_PER_PIXEL,
        GameOptions.Option.STREAM_FPS,
        GameOptions.Option.STREAM_KBPS,
        GameOptions.Option.STREAM_SEND_METADATA,
        GameOptions.Option.STREAM_VOLUME_MIC,
        GameOptions.Option.STREAM_VOLUME_SYSTEM,
        GameOptions.Option.STREAM_MIC_TOGGLE_BEHAVIOR,
        GameOptions.Option.STREAM_COMPRESSION
    };
    private static final GameOptions.Option[] CHAT_OPTIONS = new GameOptions.Option[]{
        GameOptions.Option.STREAM_CHAT_ENABLED, GameOptions.Option.STREAM_CHAT_USER_FILTER
    };
    private final Screen parent;
    private final GameOptions options;
    private String title;
    private String chatTitle;
    private int chatTitleY;
    private boolean warning = false;

    public TwitchOptionsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    public void init() {
        int i = 0;
        this.title = I18n.translate("options.stream.title");
        this.chatTitle = I18n.translate("options.stream.chat.title");

        for (GameOptions.Option option : STREAMING_OPTIONS) {
            if (option.isFloat()) {
                this.buttons.add(new OptionSliderWidget(option.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            option.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option, this.options.getAsString(option)
                        )
                    );
            }

            i++;
        }

        if (i % 2 == 1) {
            i++;
        }

        this.chatTitleY = this.height / 6 + 24 * (i >> 1) + 6;
        i += 2;

        for (GameOptions.Option option2 : CHAT_OPTIONS) {
            if (option2.isFloat()) {
                this.buttons.add(new OptionSliderWidget(option2.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option2));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            option2.getId(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), option2, this.options.getAsString(option2)
                        )
                    );
            }

            i++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 155, this.height / 6 + 168, 150, 20, I18n.translate("gui.done")));
        ButtonWidget buttonWidget = new ButtonWidget(201, this.width / 2 + 5, this.height / 6 + 168, 150, 20, I18n.translate("options.stream.ingestSelection"));
        buttonWidget.active = this.minecraft.getTwitchStream().isReadyToBroadcast() && this.minecraft.getTwitchStream().getServers().length > 0
            || this.minecraft.getTwitchStream().isIngestTesting();
        this.buttons.add(buttonWidget);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id < 100 && buttonWidget instanceof OptionButtonWidget) {
                GameOptions.Option option = ((OptionButtonWidget)buttonWidget).getOption();
                this.options.set(option, 1);
                buttonWidget.message = this.options.getAsString(GameOptions.Option.byId(buttonWidget.id));
                if (this.minecraft.getTwitchStream().isBroadcasting()
                    && option != GameOptions.Option.STREAM_CHAT_ENABLED
                    && option != GameOptions.Option.STREAM_CHAT_USER_FILTER) {
                    this.warning = true;
                }
            } else if (buttonWidget instanceof OptionSliderWidget) {
                if (buttonWidget.id == GameOptions.Option.STREAM_VOLUME_MIC.getId()) {
                    this.minecraft.getTwitchStream().updateVolume();
                } else if (buttonWidget.id == GameOptions.Option.STREAM_VOLUME_SYSTEM.getId()) {
                    this.minecraft.getTwitchStream().updateVolume();
                } else if (this.minecraft.getTwitchStream().isBroadcasting()) {
                    this.warning = true;
                }
            }

            if (buttonWidget.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 201) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new StreamIngestScreen(this));
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        this.drawCenteredString(this.textRenderer, this.chatTitle, this.width / 2, this.chatTitleY, 16777215);
        if (this.warning) {
            this.drawCenteredString(
                this.textRenderer, Formatting.RED + I18n.translate("options.stream.changes"), this.width / 2, 20 + this.textRenderer.fontHeight, 16777215
            );
        }

        super.render(i, j, f);
    }
}

