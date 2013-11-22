package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
import java.net.URI;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.StreamError;
import net.minecraft.client.util.NullTwitchStream;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class TwitchErrorScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Text unavailableText = new TranslatableText("stream.unavailable.title");
    private final Screen parent;
    private final StreamError field_7874;
    private final TranslatableText errorDetails;
    private final List errorMessages = Lists.newArrayList();

    public TwitchErrorScreen(Screen var1, StreamError var2) {
        this(var1, var2, null);
    }

    public TwitchErrorScreen(Screen var1, StreamError var2, TranslatableText var3) {
        this.parent = var1;
        this.field_7874 = var2;
        this.errorDetails = var3;
    }

    @Override
    public void method_21947() {
        if (this.errorMessages.isEmpty()) {
            this.errorMessages.addAll(this.field_22540.wrapLines(this.field_7874.method_6831().asFormattedString(), (int)(this.field_22535 * 0.75F)));
            if (this.errorDetails != null) {
                this.errorMessages.add("");
                this.errorMessages.add(this.errorDetails.computeValue());
            }
        }

        if (this.field_7874.method_6832() != null) {
            this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 - 50, 150, 20, I18n.translate("gui.cancel")));
            this.field_22537
                .add(
                    new ButtonWidget(
                        1, this.field_22535 / 2 - 155 + 160, this.field_22536 - 50, 150, 20, I18n.translate(this.field_7874.method_6832().asFormattedString())
                    )
                );
        } else {
            this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 75, this.field_22536 - 50, 150, 20, I18n.translate("gui.cancel")));
        }
    }

    @Override
    public void method_21933() {
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        int var4 = Math.max((int)(this.field_22536 * 0.85 / 2.0 - this.errorMessages.size() * this.field_22540.fontHeight / 2.0F), 50);
        this.method_21881(this.field_22540, this.unavailableText.asFormattedString(), this.field_22535 / 2, var4 - this.field_22540.fontHeight * 2, 16777215);

        for (String var6 : this.errorMessages) {
            this.method_21881(this.field_22540, var6, this.field_22535 / 2, var4, 10526880);
            var4 += this.field_22540.fontHeight;
        }

        super.method_21925(var1, var2, var3);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                switch (this.field_7874) {
                    case NOT_LOGGED_IN:
                        this.setUrl("https://account.mojang.com/me/settings");
                        break;
                    case UNSUPPORTED_MAC:
                        this.setUrl("http://www.apple.com/osx/");
                }
            }

            this.field_22534.setScreen(this.parent);
        }
    }

    private void setUrl(String var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, new URI(var1));
        } catch (Throwable var4) {
            LOGGER.error("Couldn't open link", var4);
        }
    }

    public static void openNew(Screen var0) {
        MinecraftClient var1 = MinecraftClient.getInstance();
        TwitchStreamProvider var2 = var1.getTwitchStreamProvider();
        if (var2 instanceof NullTwitchStream) {
            if (((NullTwitchStream)var2).getThrowable().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
                var1.setScreen(new TwitchErrorScreen(var0, StreamError.ARCH_MISMATCH));
            } else {
                var1.setScreen(new TwitchErrorScreen(var0, StreamError.UNSUPPORTED_OS));
            }
        } else if (!GLX.advanced) {
            var1.setScreen(new TwitchErrorScreen(var0, StreamError.NO_FBO, new TranslatableText("stream.unavailable.noFbo.extra", GL11.glGetString(7938))));
        } else if (var1.getSession().getSessionId().length() <= 2) {
            var1.setScreen(new TwitchErrorScreen(var0, StreamError.NOT_ONLINE));
        } else if (!var1.method_6626().containsKey("twitch_access_token")) {
            var1.setScreen(new TwitchErrorScreen(var0, StreamError.NOT_LOGGED_IN));
        } else if (!var2.isLoggedIn()) {
            var1.setScreen(new TwitchErrorScreen(var0, StreamError.NOT_ONLINE));
        } else if (!var2.isRunning()) {
            if (var2.getErrorCode() == ErrorCode.TTV_EC_OS_TOO_OLD) {
                if (MinecraftClient.IS_MAC) {
                    var1.setScreen(new TwitchErrorScreen(var0, StreamError.UNSUPPORTED_MAC));
                } else {
                    var1.setScreen(new TwitchErrorScreen(var0, StreamError.UNSUPPORTED_OS));
                }
            } else {
                var1.setScreen(
                    new TwitchErrorScreen(
                        var0,
                        StreamError.INITIALIZATION_FAILURE,
                        new TranslatableText("stream.unavailable.initializationFailure.extra", ErrorCode.getString(var2.getErrorCode()))
                    )
                );
            }
        } else {
            var1.setScreen(new TwitchErrorScreen(var0, StreamError.NOT_LOGGED_IN));
        }
    }
}

