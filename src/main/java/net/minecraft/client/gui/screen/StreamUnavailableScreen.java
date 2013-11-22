package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.net.URI;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.ErrorTwitchStream;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class StreamUnavailableScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Text title = new TranslatableText("stream.unavailable.title");
    private final Screen parent;
    private final StreamUnavailableScreen__Reason reason;
    private final TranslatableText f_0085159;
    private final List f_3763012 = Lists.newArrayList();

    public StreamUnavailableScreen(Screen var1, StreamUnavailableScreen__Reason var2) {
        this(var1, var2, null);
    }

    public StreamUnavailableScreen(Screen var1, StreamUnavailableScreen__Reason var2, TranslatableText var3) {
        this.parent = var1;
        this.reason = var2;
        this.f_0085159 = var3;
    }

    @Override
    public void init() {
        if (this.f_3763012.isEmpty()) {
            this.f_3763012.addAll(this.textRenderer.split(this.reason.getTitle().getFormattedString(), (int)(this.width * 0.75F)));
            if (this.f_0085159 != null) {
                this.f_3763012.add("");
                this.f_3763012.add(this.f_0085159.getContent());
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
        int var4 = Math.max((int)(this.height * 0.85 / 2.0 - this.f_3763012.size() * this.textRenderer.fontHeight / 2.0F), 50);
        this.drawCenteredString(this.textRenderer, this.title.getFormattedString(), this.width / 2, var4 - this.textRenderer.fontHeight * 2, 16777215);

        for (String var6 : this.f_3763012) {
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
                    case f_8079596:
                        this.m_8312728("https://account.mojang.com/me/settings");
                        break;
                    case f_0370280:
                        this.m_8312728("http://www.apple.com/osx/");
                }
            }

            this.minecraft.openScreen(this.parent);
        }
    }

    private void m_8312728(String var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, new URI(var1));
        } catch (Throwable var4) {
            LOGGER.error("Couldn't open link", var4);
        }
    }

    public static void m_8434758(Screen var0) {
        Minecraft var1 = Minecraft.getInstance();
        TwitchStream var2 = var1.getTwitchStream();
        if (var2 instanceof ErrorTwitchStream) {
            if (((ErrorTwitchStream)var2).getError().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_2140003));
            } else {
                var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_6086609));
            }
        } else if (!GLX.useFramebufferObjects) {
            var1.openScreen(
                new StreamUnavailableScreen(
                    var0, StreamUnavailableScreen__Reason.f_5414682, new TranslatableText("stream.unavailable.noFbo.extra", GL11.glGetString(7938))
                )
            );
        } else if (var1.getSession().getSessionId().length() <= 2) {
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_2887376));
        } else if (!var1.getUserProperties().containsKey("twitch_access_token")) {
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_8079596));
        } else if (!var2.isLoggedIn()) {
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_2887376));
        } else if (!var2.m_2070231()) {
            if (var2.m_3195041() == ErrorCode.TTV_EC_OS_TOO_OLD) {
                if (Minecraft.IS_MAC) {
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_0370280));
                } else {
                    var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_6086609));
                }
            } else {
                var1.openScreen(
                    new StreamUnavailableScreen(
                        var0,
                        StreamUnavailableScreen__Reason.f_7573801,
                        new TranslatableText("stream.unavailable.initializationFailure.extra", ErrorCode.getString(var2.m_3195041()))
                    )
                );
            }
        } else {
            var1.openScreen(new StreamUnavailableScreen(var0, StreamUnavailableScreen__Reason.f_8079596));
        }
    }
}

