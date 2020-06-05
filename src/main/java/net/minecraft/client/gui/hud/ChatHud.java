package net.minecraft.client.gui.hud;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.options.ChatVisibility;
import net.minecraft.client.util.ChatMessages;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatHud extends DrawableHelper {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftClient client;
    private final List<String> messageHistory = Lists.newArrayList();
    private final List<ChatHudLine> messages = Lists.newArrayList();
    private final List<ChatHudLine> visibleMessages = Lists.newArrayList();
    private final Deque<Text> field_23934 = Queues.newArrayDeque();
    private int scrolledLines;
    private boolean hasUnreadNewMessages;
    private long field_23935 = 0L;

    public ChatHud(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    public void render(MatrixStack matrixStack, int i) {
        if (!this.method_23677()) {
            this.method_27149();
            int j = this.getVisibleLineCount();
            int k = this.visibleMessages.size();
            if (k > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                double d = this.getChatScale();
                int l = MathHelper.ceil(this.getWidth() / d);
                RenderSystem.pushMatrix();
                RenderSystem.translatef(2.0F, 8.0F, 0.0F);
                RenderSystem.scaled(d, d, 1.0);
                double e = this.client.options.chatOpacity * 0.9F + 0.1F;
                double f = this.client.options.textBackgroundOpacity;
                double g = 9.0 * (this.client.options.chatLineSpacing + 1.0);
                double h = -8.0 * (this.client.options.chatLineSpacing + 1.0) + 4.0 * this.client.options.chatLineSpacing;
                int m = 0;

                for (int n = 0; n + this.scrolledLines < this.visibleMessages.size() && n < j; n++) {
                    ChatHudLine chatHudLine = this.visibleMessages.get(n + this.scrolledLines);
                    if (chatHudLine != null) {
                        int o = i - chatHudLine.getCreationTick();
                        if (o < 200 || bl) {
                            double p = bl ? 1.0 : getMessageOpacityMultiplier(o);
                            int q = (int)(255.0 * p * e);
                            int r = (int)(255.0 * p * f);
                            m++;
                            if (q > 3) {
                                int s = 0;
                                double t = -n * g;
                                matrixStack.push();
                                matrixStack.translate(0.0, 0.0, 50.0);
                                fill(matrixStack, -2, (int)(t - g), 0 + l + 4, (int)t, r << 24);
                                RenderSystem.enableBlend();
                                matrixStack.translate(0.0, 0.0, 50.0);
                                this.client.textRenderer.drawWithShadow(matrixStack, chatHudLine.getText(), 0.0F, (int)(t + h), 16777215 + (q << 24));
                                RenderSystem.disableAlphaTest();
                                RenderSystem.disableBlend();
                                matrixStack.pop();
                            }
                        }
                    }
                }

                if (!this.field_23934.isEmpty()) {
                    int u = (int)(128.0 * e);
                    int v = (int)(255.0 * f);
                    matrixStack.push();
                    matrixStack.translate(0.0, 0.0, 50.0);
                    fill(matrixStack, -2, 0, l + 4, 9, v << 24);
                    RenderSystem.enableBlend();
                    matrixStack.translate(0.0, 0.0, 50.0);
                    this.client
                        .textRenderer
                        .drawWithShadow(matrixStack, new TranslatableText("chat.queue", this.field_23934.size()), 0.0F, 1.0F, 16777215 + (u << 24));
                    matrixStack.pop();
                    RenderSystem.disableAlphaTest();
                    RenderSystem.disableBlend();
                }

                if (bl) {
                    int w = 9;
                    RenderSystem.translatef(-3.0F, 0.0F, 0.0F);
                    int x = k * w + k;
                    int y = m * w + m;
                    int z = this.scrolledLines * y / k;
                    int ab = y * y / x;
                    if (x != y) {
                        int bb = z > 0 ? 170 : 96;
                        int cb = this.hasUnreadNewMessages ? 13382451 : 3355562;
                        fill(matrixStack, 0, -z, 2, -z - ab, cb + (bb << 24));
                        fill(matrixStack, 2, -z, 1, -z - ab, 13421772 + (bb << 24));
                    }
                }

                RenderSystem.popMatrix();
            }
        }
    }

    private boolean method_23677() {
        return this.client.options.chatVisibility == ChatVisibility.HIDDEN;
    }

    private static double getMessageOpacityMultiplier(int age) {
        double d = age / 200.0;
        d = 1.0 - d;
        d *= 10.0;
        d = MathHelper.clamp(d, 0.0, 1.0);
        return d * d;
    }

    public void clear(boolean clearHistory) {
        this.visibleMessages.clear();
        this.messages.clear();
        if (clearHistory) {
            this.messageHistory.clear();
        }
    }

    public void addMessage(Text message) {
        this.addMessage(message, 0);
    }

    public void addMessage(Text message, int messageId) {
        this.addMessage(message, messageId, this.client.inGameHud.getTicks(), false);
        LOGGER.info("[CHAT] {}", message.getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n"));
    }

    private void addMessage(StringRenderable stringRenderable, int messageId, int timestamp, boolean bl) {
        if (messageId != 0) {
            this.removeMessage(messageId);
        }

        int i = MathHelper.floor(this.getWidth() / this.getChatScale());
        List<StringRenderable> list = ChatMessages.breakRenderedChatMessageLines(stringRenderable, i, this.client.textRenderer);
        boolean bl2 = this.isChatFocused();

        for (StringRenderable stringRenderable2 : list) {
            if (bl2 && this.scrolledLines > 0) {
                this.hasUnreadNewMessages = true;
                this.scroll(1.0);
            }

            this.visibleMessages.add(0, new ChatHudLine(timestamp, stringRenderable2, messageId));
        }

        while (this.visibleMessages.size() > 100) {
            this.visibleMessages.remove(this.visibleMessages.size() - 1);
        }

        if (!bl) {
            this.messages.add(0, new ChatHudLine(timestamp, stringRenderable, messageId));

            while (this.messages.size() > 100) {
                this.messages.remove(this.messages.size() - 1);
            }
        }
    }

    public void reset() {
        this.visibleMessages.clear();
        this.resetScroll();

        for (int i = this.messages.size() - 1; i >= 0; i--) {
            ChatHudLine chatHudLine = this.messages.get(i);
            this.addMessage(chatHudLine.getText(), chatHudLine.getId(), chatHudLine.getCreationTick(), true);
        }
    }

    public List<String> getMessageHistory() {
        return this.messageHistory;
    }

    public void addToMessageHistory(String message) {
        if (this.messageHistory.isEmpty() || !this.messageHistory.get(this.messageHistory.size() - 1).equals(message)) {
            this.messageHistory.add(message);
        }
    }

    public void resetScroll() {
        this.scrolledLines = 0;
        this.hasUnreadNewMessages = false;
    }

    public void scroll(double amount) {
        this.scrolledLines = (int)(this.scrolledLines + amount);
        int i = this.visibleMessages.size();
        if (this.scrolledLines > i - this.getVisibleLineCount()) {
            this.scrolledLines = i - this.getVisibleLineCount();
        }

        if (this.scrolledLines <= 0) {
            this.scrolledLines = 0;
            this.hasUnreadNewMessages = false;
        }
    }

    public boolean method_27146(double d, double e) {
        if (this.isChatFocused() && !this.client.options.hudHidden && !this.method_23677() && !this.field_23934.isEmpty()) {
            double f = d - 2.0;
            double g = this.client.getWindow().getScaledHeight() - e - 40.0;
            if (f <= MathHelper.floor(this.getWidth() / this.getChatScale()) && g < 0.0 && g > MathHelper.floor(-9.0 * this.getChatScale())) {
                this.addMessage(this.field_23934.remove());
                this.field_23935 = System.currentTimeMillis();
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Nullable
    public Style getText(double x, double y) {
        if (this.isChatFocused() && !this.client.options.hudHidden && !this.method_23677()) {
            double d = x - 2.0;
            double e = this.client.getWindow().getScaledHeight() - y - 40.0;
            d = MathHelper.floor(d / this.getChatScale());
            e = MathHelper.floor(e / (this.getChatScale() * (this.client.options.chatLineSpacing + 1.0)));
            if (!(d < 0.0) && !(e < 0.0)) {
                int i = Math.min(this.getVisibleLineCount(), this.visibleMessages.size());
                if (d <= MathHelper.floor(this.getWidth() / this.getChatScale()) && e < 9 * i + i) {
                    int j = (int)(e / 9.0 + this.scrolledLines);
                    if (j >= 0 && j < this.visibleMessages.size()) {
                        ChatHudLine chatHudLine = this.visibleMessages.get(j);
                        return this.client.textRenderer.getTextHandler().trimToWidth(chatHudLine.getText(), (int)d);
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
        return this.client.currentScreen instanceof ChatScreen;
    }

    public void removeMessage(int messageId) {
        Iterator<ChatHudLine> iterator = this.visibleMessages.iterator();

        while (iterator.hasNext()) {
            ChatHudLine chatHudLine = iterator.next();
            if (chatHudLine.getId() == messageId) {
                iterator.remove();
            }
        }

        iterator = this.messages.iterator();

        while (iterator.hasNext()) {
            ChatHudLine chatHudLine2 = iterator.next();
            if (chatHudLine2.getId() == messageId) {
                iterator.remove();
                break;
            }
        }
    }

    public int getWidth() {
        return getWidth(this.client.options.chatWidth);
    }

    public int getHeight() {
        return getHeight(
            (this.isChatFocused() ? this.client.options.chatHeightFocused : this.client.options.chatHeightUnfocused)
                / (this.client.options.chatLineSpacing + 1.0)
        );
    }

    public double getChatScale() {
        return this.client.options.chatScale;
    }

    public static int getWidth(double widthOption) {
        int i = 320;
        int j = 40;
        return MathHelper.floor(widthOption * 280.0 + 40.0);
    }

    public static int getHeight(double heightOption) {
        int i = 180;
        int j = 20;
        return MathHelper.floor(heightOption * 160.0 + 20.0);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }

    private long method_27148() {
        return (long)(this.client.options.chatDelay * 1000.0);
    }

    private void method_27149() {
        if (!this.field_23934.isEmpty()) {
            long l = System.currentTimeMillis();
            if (l - this.field_23935 >= this.method_27148()) {
                this.addMessage(this.field_23934.remove());
                this.field_23935 = l;
            }
        }
    }

    public void method_27147(Text text) {
        if (this.client.options.chatDelay <= 0.0) {
            this.addMessage(text);
        } else {
            long l = System.currentTimeMillis();
            if (l - this.field_23935 >= this.method_27148()) {
                this.addMessage(text);
                this.field_23935 = l;
            } else {
                this.field_23934.add(text);
            }
        }
    }
}

