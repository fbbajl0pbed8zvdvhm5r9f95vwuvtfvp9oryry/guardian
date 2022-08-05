package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.tree.CommandNode;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.chat.ChatPreviewAnimator;
import net.minecraft.client.gui.chat.ClientChatPreview;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.chat.ChatPreviewStatus;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PreviewableCommand;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private static final int CHAT_SIGNING_PENDING_INDICATOR_COLOR = 15118153;
    private static final int CHAT_SIGNING_READY_INDICATOR_COLOR = 7844841;
    private static final int PREVIEW_HIGHLIGHT_COLOR = 10533887;
    public static final double MOUSE_SCROLL_SPEED = 7.0;
    private static final Component USAGE_TEXT = Component.translatable("chat_screen.usage");
    private static final int PREVIEW_MARGIN_SIDES = 2;
    private static final int PREVIEW_PADDING = 2;
    private static final int PREVIEW_MARGIN_BOTTOM = 15;
    private static final Component PREVIEW_WARNING_TITLE = Component.translatable("chatPreview.warning.toast.title");
    private static final Component PREVIEW_WARNING_TOAST = Component.translatable("chatPreview.warning.toast");
    private static final Component PREVIEW_INPUT_HINT = Component.translatable("chat.previewInput", Component.translatable("key.keyboard.enter"))
        .withStyle(ChatFormatting.DARK_GRAY);
    private static final int TOOLTIP_MAX_WIDTH = 260;
    private String historyBuffer = "";
    /**
     * keeps position of which chat message you will select when you press up, (does not increase for duplicated messages sent immediately after each other)
     */
    private int historyPos = -1;
    /**
     * Chat entry field
     */
    protected EditBox input;
    /**
     * is the text that appears when you press the chat key and the input box appears pre-filled
     */
    private String initial;
    CommandSuggestions commandSuggestions;
    private ClientChatPreview chatPreview;
    private ChatPreviewStatus chatPreviewStatus;
    private boolean previewNotRequired;
    private final ChatPreviewAnimator chatPreviewAnimator = new ChatPreviewAnimator();

    public ChatScreen(String initial) {
        super(Component.translatable("chat_screen.title"));
        this.initial = initial;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.historyPos = this.minecraft.gui.getChat().getRecentChat().size();
        this.input = new EditBox(this.minecraft.fontFilterFishy, 4, this.height - 12, this.width - 4, 12, Component.translatable("chat.editBox")) {
            @Override
            protected MutableComponent createNarrationMessage() {
                return super.createNarrationMessage().append(ChatScreen.this.commandSuggestions.getNarrationMessage());
            }
        };
        this.input.setMaxLength(256);
        this.input.setBordered(false);
        this.input.setValue(this.initial);
        this.input.setResponder(this::onEdited);
        this.addWidget(this.input);
        this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.input, this.font, false, false, 1, 10, true, -805306368);
        this.commandSuggestions.updateCommandInfo();
        this.setInitialFocus(this.input);
        this.chatPreviewAnimator.reset(Util.getMillis());
        this.chatPreview = new ClientChatPreview(this.minecraft);
        this.updateChatPreview(this.input.getValue());
        ServerData serverData = this.minecraft.getCurrentServer();
        this.chatPreviewStatus = serverData != null && !serverData.previewsChat() ? ChatPreviewStatus.OFF : this.minecraft.options.chatPreview().get();
        if (serverData != null && this.chatPreviewStatus != ChatPreviewStatus.OFF) {
            ServerData.ChatPreview chatPreview = serverData.getChatPreview();
            if (chatPreview != null && serverData.previewsChat() && chatPreview.showToast()) {
                ServerList.saveSingleServer(serverData);
                SystemToast systemToast = SystemToast.multiline(
                    this.minecraft, SystemToast.SystemToastIds.CHAT_PREVIEW_WARNING, PREVIEW_WARNING_TITLE, PREVIEW_WARNING_TOAST
                );
                this.minecraft.getToasts().addToast(systemToast);
            }
        }

        if (this.chatPreviewStatus == ChatPreviewStatus.CONFIRM) {
            this.previewNotRequired = this.initial.startsWith("/") && !this.minecraft.player.commandHasSignableArguments(this.initial.substring(1));
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String string = this.input.getValue();
        this.init(minecraft, width, height);
        this.setChatLine(string);
        this.commandSuggestions.updateCommandInfo();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.gui.getChat().resetChatScroll();
    }

    @Override
    public void tick() {
        this.input.tick();
        this.chatPreview.tick();
    }

    private void onEdited(String value) {
        String string = this.input.getValue();
        this.commandSuggestions.setAllowSuggestions(!string.equals(this.initial));
        this.commandSuggestions.updateCommandInfo();
        if (this.chatPreviewStatus == ChatPreviewStatus.LIVE) {
            this.updateChatPreview(string);
        } else if (this.chatPreviewStatus == ChatPreviewStatus.CONFIRM && !this.chatPreview.queryEquals(string)) {
            this.previewNotRequired = string.startsWith("/") && !this.minecraft.player.commandHasSignableArguments(string.substring(1));
            this.chatPreview.update("");
        }
    }

    private void updateChatPreview(String message) {
        String string = this.normalizeChatMessage(message);
        if (this.sendsChatPreviewRequests()) {
            this.requestPreview(string);
        } else {
            this.chatPreview.disable();
        }
    }

    private void requestPreview(String preview) {
        if (preview.startsWith("/")) {
            this.requestCommandArgumentPreview(preview);
        } else {
            this.requestChatMessagePreview(preview);
        }
    }

    private void requestChatMessagePreview(String message) {
        this.chatPreview.update(message);
    }

    private void requestCommandArgumentPreview(String message) {
        ParseResults<SharedSuggestionProvider> parseResults = this.commandSuggestions.getCurrentContext();
        CommandNode<SharedSuggestionProvider> commandNode = this.commandSuggestions.getNodeAt(this.input.getCursorPosition());
        if (parseResults != null && commandNode != null && PreviewableCommand.of(parseResults).isPreviewed(commandNode)) {
            this.chatPreview.update(message);
        } else {
            this.chatPreview.disable();
        }
    }

    private boolean sendsChatPreviewRequests() {
        if (this.minecraft.player == null) {
            return false;
        }

        if (this.minecraft.isLocalServer()) {
            return true;
        }

        if (this.chatPreviewStatus == ChatPreviewStatus.OFF) {
            return false;
        }

        ServerData serverData = this.minecraft.getCurrentServer();
        return serverData != null && serverData.previewsChat();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.commandSuggestions.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        if (keyCode == 256) {
            this.minecraft.setScreen(null);
            return true;
        }

        if (keyCode == 257 || keyCode == 335) {
            if (this.handleChatInput(this.input.getValue(), true)) {
                this.minecraft.setScreen(null);
            }

            return true;
        } else if (keyCode == 265) {
            this.moveInHistory(-1);
            return true;
        } else if (keyCode == 264) {
            this.moveInHistory(1);
            return true;
        } else if (keyCode == 266) {
            this.minecraft.gui.getChat().scrollChat(this.minecraft.gui.getChat().getLinesPerPage() - 1);
            return true;
        } else if (keyCode == 267) {
            this.minecraft.gui.getChat().scrollChat(-this.minecraft.gui.getChat().getLinesPerPage() + 1);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        delta = Mth.clamp(delta, -1.0, 1.0);
        if (this.commandSuggestions.mouseScrolled(delta)) {
            return true;
        }

        if (!hasShiftDown()) {
            delta *= 7.0;
        }

        this.minecraft.gui.getChat().scrollChat((int)delta);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.commandSuggestions.mouseClicked((int)mouseX, (int)mouseY, button)) {
            return true;
        }

        if (button == 0) {
            ChatComponent chatComponent = this.minecraft.gui.getChat();
            if (chatComponent.handleChatQueueClicked(mouseX, mouseY)) {
                return true;
            }

            Style style = this.getComponentStyleAt(mouseX, mouseY);
            if (style != null && this.handleComponentClicked(style)) {
                this.initial = this.input.getValue();
                return true;
            }
        }

        return this.input.mouseClicked(mouseX, mouseY, button) ? true : super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void insertText(String text, boolean overwrite) {
        if (overwrite) {
            this.input.setValue(text);
        } else {
            this.input.insertText(text);
        }
    }

    /**
     * Input is relative and is applied directly to the sentHistoryCursor so -1 is the previous message, 1 is the next message from the current cursor position.
     */
    public void moveInHistory(int msgPos) {
        int i = this.historyPos + msgPos;
        int j = this.minecraft.gui.getChat().getRecentChat().size();
        i = Mth.clamp(i, 0, j);
        if (i != this.historyPos) {
            if (i == j) {
                this.historyPos = j;
                this.input.setValue(this.historyBuffer);
            } else {
                if (this.historyPos == j) {
                    this.historyBuffer = this.input.getValue();
                }

                this.input.setValue(this.minecraft.gui.getChat().getRecentChat().get(i));
                this.commandSuggestions.setAllowSuggestions(false);
                this.historyPos = i;
            }
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.setFocused(this.input);
        this.input.setFocus(true);
        fill(poseStack, 2, this.height - 14, this.width - 2, this.height - 2, this.minecraft.options.getBackgroundColor(Integer.MIN_VALUE));
        this.input.render(poseStack, mouseX, mouseY, partialTick);
        super.render(poseStack, mouseX, mouseY, partialTick);
        boolean bl = this.minecraft.getProfileKeyPairManager().signer() != null;
        ChatPreviewAnimator.State state = this.chatPreviewAnimator.get(Util.getMillis(), this.getDisplayedPreviewText());
        if (state.preview() != null) {
            this.renderChatPreview(poseStack, state.preview(), state.alpha(), bl);
            this.commandSuggestions.renderSuggestions(poseStack, mouseX, mouseY);
        } else {
            this.commandSuggestions.render(poseStack, mouseX, mouseY);
            if (bl) {
                poseStack.pushPose();
                fill(poseStack, 0, this.height - 14, 2, this.height - 2, -8932375);
                poseStack.popPose();
            }
        }

        Style style = this.getComponentStyleAt(mouseX, mouseY);
        if (style != null && style.getHoverEvent() != null) {
            this.renderComponentHoverEffect(poseStack, style, mouseX, mouseY);
        } else {
            GuiMessageTag guiMessageTag = this.minecraft.gui.getChat().getMessageTagAt(mouseX, mouseY);
            if (guiMessageTag != null && guiMessageTag.text() != null) {
                this.renderTooltip(poseStack, this.font.split(guiMessageTag.text(), 260), mouseX, mouseY);
            }
        }
    }

    @Nullable
    protected Component getDisplayedPreviewText() {
        String string = this.input.getValue();
        if (string.isBlank()) {
            return null;
        }

        Component component = this.peekPreview();
        return this.chatPreviewStatus == ChatPreviewStatus.CONFIRM && !this.previewNotRequired
            ? Objects.requireNonNullElse(
                component, this.chatPreview.queryEquals(string) && !string.startsWith("/") ? Component.literal(string) : PREVIEW_INPUT_HINT
            )
            : component;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void setChatLine(String chatLine) {
        this.input.setValue(chatLine);
    }

    @Override
    protected void updateNarrationState(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getTitle());
        output.add(NarratedElementType.USAGE, USAGE_TEXT);
        String string = this.input.getValue();
        if (!string.isEmpty()) {
            output.nest().add(NarratedElementType.TITLE, Component.translatable("chat_screen.message", string));
        }
    }

    public void renderChatPreview(PoseStack poseStack, Component preview, float alpha, boolean canSign) {
        int i = (int)(255.0 * (this.minecraft.options.chatOpacity().get() * 0.9F + 0.1F) * alpha);
        int j = (int)((this.chatPreview.hasScheduledRequest() ? 127 : 255) * this.minecraft.options.textBackgroundOpacity().get() * alpha);
        int k = this.chatPreviewWidth();
        List<FormattedCharSequence> list = this.splitChatPreview(preview);
        int l = this.chatPreviewHeight(list);
        int m = this.chatPreviewTop(l);
        RenderSystem.enableBlend();
        poseStack.pushPose();
        poseStack.translate(this.chatPreviewLeft(), m, 0.0);
        fill(poseStack, 0, 0, k, l, j << 24);
        if (i > 0) {
            poseStack.translate(2.0, 2.0, 0.0);

            for (int n = 0; n < list.size(); n++) {
                FormattedCharSequence formattedCharSequence = list.get(n);
                int o = n * 9;
                this.renderChatPreviewHighlights(poseStack, formattedCharSequence, o, i);
                this.font.drawShadow(poseStack, formattedCharSequence, 0.0F, o, i << 24 | 16777215);
            }
        }

        poseStack.popPose();
        RenderSystem.disableBlend();
        if (canSign && this.chatPreview.peek() != null) {
            int p = this.chatPreview.hasScheduledRequest() ? 15118153 : 7844841;
            int q = (int)(255.0F * alpha);
            poseStack.pushPose();
            fill(poseStack, 0, m, 2, this.chatPreviewBottom(), q << 24 | p);
            poseStack.popPose();
        }
    }

    private void renderChatPreviewHighlights(PoseStack poseStack, FormattedCharSequence sequence, int minY, int chatOpacity) {
        int i = minY + 9;
        int j = chatOpacity << 24 | 10533887;
        Predicate<Style> predicate = style -> style.getHoverEvent() != null || style.getClickEvent() != null;

        for (StringSplitter.Span span : this.font.getSplitter().findSpans(sequence, predicate)) {
            int k = Mth.floor(span.left());
            int l = Mth.ceil(span.right());
            fill(poseStack, k, minY, l, i, j);
        }
    }

    @Nullable
    private Style getComponentStyleAt(double d, double e) {
        Style style = this.minecraft.gui.getChat().getClickedComponentStyleAt(d, e);
        if (style == null) {
            style = this.getChatPreviewStyleAt(d, e);
        }

        return style;
    }

    @Nullable
    private Style getChatPreviewStyleAt(double d, double e) {
        if (this.minecraft.options.hideGui) {
            return null;
        }

        Component component = this.peekPreview();
        if (component == null) {
            return null;
        }

        List<FormattedCharSequence> list = this.splitChatPreview(component);
        int i = this.chatPreviewHeight(list);
        if (!(d < this.chatPreviewLeft()) && !(d > this.chatPreviewRight()) && !(e < this.chatPreviewTop(i)) && !(e > this.chatPreviewBottom())) {
            int j = this.chatPreviewLeft() + 2;
            int k = this.chatPreviewTop(i) + 2;
            int l = (Mth.floor(e) - k) / 9;
            if (l >= 0 && l < list.size()) {
                FormattedCharSequence formattedCharSequence = list.get(l);
                return this.minecraft.font.getSplitter().componentStyleAtWidth(formattedCharSequence, (int)(d - j));
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Nullable
    private Component peekPreview() {
        return Util.mapNullable(this.chatPreview.peek(), ClientChatPreview.Preview::response);
    }

    private List<FormattedCharSequence> splitChatPreview(Component preview) {
        return this.font.split(preview, this.chatPreviewWidth());
    }

    private int chatPreviewWidth() {
        return this.minecraft.screen.width - 4;
    }

    private int chatPreviewHeight(List<FormattedCharSequence> list) {
        return Math.max(list.size(), 1) * 9 + 4;
    }

    private int chatPreviewBottom() {
        return this.minecraft.screen.height - 15;
    }

    private int chatPreviewTop(int height) {
        return this.chatPreviewBottom() - height;
    }

    private int chatPreviewLeft() {
        return 2;
    }

    private int chatPreviewRight() {
        return this.minecraft.screen.width - 2;
    }

    public boolean handleChatInput(String input, boolean addToRecentChat) {
        input = this.normalizeChatMessage(input);
        if (input.isEmpty()) {
            return true;
        }

        if (this.chatPreviewStatus == ChatPreviewStatus.CONFIRM && !this.previewNotRequired) {
            this.commandSuggestions.hide();
            if (!this.chatPreview.queryEquals(input)) {
                this.updateChatPreview(input);
                return false;
            }
        }

        if (addToRecentChat) {
            this.minecraft.gui.getChat().addRecentChat(input);
        }

        Component component = Util.mapNullable(this.chatPreview.pull(input), ClientChatPreview.Preview::response);
        if (input.startsWith("/")) {
            this.minecraft.player.commandSigned(input.substring(1), component);
        } else {
            this.minecraft.player.chatSigned(input, component);
        }

        return true;
    }

    public String normalizeChatMessage(String message) {
        return StringUtils.normalizeSpace(message.trim());
    }

    public ClientChatPreview getChatPreview() {
        return this.chatPreview;
    }
}

