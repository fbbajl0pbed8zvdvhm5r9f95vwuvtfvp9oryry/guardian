package net.minecraft.client.gui.chat;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatMessage;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.entity.living.player.ChatVisibility;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatGui extends GuiElement {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final List<String> recentMessages = Lists.newArrayList();
    private final List<ChatMessage> messages = Lists.newArrayList();
    private final List<ChatMessage> trimmedMessages = Lists.newArrayList();
    private int scroll;
    private boolean hasNewMessagesSinceScroll;

    public ChatGui(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(int i) {
        if (this.minecraft.options.chatVisibility != ChatVisibility.HIDDEN) {
            int j = this.getVisibleLineCount();
            int k = this.trimmedMessages.size();
            if (k > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                double d = this.getChatScale();
                int l = MathHelper.ceil(this.getWidth() / d);
                GlStateManager.pushMatrix();
                GlStateManager.translatef(2.0F, 8.0F, 0.0F);
                GlStateManager.scaled(d, d, 1.0);
                double e = this.minecraft.options.anaglyph * 0.9F + 0.1F;
                double f = this.minecraft.options.f_0442900;
                int m = 0;

                for (int n = 0; n + this.scroll < this.trimmedMessages.size() && n < j; n++) {
                    ChatMessage chatMessage = this.trimmedMessages.get(n + this.scroll);
                    if (chatMessage != null) {
                        int o = i - chatMessage.getTimeOfCreation();
                        if (o < 200 || bl) {
                            double g = bl ? 1.0 : m_1642782(o);
                            int p = (int)(255.0 * g * e);
                            int q = (int)(255.0 * g * f);
                            m++;
                            if (p > 3) {
                                int r = 0;
                                int s = -n * 9;
                                fill(-2, s - 9, 0 + l + 4, s, q << 24);
                                String string = chatMessage.getText().getFormattedString();
                                GlStateManager.enableBlend();
                                this.minecraft.textRenderer.drawWithShadow(string, 0.0F, s - 8, 16777215 + (p << 24));
                                GlStateManager.disableAlphaTest();
                                GlStateManager.disableBlend();
                            }
                        }
                    }
                }

                if (bl) {
                    int t = 9;
                    GlStateManager.translatef(-3.0F, 0.0F, 0.0F);
                    int u = k * t + k;
                    int v = m * t + m;
                    int w = this.scroll * v / k;
                    int x = v * v / u;
                    if (u != v) {
                        int y = w > 0 ? 170 : 96;
                        int z = this.hasNewMessagesSinceScroll ? 13382451 : 3355562;
                        fill(0, -w, 2, -w - x, z + (y << 24));
                        fill(2, -w, 1, -w - x, 13421772 + (y << 24));
                    }
                }

                GlStateManager.popMatrix();
            }
        }
    }

    private static double m_1642782(int i) {
        double d = i / 200.0;
        d = 1.0 - d;
        d *= 10.0;
        d = MathHelper.clamp(d, 0.0, 1.0);
        return d * d;
    }

    public void clear(boolean bl) {
        this.trimmedMessages.clear();
        this.messages.clear();
        if (bl) {
            this.recentMessages.clear();
        }
    }

    public void addMessage(Text text) {
        this.addMessage(text, 0);
    }

    public void addMessage(Text text, int i) {
        this.addMessage(text, i, this.minecraft.gui.getTicks(), false);
        LOGGER.info("[CHAT] {}", text.getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n"));
    }

    private void addMessage(Text text, int i, int j, boolean bl) {
        if (i != 0) {
            this.removeMessage(i);
        }

        int k = MathHelper.floor(this.getWidth() / this.getChatScale());
        List<Text> list = TextRenderUtils.wrapText(text, k, this.minecraft.textRenderer, false, false);
        boolean bl2 = this.isChatFocused();

        for (Text text2 : list) {
            if (bl2 && this.scroll > 0) {
                this.hasNewMessagesSinceScroll = true;
                this.scroll(1.0);
            }

            this.trimmedMessages.add(0, new ChatMessage(j, text2, i));
        }

        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.remove(this.trimmedMessages.size() - 1);
        }

        if (!bl) {
            this.messages.add(0, new ChatMessage(j, text, i));

            while (this.messages.size() > 100) {
                this.messages.remove(this.messages.size() - 1);
            }
        }
    }

    public void reset() {
        this.trimmedMessages.clear();
        this.resetScroll();

        for (int i = this.messages.size() - 1; i >= 0; i--) {
            ChatMessage chatMessage = this.messages.get(i);
            this.addMessage(chatMessage.getText(), chatMessage.getId(), chatMessage.getTimeOfCreation(), true);
        }
    }

    public List<String> getRecentMessages() {
        return this.recentMessages;
    }

    public void addRecentMessage(String string) {
        if (this.recentMessages.isEmpty() || !this.recentMessages.get(this.recentMessages.size() - 1).equals(string)) {
            this.recentMessages.add(string);
        }
    }

    public void resetScroll() {
        this.scroll = 0;
        this.hasNewMessagesSinceScroll = false;
    }

    public void scroll(double d) {
        this.scroll = (int)(this.scroll + d);
        int i = this.trimmedMessages.size();
        if (this.scroll > i - this.getVisibleLineCount()) {
            this.scroll = i - this.getVisibleLineCount();
        }

        if (this.scroll <= 0) {
            this.scroll = 0;
            this.hasNewMessagesSinceScroll = false;
        }
    }

    @Nullable
    public Text getMessageAt(double d, double e) {
        if (!this.isChatFocused()) {
            return null;
        }

        double f = this.getChatScale();
        double g = d - 2.0;
        double h = this.minecraft.window.getGuiScaledHeight() - e - 40.0;
        g = MathHelper.floor(g / f);
        h = MathHelper.floor(h / f);
        if (!(g < 0.0) && !(h < 0.0)) {
            int i = Math.min(this.getVisibleLineCount(), this.trimmedMessages.size());
            if (g <= MathHelper.floor(this.getWidth() / this.getChatScale()) && h < 9 * i + i) {
                int j = (int)(h / 9.0 + this.scroll);
                if (j >= 0 && j < this.trimmedMessages.size()) {
                    ChatMessage chatMessage = this.trimmedMessages.get(j);
                    int k = 0;

                    for (Text text : chatMessage.getText()) {
                        if (text instanceof LiteralText) {
                            k += this.minecraft.textRenderer.getWidth(TextRenderUtils.prepareText(((LiteralText)text).getRawString(), false));
                            if (k > g) {
                                return text;
                            }
                        }
                    }
                }

                return null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public boolean isChatFocused() {
        return this.minecraft.screen instanceof ChatScreen;
    }

    public void removeMessage(int i) {
        Iterator<ChatMessage> iterator = this.trimmedMessages.iterator();

        while (iterator.hasNext()) {
            ChatMessage chatMessage = iterator.next();
            if (chatMessage.getId() == i) {
                iterator.remove();
            }
        }

        iterator = this.messages.iterator();

        while (iterator.hasNext()) {
            ChatMessage chatMessage2 = iterator.next();
            if (chatMessage2.getId() == i) {
                iterator.remove();
                break;
            }
        }
    }

    public int getWidth() {
        return getWidth(this.minecraft.options.chatWidth);
    }

    public int getHeight() {
        return getHeight(this.isChatFocused() ? this.minecraft.options.focusedChatHeight : this.minecraft.options.unfocusedChatHeight);
    }

    public double getChatScale() {
        return this.minecraft.options.chatScale;
    }

    public static int getWidth(double d) {
        int i = 320;
        int j = 40;
        return MathHelper.floor(d * 280.0 + 40.0);
    }

    public static int getHeight(double d) {
        int i = 180;
        int j = 20;
        return MathHelper.floor(d * 160.0 + 20.0);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }
}

