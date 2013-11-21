package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class StreamUtilitiesScreen extends Screen {
    private static final Formatting DARK_GREEN = Formatting.DARK_GREEN;
    private static final Formatting RED = Formatting.RED;
    private static final Formatting DARK_PURPLE = Formatting.DARK_PURPLE;
    private final ChatUserInfo chatUserInfo;
    private final Text chatUserName;
    private final List displayTexts = Lists.newArrayList();
    private final TwitchStreamProvider twitchStreamProvider;
    private int textX;

    public StreamUtilitiesScreen(TwitchStreamProvider var1, ChatUserInfo var2) {
        this.twitchStreamProvider = var1;
        this.chatUserInfo = var2;
        this.chatUserName = new LiteralText(var2.displayName);
        this.displayTexts.addAll(getDisplayTexts(var2.modes, var2.subscriptions, var1));
    }

    public static List getDisplayTexts(Set var0, Set var1, TwitchStreamProvider var2) {
        String var3 = var2 == null ? null : var2.getCurrentChannelName();
        boolean var4 = var2 != null && var2.isChannelNameSet();
        ArrayList var5 = Lists.newArrayList();

        for (ChatUserMode var7 : var0) {
            Text var8 = getUserModeText(var7, var3, var4);
            if (var8 != null) {
                LiteralText var9 = new LiteralText("- ");
                var9.append(var8);
                var5.add(var9);
            }
        }

        for (ChatUserSubscription var11 : var1) {
            Text var12 = getSubscriberText(var11, var3, var4);
            if (var12 != null) {
                LiteralText var13 = new LiteralText("- ");
                var13.append(var12);
                var5.add(var13);
            }
        }

        return var5;
    }

    public static Text getSubscriberText(ChatUserSubscription var0, String var1, boolean var2) {
        TranslatableText var3 = null;
        if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.subscription.subscriber");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.subscription.subscriber.self");
            } else {
                var3 = new TranslatableText("stream.user.subscription.subscriber.other", var1);
            }

            var3.getStyle().setFormatting(DARK_GREEN);
        } else if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_TURBO) {
            var3 = new TranslatableText("stream.user.subscription.turbo");
            var3.getStyle().setFormatting(DARK_PURPLE);
        }

        return var3;
    }

    public static Text getUserModeText(ChatUserMode var0, String var1, boolean var2) {
        TranslatableText var3 = null;
        if (var0 == ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) {
            var3 = new TranslatableText("stream.user.mode.administrator");
            var3.getStyle().setFormatting(DARK_PURPLE);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BANNED) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.banned");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.banned.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.banned.other", var1);
            }

            var3.getStyle().setFormatting(RED);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BROADCASTER) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.broadcaster");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.broadcaster.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.broadcaster.other");
            }

            var3.getStyle().setFormatting(DARK_GREEN);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) {
            if (var1 == null) {
                var3 = new TranslatableText("stream.user.mode.moderator");
            } else if (var2) {
                var3 = new TranslatableText("stream.user.mode.moderator.self");
            } else {
                var3 = new TranslatableText("stream.user.mode.moderator.other", var1);
            }

            var3.getStyle().setFormatting(DARK_GREEN);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_STAFF) {
            var3 = new TranslatableText("stream.user.mode.staff");
            var3.getStyle().setFormatting(DARK_PURPLE);
        }

        return var3;
    }

    @Override
    public void method_21947() {
        int var1 = this.field_22535 / 3;
        int var2 = var1 - 130;
        this.field_22537.add(new ButtonWidget(1, var1 * 0 + var2 / 2, this.field_22536 - 70, 130, 20, I18n.translate("stream.userinfo.timeout")));
        this.field_22537.add(new ButtonWidget(0, var1 * 1 + var2 / 2, this.field_22536 - 70, 130, 20, I18n.translate("stream.userinfo.ban")));
        this.field_22537.add(new ButtonWidget(2, var1 * 2 + var2 / 2, this.field_22536 - 70, 130, 20, I18n.translate("stream.userinfo.mod")));
        this.field_22537.add(new ButtonWidget(5, var1 * 0 + var2 / 2, this.field_22536 - 45, 130, 20, I18n.translate("gui.cancel")));
        this.field_22537.add(new ButtonWidget(3, var1 * 1 + var2 / 2, this.field_22536 - 45, 130, 20, I18n.translate("stream.userinfo.unban")));
        this.field_22537.add(new ButtonWidget(4, var1 * 2 + var2 / 2, this.field_22536 - 45, 130, 20, I18n.translate("stream.userinfo.unmod")));
        int var3 = 0;

        for (Text var5 : this.displayTexts) {
            var3 = Math.max(var3, this.field_22540.getStringWidth(var5.asFormattedString()));
        }

        this.textX = this.field_22535 / 2 - var3 / 2;
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 0) {
                this.twitchStreamProvider.sendChatMessage("/ban " + this.chatUserInfo.displayName);
            } else if (var1.id == 3) {
                this.twitchStreamProvider.sendChatMessage("/unban " + this.chatUserInfo.displayName);
            } else if (var1.id == 2) {
                this.twitchStreamProvider.sendChatMessage("/mod " + this.chatUserInfo.displayName);
            } else if (var1.id == 4) {
                this.twitchStreamProvider.sendChatMessage("/unmod " + this.chatUserInfo.displayName);
            } else if (var1.id == 1) {
                this.twitchStreamProvider.sendChatMessage("/timeout " + this.chatUserInfo.displayName);
            }

            this.field_22534.setScreen(null);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.chatUserName.asUnformattedString(), this.field_22535 / 2, 70, 16777215);
        int var4 = 80;

        for (Text var6 : this.displayTexts) {
            this.method_21884(this.field_22540, var6.asFormattedString(), this.textX, var4, 16777215);
            var4 += this.field_22540.fontHeight;
        }

        super.method_21925(var1, var2, var3);
    }
}

