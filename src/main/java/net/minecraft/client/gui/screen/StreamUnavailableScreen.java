package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session__Type;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.ErrorTwitchStream;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class StreamUnavailableScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Text title = new TranslatableText("stream.unavailable.title");
    private final Screen parent;
    private final StreamUnavailableScreen__Reason reason;
    private final List f_02372668;
    private final List f_93209956 = Lists.newArrayList();

    public StreamUnavailableScreen(Screen var1, StreamUnavailableScreen__Reason var2) {
        this(var1, var2, null);
    }

    public StreamUnavailableScreen(Screen var1, StreamUnavailableScreen__Reason var2, List var3) {
        this.parent = var1;
        this.reason = var2;
        this.f_02372668 = var3;
    }

    @Override
    public void init() {
        if (this.f_93209956.isEmpty()) {
            this.f_93209956.addAll(this.textRenderer.split(this.reason.getTitle().getFormattedString(), (int)(this.width * 0.75F)));
            if (this.f_02372668 != null) {
                this.f_93209956.add("");

                for (TranslatableText var2 : this.f_02372668) {
                    this.f_93209956.add(var2.getContent());
                }
            }
        }

        if (this.reason.getDescription() != null) {
            this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, this.height - 50, 150, 20, I18n.translate("gui.cancel")));
            this.buttons
                .add(
                    new ButtonWidget(
                        1, this.width / 2 - 155 + 160, this.height - 50, 150, 20, I18n.translate(this.reason.getDescription().getFormattedString())
                    )
                );
        } else {
            this.buttons.add(new ButtonWidget(0, this.width / 2 - 75, this.height - 50, 150, 20, I18n.translate("gui.cancel")));
        }
    }

    @Override
    public void removed() {
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        int var4 = Math.max((int)(this.height * 0.85 / 2.0 - this.f_93209956.size() * this.textRenderer.fontHeight / 2.0F), 50);
        this.drawCenteredString(this.textRenderer, this.title.getFormattedString(), this.width / 2, var4 - this.textRenderer.fontHeight * 2, 16777215);

        for (String var6 : this.f_93209956) {
            this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 10526880);
            var4 += this.textRenderer.fontHeight;
        }

        super.render(var1, var2, var3);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                switch (this.reason) {
                    case ACCOUNT_NOT_BOUND:
                    case FAILED_TWITCH_AUTH:
                        this.m_42386135("https://account.mojang.com/me/settings");
                        break;
                    case ACCOUNT_NOT_MIGRATED:
                        this.m_42386135("https://account.mojang.com/migrate");
                        break;
                    case UNSUPPORTED_OS_MAC:
                        this.m_42386135("http://www.apple.com/osx/");
                        break;
                    case UNKNOWN:
                    case LIBRARY_FAILURE:
                    case INITIALIZATION_FAILURE:
                        this.m_42386135("http://mojang.atlassian.net/browse/MC");
                }
            }

            this.minecraft.openScreen(this.parent);
        }
    }

    private void m_42386135(String var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, new URI(var1));
        } catch (Throwable var4) {
            LOGGER.error("Couldn't open link", var4);
        }
    }

    public static void m_90754652(Screen var0) {
        Minecraft var1 = Minecraft.getInstance();
        TwitchStream var2 = var1.getTwitchStream();
        if (!GLX.useFramebufferObjects) {
            ArrayList var3 = Lists.newArrayList();
            var3.add(new TranslatableText("stream.unavailable.no_fbo.version", GL11.glGetString(7938)));
            var3.add(new TranslatableText("stream.unavailable.no_fbo.blend", GLContext.getCapabilities().GL_EXT_blend_func_separate));
            var3.add(new TranslatableText("stream.unavailable.no_fbo.arb", GLContext.getCapabilities().GL_ARB_framebuffer_object));
            var3.add(new TranslatableText("stream.unavailable.no_fbo.ext", GLContext.getCapabilities().GL_EXT_framebuffer_object));
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.NO_FBO, var3));
        } else if (var2 instanceof ErrorTwitchStream) {
            if (((ErrorTwitchStream)var2).getError().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.LIBRARY_ARCH_MISMATCH));
            } else {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.LIBRARY_FAILURE));
            }
        } else if (!var2.m_47846141() && var2.m_95287937() == ErrorCode.TTV_EC_OS_TOO_OLD) {
            switch (Utils.getOS()) {
                case WINDOWS:
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.UNSUPPORTED_OS_WINDOWS));
                    break;
                case MACOS:
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.UNSUPPORTED_OS_MAC));
                    break;
                default:
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.UNSUPPORTED_OS_OTHER));
            }
        } else if (!var1.getUserProperties().containsKey("twitch_access_token")) {
            if (var1.getSession().getType() == Session__Type.LEGACY) {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.ACCOUNT_NOT_MIGRATED));
            } else {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.ACCOUNT_NOT_BOUND));
            }
        } else if (!var2.isLoggedIn()) {
            switch (var2.getErrorReason()) {
                case INVALID_TOKEN:
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.FAILED_TWITCH_AUTH));
                    break;
                case ERROR:
                default:
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.FAILED_TWITCH_AUTH_ERROR));
            }
        } else if (var2.m_95287937() != null) {
            List var4 = Arrays.asList(new TranslatableText("stream.unavailable.initialization_failure.extra", ErrorCode.getString(var2.m_95287937())));
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.INITIALIZATION_FAILURE, var4));
        } else {
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.UNKNOWN));
        }
    }
}

