package net.minecraft.client.gui.chat;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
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
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatGui extends GuiElement {
    private static final Splitter f_42382816 = Splitter.on('\n');
    private static final Joiner f_60480253 = Joiner.on("\\n");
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
        if (this.minecraft.options.chatVisibility != PlayerEntity.ChatVisibility.HIDDEN) {
            int j = this.getVisibleLineCount();
            int k = this.trimmedMessages.size();
            float f = this.minecraft.options.chatOpacity * 0.9F + 0.1F;
            if (k > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                float g = this.getChatScale();
                int l = MathHelper.ceil(this.getWidth() / g);
                GlStateManager.pushMatrix();
                GlStateManager.translatef(2.0F, 8.0F, 0.0F);
                GlStateManager.scalef(g, g, 1.0F);
                int m = 0;

                for (int n = 0; n + this.scroll < this.trimmedMessages.size() && n < j; n++) {
                    ChatMessage chatMessage = this.trimmedMessages.get(n + this.scroll);
                    if (chatMessage != null) {
                        int o = i - chatMessage.getTimeOfCreation();
                        if (o < 200 || bl) {
                            double d = o / 200.0;
                            d = 1.0 - d;
                            d *= 10.0;
                            d = MathHelper.clamp(d, 0.0, 1.0);
                            d *= d;
                            int p = (int)(255.0 * d);
                            if (bl) {
                                p = 255;
                            }

                            p = (int)(p * f);
                            m++;
                            if (p > 3) {
                                int q = 0;
                                int r = -n * 9;
                                fill(-2, r - 9, 0 + l + 4, r, p / 2 << 24);
                                String string = chatMessage.getText().getFormattedString();
                                GlStateManager.enableBlend();
                                this.minecraft.textRenderer.drawWithShadow(string, 0.0F, r - 8, 16777215 + (p << 24));
                                GlStateManager.disableAlphaTest();
                                GlStateManager.disableBlend();
                            }
                        }
                    }
                }

                if (bl) {
                    int s = this.minecraft.textRenderer.fontHeight;
                    GlStateManager.translatef(-3.0F, 0.0F, 0.0F);
                    int t = k * s + k;
                    int u = m * s + m;
                    int v = this.scroll * u / k;
                    int w = u * u / t;
                    if (t != u) {
                        int x = v > 0 ? 170 : 96;
                        int y = this.hasNewMessagesSinceScroll ? 13382451 : 3355562;
                        fill(0, -v, 2, -v - w, y + (x << 24));
                        fill(2, -v, 1, -v - w, 13421772 + (x << 24));
                    }
                }

                GlStateManager.popMatrix();
            }
        }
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
        LOGGER.info("[CHAT] {}", new Object[]{f_60480253.join(f_42382816.split(text.getString()))});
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
                this.scroll(1);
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

    public void scroll(int i) {
        this.scroll += i;
        int j = this.trimmedMessages.size();
        if (this.scroll > j - this.getVisibleLineCount()) {
            this.scroll = j - this.getVisibleLineCount();
        }

        if (this.scroll <= 0) {
            this.scroll = 0;
            this.hasNewMessagesSinceScroll = false;
        }
    }

    @Nullable
    public Text getMessageAt(int i, int j) {
        if (!this.isChatFocused()) {
            return null;
        }

        Window window = new Window(this.minecraft);
        int k = window.getScale();
        float f = this.getChatScale();
        int l = i / k - 2;
        int m = j / k - 40;
        l = MathHelper.floor(l / f);
        m = MathHelper.floor(m / f);
        if (l >= 0 && m >= 0) {
            int n = Math.min(this.getVisibleLineCount(), this.trimmedMessages.size());
            if (l <= MathHelper.floor(this.getWidth() / this.getChatScale()) && m < this.minecraft.textRenderer.fontHeight * n + n) {
                int o = m / this.minecraft.textRenderer.fontHeight + this.scroll;
                if (o >= 0 && o < this.trimmedMessages.size()) {
                    ChatMessage chatMessage = this.trimmedMessages.get(o);
                    int p = 0;

                    for (Text text : chatMessage.getText()) {
                        if (text instanceof LiteralText) {
                            p += this.minecraft.textRenderer.getWidth(TextRenderUtils.prepareText(((LiteralText)text).getRawString(), false));
                            if (p > l) {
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

    public float getChatScale() {
        return this.minecraft.options.chatScale;
    }

    public static int getWidth(float f) {
        int i = 320;
        int j = 40;
        return MathHelper.floor(f * 280.0F + 40.0F);
    }

    public static int getHeight(float f) {
        int i = 180;
        int j = 20;
        return MathHelper.floor(f * 160.0F + 20.0F);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }
}

