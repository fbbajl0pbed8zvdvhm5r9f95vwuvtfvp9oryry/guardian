package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class TwitchUserInfoScreen extends Screen {
    private static final Formatting DARK_GREEN = Formatting.DARK_GREEN;
    private static final Formatting RED = Formatting.RED;
    private static final Formatting DARK_PURPLE = Formatting.DARK_PURPLE;
    private final ChatUserInfo userInfo;
    private final Text userDisplayName;
    private final List f_83876779 = Lists.newArrayList();
    private final TwitchStream stream;
    private int f_47484923;

    public TwitchUserInfoScreen(TwitchStream var1, ChatUserInfo var2) {
        this.stream = var1;
        this.userInfo = var2;
        this.userDisplayName = new LiteralText(var2.displayName);
        this.f_83876779.addAll(m_87876139(var2.modes, var2.subscriptions, var1));
    }

    public static List m_87876139(Set var0, Set var1, TwitchStream var2) {
        String var3 = var2 == null ? null : var2.getChannel();
        boolean var4 = var2 != null && var2.m_78750311();
        ArrayList var5 = Lists.newArrayList();

        for (ChatUserMode var7 : var0) {
            Text var8 = m_22445595(var7, var3, var4);
            if (var8 != null) {
                LiteralText var9 = new LiteralText("- ");
                var9.append(var8);
                var5.add(var9);
            }
        }

        for (ChatUserSubscription var11 : var1) {
            Text var12 = m_56279944(var11, var3, var4);
            if (var12 != null) {
                LiteralText var13 = new LiteralText("- ");
                var13.append(var12);
                var5.add(var13);
            }
        }

        return var5;
    }

    public static Text m_56279944(ChatUserSubscription var0, String var1, boolean var2) {
        TranslatableText var3 = null;
        if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.subscription.subscriber");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.subscription.subscriber.self");
            } else {
                var3 = new TranslatableText("stream.user.subscription.subscriber.other", var1);
            }

            var3.getStyle().setColor(DARK_GREEN);
        } else if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_TURBO) {
            var3 = new TranslatableText("stream.user.subscription.turbo");
            var3.getStyle().setColor(DARK_PURPLE);
        }

        return var3;
    }

    public static Text m_22445595(ChatUserMode var0, String var1, boolean var2) {
        TranslatableText var3 = null;
        if (var0 == ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) {
            var3 = new TranslatableText("stream.user.mode.administrator");
            var3.getStyle().setColor(DARK_PURPLE);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BANNED) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.banned");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.banned.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.banned.other", var1);
            }

            var3.getStyle().setColor(RED);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BROADCASTER) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.broadcaster");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.broadcaster.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.broadcaster.other");
            }

            var3.getStyle().setColor(DARK_GREEN);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.moderator");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.moderator.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.moderator.other", var1);
            }

            var3.getStyle().setColor(DARK_GREEN);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_STAFF) {
            var3 = new TranslatableText("stream.user.mode.staff");
            var3.getStyle().setColor(DARK_PURPLE);
        }

        return var3;
    }

    @Override
    public void init() {
        int var1 = this.width / 3;
        int var2 = var1 - 130;
        this.buttons.add(new ButtonWidget(1, var1 * 0 + var2 / 2, this.height - 70, 130, 20, I18n.translate("stream.userinfo.timeout")));
        this.buttons.add(new ButtonWidget(0, var1 * 1 + var2 / 2, this.height - 70, 130, 20, I18n.translate("stream.userinfo.ban")));
        this.buttons.add(new ButtonWidget(2, var1 * 2 + var2 / 2, this.height - 70, 130, 20, I18n.translate("stream.userinfo.mod")));
        this.buttons.add(new ButtonWidget(5, var1 * 0 + var2 / 2, this.height - 45, 130, 20, I18n.translate("gui.cancel")));
        this.buttons.add(new ButtonWidget(3, var1 * 1 + var2 / 2, this.height - 45, 130, 20, I18n.translate("stream.userinfo.unban")));
        this.buttons.add(new ButtonWidget(4, var1 * 2 + var2 / 2, this.height - 45, 130, 20, I18n.translate("stream.userinfo.unmod")));
        int var3 = 0;

        for (Text var5 : this.f_83876779) {
            var3 = Math.max(var3, this.textRenderer.getWidth(var5.getFormattedString()));
        }

        this.f_47484923 = this.width / 2 - var3 / 2;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.stream.m_60493283("/ban " + this.userInfo.displayName);
            } else if (var1.id == 3) {
                this.stream.m_60493283("/unban " + this.userInfo.displayName);
            } else if (var1.id == 2) {
                this.stream.m_60493283("/mod " + this.userInfo.displayName);
            } else if (var1.id == 4) {
                this.stream.m_60493283("/unmod " + this.userInfo.displayName);
            } else if (var1.id == 1) {
                this.stream.m_60493283("/timeout " + this.userInfo.displayName);
            }

            this.minecraft.openScreen(null);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.userDisplayName.getString(), this.width / 2, 70, 16777215);
        int var4 = 80;

        for (Text var6 : this.f_83876779) {
            this.drawString(this.textRenderer, var6.getFormattedString(), this.f_47484923, var4, 16777215);
            var4 += this.textRenderer.fontHeight;
        }

        super.render(var1, var2, var3);
    }
}

