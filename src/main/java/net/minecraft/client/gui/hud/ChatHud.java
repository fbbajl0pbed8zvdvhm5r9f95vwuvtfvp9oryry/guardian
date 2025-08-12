package net.minecraft.client.gui.hud;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.client.util.ChatMessages;
import net.minecraft.network.message.ChatVisibility;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.Nullables;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;
import org.slf4j.Logger;

/**
 * Responsible for rendering various game messages such as chat messages or
 * join/leave messages.
 * 
 * @see net.minecraft.client.gui.screen.ChatScreen
 */
@Environment(EnvType.CLIENT)
public class ChatHud {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_MESSAGES = 100;
    private static final int MISSING_MESSAGE_INDEX = -1;
    private static final int field_39772 = 4;
    private static final int field_39773 = 4;
    private static final int OFFSET_FROM_BOTTOM = 40;
    private static final int REMOVAL_QUEUE_TICKS = 60;
    private static final Text DELETED_MARKER_TEXT = Text.translatable("chat.deleted_marker").formatted(Formatting.GRAY, Formatting.ITALIC);
    private final MinecraftClient client;
    private final ArrayListDeque<String> messageHistory = new ArrayListDeque<>(100);
    private final List<ChatHudLine> messages = Lists.newArrayList();
    private final List<ChatHudLine.Visible> visibleMessages = Lists.newArrayList();
    private int scrolledLines;
    private boolean hasUnreadNewMessages;
    @Nullable
    private ChatHud.Draft draft;
    @Nullable
    private ChatScreen screen;
    private final List<ChatHud.RemovalQueuedMessage> removalQueue = new ArrayList<>();

    public ChatHud(MinecraftClient client) {
        this.client = client;
        this.messageHistory.addAll(client.getCommandHistoryManager().getHistory());
    }

    public void tickRemovalQueueIfExists() {
        if (!this.removalQueue.isEmpty()) {
            this.tickRemovalQueue();
        }
    }

    private int forEachVisibleLine(int visibleLineCount, int currentTick, boolean focused, int windowHeight, ChatHud.LineConsumer consumer) {
        int i = this.getLineHeight();
        int j = 0;

        for (int k = Math.min(this.visibleMessages.size() - this.scrolledLines, visibleLineCount) - 1; k >= 0; k--) {
            int l = k + this.scrolledLines;
            ChatHudLine.Visible visible = this.visibleMessages.get(l);
            if (visible != null) {
                int m = currentTick - visible.addedTime();
                float f = focused ? 1.0F : (float)getMessageOpacityMultiplier(m);
                if (f > 1.0E-5F) {
                    j++;
                    int n = windowHeight - k * i;
                    int o = n - i;
                    consumer.accept(0, o, n, visible, k, f);
                }
            }
        }

        return j;
    }

    public void render(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused) {
        if (!this.isChatHidden()) {
            int i = this.getVisibleLineCount();
            int j = this.visibleMessages.size();
            if (j > 0) {
                Profiler profiler = Profilers.get();
                profiler.push("chat");
                float f = (float)this.getChatScale();
                int k = MathHelper.ceil(this.getWidth() / f);
                int l = context.getScaledWindowHeight();
                context.getMatrices().pushMatrix();
                context.getMatrices().scale(f, f);
                context.getMatrices().translate(4.0F, 0.0F);
                int m = MathHelper.floor((l - 40) / f);
                int n = this.getMessageIndex(this.toChatLineX(mouseX), this.toChatLineY(mouseY));
                float g = this.client.options.getChatOpacity().getValue().floatValue() * 0.9F + 0.1F;
                float h = this.client.options.getTextBackgroundOpacity().getValue().floatValue();
                double d = this.client.options.getChatLineSpacing().getValue();
                int o = (int)Math.round(-8.0 * (d + 1.0) + 4.0 * d);
                this.forEachVisibleLine(i, currentTick, focused, m, (x1, y1, y2, line, messageIndex, backgroundOpacity) -> {
                    context.fill(x1 - 4, y1, x1 + k + 4 + 4, y2, ColorHelper.withAlpha(backgroundOpacity * h, Colors.BLACK));
                    MessageIndicator messageIndicator = line.indicator();
                    if (messageIndicator != null) {
                        int lx = ColorHelper.withAlpha(backgroundOpacity * g, messageIndicator.indicatorColor());
                        context.fill(x1 - 4, y1, x1 - 2, y2, lx);
                        if (messageIndex == n && messageIndicator.icon() != null) {
                            int mx = this.getIndicatorX(line);
                            int nx = y2 + o + 9;
                            this.drawIndicatorIcon(context, mx, nx, messageIndicator.icon());
                        }
                    }
                });
                int p = this.forEachVisibleLine(i, currentTick, focused, m, (x1, y1, y2, line, messageIndex, backgroundOpacity) -> {
                    int jx = y2 + o;
                    context.drawTextWithShadow(this.client.textRenderer, line.content(), x1, jx, ColorHelper.withAlpha(backgroundOpacity * g, Colors.WHITE));
                });
                long q = this.client.getMessageHandler().getUnprocessedMessageCount();
                if (q > 0L) {
                    int r = (int)(128.0F * g);
                    int s = (int)(255.0F * h);
                    context.getMatrices().pushMatrix();
                    context.getMatrices().translate(0.0F, m);
                    context.fill(-2, 0, k + 4, 9, s << 24);
                    context.drawTextWithShadow(this.client.textRenderer, Text.translatable("chat.queue", q), 0, 1, ColorHelper.withAlpha(r, Colors.WHITE));
                    context.getMatrices().popMatrix();
                }

                if (focused) {
                    int t = this.getLineHeight();
                    int u = j * t;
                    int v = p * t;
                    int w = this.scrolledLines * v / j - m;
                    int x = v * v / u;
                    if (u != v) {
                        int y = w > 0 ? 170 : 96;
                        int z = this.hasUnreadNewMessages ? 13382451 : 3355562;
                        int ab = k + 4;
                        context.fill(ab, -w, ab + 2, -w - x, ColorHelper.withAlpha(y, z));
                        context.fill(ab + 2, -w, ab + 1, -w - x, ColorHelper.withAlpha(y, 13421772));
                    }
                }

                context.getMatrices().popMatrix();
                profiler.pop();
            }
        }
    }

    private void drawIndicatorIcon(DrawContext context, int x, int y, MessageIndicator.Icon icon) {
        int i = y - icon.height - 1;
        icon.draw(context, x, i);
    }

    private int getIndicatorX(ChatHudLine.Visible line) {
        return this.client.textRenderer.getWidth(line.content()) + 4;
    }

    private boolean isChatHidden() {
        return this.client.options.getChatVisibility().getValue() == ChatVisibility.HIDDEN;
    }

    private static double getMessageOpacityMultiplier(int age) {
        double d = age / 200.0;
        d = 1.0 - d;
        d *= 10.0;
        d = MathHelper.clamp(d, 0.0, 1.0);
        return d * d;
    }

    public void clear(boolean clearHistory) {
        this.client.getMessageHandler().processAll();
        this.removalQueue.clear();
        this.visibleMessages.clear();
        this.messages.clear();
        if (clearHistory) {
            this.messageHistory.clear();
            this.messageHistory.addAll(this.client.getCommandHistoryManager().getHistory());
        }
    }

    public void addMessage(Text message) {
        this.addMessage(message, null, this.client.isConnectedToLocalServer() ? MessageIndicator.singlePlayer() : MessageIndicator.system());
    }

    public void addMessage(Text message, @Nullable MessageSignatureData signatureData, @Nullable MessageIndicator indicator) {
        ChatHudLine chatHudLine = new ChatHudLine(this.client.inGameHud.getTicks(), message, signatureData, indicator);
        this.logChatMessage(chatHudLine);
        this.addVisibleMessage(chatHudLine);
        this.addMessage(chatHudLine);
    }

    private void logChatMessage(ChatHudLine message) {
        String string = message.content().getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n");
        String string2 = Nullables.map(message.indicator(), MessageIndicator::loggedName);
        if (string2 != null) {
            LOGGER.info("[{}] [CHAT] {}", string2, string);
        } else {
            LOGGER.info("[CHAT] {}", string);
        }
    }

    private void addVisibleMessage(ChatHudLine message) {
        int i = MathHelper.floor(this.getWidth() / this.getChatScale());
        MessageIndicator.Icon icon = message.getIcon();
        if (icon != null) {
            i -= icon.width + 4 + 2;
        }

        List<OrderedText> list = ChatMessages.breakRenderedChatMessageLines(message.content(), i, this.client.textRenderer);
        boolean bl = this.isChatFocused();

        for (int j = 0; j < list.size(); j++) {
            OrderedText orderedText = list.get(j);
            if (bl && this.scrolledLines > 0) {
                this.hasUnreadNewMessages = true;
                this.scroll(1);
            }

            boolean bl2 = j == list.size() - 1;
            this.visibleMessages.add(0, new ChatHudLine.Visible(message.creationTick(), orderedText, message.indicator(), bl2));
        }

        while (this.visibleMessages.size() > 100) {
            this.visibleMessages.remove(this.visibleMessages.size() - 1);
        }
    }

    private void addMessage(ChatHudLine message) {
        this.messages.add(0, message);

        while (this.messages.size() > 100) {
            this.messages.remove(this.messages.size() - 1);
        }
    }

    private void tickRemovalQueue() {
        int i = this.client.inGameHud.getTicks();
        this.removalQueue.removeIf(message -> i >= message.deletableAfter() ? this.queueForRemoval(message.signature()) == null : false);
    }

    public void removeMessage(MessageSignatureData signature) {
        ChatHud.RemovalQueuedMessage removalQueuedMessage = this.queueForRemoval(signature);
        if (removalQueuedMessage != null) {
            this.removalQueue.add(removalQueuedMessage);
        }
    }

    @Nullable
    private ChatHud.RemovalQueuedMessage queueForRemoval(MessageSignatureData signature) {
        int i = this.client.inGameHud.getTicks();
        ListIterator<ChatHudLine> listIterator = this.messages.listIterator();

        while (listIterator.hasNext()) {
            ChatHudLine chatHudLine = listIterator.next();
            if (signature.equals(chatHudLine.signature())) {
                int j = chatHudLine.creationTick() + 60;
                if (i >= j) {
                    listIterator.set(this.createRemovalMarker(chatHudLine));
                    this.refresh();
                    return null;
                }

                return new ChatHud.RemovalQueuedMessage(signature, j);
            }
        }

        return null;
    }

    private ChatHudLine createRemovalMarker(ChatHudLine original) {
        return new ChatHudLine(original.creationTick(), DELETED_MARKER_TEXT, null, MessageIndicator.system());
    }

    public void reset() {
        this.resetScroll();
        this.refresh();
    }

    private void refresh() {
        this.visibleMessages.clear();

        for (ChatHudLine chatHudLine : Lists.reverse(this.messages)) {
            this.addVisibleMessage(chatHudLine);
        }
    }

    public ArrayListDeque<String> getMessageHistory() {
        return this.messageHistory;
    }

    public void addToMessageHistory(String message) {
        if (!message.equals(this.messageHistory.peekLast())) {
            if (this.messageHistory.size() >= 100) {
                this.messageHistory.removeFirst();
            }

            this.messageHistory.addLast(message);
        }

        if (message.startsWith("/")) {
            this.client.getCommandHistoryManager().add(message);
        }
    }

    public void resetScroll() {
        this.scrolledLines = 0;
        this.hasUnreadNewMessages = false;
    }

    public void scroll(int scroll) {
        this.scrolledLines += scroll;
        int i = this.visibleMessages.size();
        if (this.scrolledLines > i - this.getVisibleLineCount()) {
            this.scrolledLines = i - this.getVisibleLineCount();
        }

        if (this.scrolledLines <= 0) {
            this.scrolledLines = 0;
            this.hasUnreadNewMessages = false;
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY) {
        if (this.isChatFocused() && !this.client.options.hudHidden && !this.isChatHidden()) {
            MessageHandler messageHandler = this.client.getMessageHandler();
            if (messageHandler.getUnprocessedMessageCount() == 0L) {
                return false;
            } else {
                double d = mouseX - 2.0;
                double e = this.client.getWindow().getScaledHeight() - mouseY - 40.0;
                if (d <= MathHelper.floor(this.getWidth() / this.getChatScale()) && e < 0.0 && e > MathHelper.floor(-9.0 * this.getChatScale())) {
                    messageHandler.process();
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    @Nullable
    public Style getTextStyleAt(double x, double y) {
        double d = this.toChatLineX(x);
        double e = this.toChatLineY(y);
        int i = this.getMessageLineIndex(d, e);
        if (i >= 0 && i < this.visibleMessages.size()) {
            ChatHudLine.Visible visible = this.visibleMessages.get(i);
            return this.client.textRenderer.getTextHandler().getStyleAt(visible.content(), MathHelper.floor(d));
        } else {
            return null;
        }
    }

    @Nullable
    public MessageIndicator getIndicatorAt(double mouseX, double mouseY) {
        double d = this.toChatLineX(mouseX);
        double e = this.toChatLineY(mouseY);
        int i = this.getMessageIndex(d, e);
        if (i >= 0 && i < this.visibleMessages.size()) {
            ChatHudLine.Visible visible = this.visibleMessages.get(i);
            MessageIndicator messageIndicator = visible.indicator();
            if (messageIndicator != null && this.isXInsideIndicatorIcon(d, visible, messageIndicator)) {
                return messageIndicator;
            }
        }

        return null;
    }

    private boolean isXInsideIndicatorIcon(double x, ChatHudLine.Visible line, MessageIndicator indicator) {
        if (x < 0.0) {
            return true;
        }

        MessageIndicator.Icon icon = indicator.icon();
        if (icon == null) {
            return false;
        }

        int i = this.getIndicatorX(line);
        int j = i + icon.width;
        return x >= i && x <= j;
    }

    private double toChatLineX(double x) {
        return x / this.getChatScale() - 4.0;
    }

    private double toChatLineY(double y) {
        double d = this.client.getWindow().getScaledHeight() - y - 40.0;
        return d / (this.getChatScale() * this.getLineHeight());
    }

    /**
     * @return The index of an {@linkplain ChatHudLine.Visible#endOfEntry end-of-entry} line
     * in {@link #visibleMessages} at the given mouse position.
     * 
     * @apiNote <b>This method is NOT intended to be used with {@link #messages}, and it WILL
     * return an inaccurate index for any mouse position above multiline messages.</b> This
     * is because after a multiline message, {@link #messages} and {@link #visibleMessages}
     * are no longer 1:1, as the long message is visually represented with multiple
     * {@link ChatHudLine.Visible} instances.
     */
    private int getMessageIndex(double chatLineX, double chatLineY) {
        int i = this.getMessageLineIndex(chatLineX, chatLineY);
        if (i == -1) {
            return -1;
        }

        while (i >= 0) {
            if (this.visibleMessages.get(i).endOfEntry()) {
                return i;
            }

            i--;
        }

        return i;
    }

    private int getMessageLineIndex(double chatLineX, double chatLineY) {
        if (this.isChatFocused() && !this.isChatHidden()) {
            if (!(chatLineX < -4.0) && !(chatLineX > MathHelper.floor(this.getWidth() / this.getChatScale()))) {
                int i = Math.min(this.getVisibleLineCount(), this.visibleMessages.size());
                if (chatLineY >= 0.0 && chatLineY < i) {
                    int j = MathHelper.floor(chatLineY + this.scrolledLines);
                    if (j >= 0 && j < this.visibleMessages.size()) {
                        return j;
                    }
                }

                return -1;
            } else {
                return -1;
            }
        } else {
            return -1;
        }
    }

    public boolean isChatFocused() {
        return this.client.currentScreen instanceof ChatScreen;
    }

    public int getWidth() {
        return getWidth(this.client.options.getChatWidth().getValue());
    }

    public int getHeight() {
        return getHeight(this.isChatFocused() ? this.client.options.getChatHeightFocused().getValue() : this.client.options.getChatHeightUnfocused().getValue());
    }

    public double getChatScale() {
        return this.client.options.getChatScale().getValue();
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

    public static double getDefaultUnfocusedHeight() {
        int i = 180;
        int j = 20;
        return 70.0 / (getHeight(1.0) - 20);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / this.getLineHeight();
    }

    private int getLineHeight() {
        return (int)(9.0 * (this.client.options.getChatLineSpacing().getValue() + 1.0));
    }

    public void saveDraft(String text) {
        boolean bl = text.startsWith("/");
        this.draft = new ChatHud.Draft(text, bl ? ChatHud.ChatMethod.COMMAND : ChatHud.ChatMethod.MESSAGE);
    }

    public void discardDraft() {
        this.draft = null;
    }

    public <T extends ChatScreen> T createScreen(ChatHud.ChatMethod method, ChatScreen.Factory<T> factory) {
        return this.draft != null && method.shouldKeepDraft(this.draft)
            ? factory.create(this.draft.text(), true)
            : factory.create(method.getReplacement(), false);
    }

    public void setClientScreen(ChatHud.ChatMethod method, ChatScreen.Factory<?> factory) {
        this.client.setScreen(this.createScreen(method, (ChatScreen.Factory<Screen>)factory));
    }

    public void setScreen() {
        if (this.client.currentScreen instanceof ChatScreen chatScreen) {
            this.screen = chatScreen;
        }
    }

    /**
     * @return the previous screen
     */
    @Nullable
    public ChatScreen removeScreen() {
        ChatScreen chatScreen = this.screen;
        this.screen = null;
        return chatScreen;
    }

    public ChatHud.ChatState toChatState() {
        return new ChatHud.ChatState(List.copyOf(this.messages), List.copyOf(this.messageHistory), List.copyOf(this.removalQueue));
    }

    public void restoreChatState(ChatHud.ChatState state) {
        this.messageHistory.clear();
        this.messageHistory.addAll(state.messageHistory);
        this.removalQueue.clear();
        this.removalQueue.addAll(state.removalQueue);
        this.messages.clear();
        this.messages.addAll(state.messages);
        this.refresh();
    }

    @Environment(EnvType.CLIENT)
    public enum ChatMethod {
        MESSAGE("") {
            @Override
            public boolean shouldKeepDraft(ChatHud.Draft draft) {
                return true;
            }
        },
        COMMAND("/") {
            @Override
            public boolean shouldKeepDraft(ChatHud.Draft draft) {
                return this == draft.chatMethod;
            }
        };

        private final String replacement;

        ChatMethod(final String replacement) {
            this.replacement = replacement;
        }

        public String getReplacement() {
            return this.replacement;
        }

        /**
         * {@return whether the saved draft should be shown} when opening the chat screen.
         * 
         * <p>This depends on the method used to open it (represented by {@code this}).
         * Using the normal chat key, all drafts can still be used. When opening the chat screen
         * using the command key instead, only a saved command can be retained, not a
         * chat message.
         * 
         * @param draft the saved draft
         */
        public abstract boolean shouldKeepDraft(ChatHud.Draft draft);
    }

    @Environment(EnvType.CLIENT)
    public static class ChatState {
        final List<ChatHudLine> messages;
        final List<String> messageHistory;
        final List<ChatHud.RemovalQueuedMessage> removalQueue;

        public ChatState(List<ChatHudLine> messages, List<String> messageHistory, List<ChatHud.RemovalQueuedMessage> removalQueue) {
            this.messages = messages;
            this.messageHistory = messageHistory;
            this.removalQueue = removalQueue;
        }
    }

    @Environment(EnvType.CLIENT)
    public record Draft(String text, ChatHud.ChatMethod chatMethod) {
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface LineConsumer {
        void accept(int x1, int y1, int y2, ChatHudLine.Visible line, int messageIndex, float backgroundOpacity);
    }

    @Environment(EnvType.CLIENT)
    record RemovalQueuedMessage(MessageSignatureData signature, int deletableAfter) {
    }
}

