package net.minecraft.client.gui.screen;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.CommandSuggestions;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_64846225;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    protected TextFieldWidget chatField;
    private String initialChatText = "";
    protected final List<String> commandUsage = Lists.newArrayList();
    protected int commandUsagePosition;
    protected int commandUsageWidth;
    private ParseResults<SuggestionProvider> currentParse;
    private CompletableFuture<CommandSuggestions> pendingSuggestions;
    private ChatScreen.SuggestionsList suggestions;
    private String f_66802828 = "";

    public ChatScreen() {
    }

    public ChatScreen(String string) {
        this.initialChatText = string;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.chatField;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.messageHistorySize = this.minecraft.gui.getChat().getRecentMessages().size();
        this.chatField = new TextFieldWidget(0, this.textRenderer, 4, this.height - 12, this.width - 4, 12);
        this.chatField.setMaxLength(256);
        this.chatField.setHasBorder(false);
        this.chatField.setFocused(true);
        this.chatField.setText(this.initialChatText);
        this.chatField.setFocusUnlocked(false);
        this.chatField.setFormatter(this::formatChat);
        this.chatField.setResponder(this::onEdited);
        this.children.add(this.chatField);
        this.updateCommandInfo();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.gui.getChat().removeMessage(1);
        this.minecraft.gui.getChat().resetScroll();
    }

    @Override
    public void tick() {
        this.chatField.tick();
    }

    private void onEdited(int i, String string) {
        if (!this.chatField.getText().equals(this.f_66802828)) {
            this.updateCommandInfo();
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.suggestions != null && this.suggestions.keyPressed(i, j, k)) {
            return true;
        }

        if (i == 256) {
            this.minecraft.openScreen(null);
            return true;
        }

        if (i == 257 || i == 335) {
            String string = this.chatField.getText().trim();
            if (!string.isEmpty()) {
                this.sendChatMessage(string);
            }

            this.minecraft.openScreen(null);
            return true;
        } else {
            if (i == 265) {
                this.goThroughHistory(-1);
                return true;
            }

            if (i == 264) {
                this.goThroughHistory(1);
                return true;
            }

            if (i == 266) {
                this.minecraft.gui.getChat().scroll(this.minecraft.gui.getChat().getVisibleLineCount() - 1);
                return true;
            }

            if (i == 267) {
                this.minecraft.gui.getChat().scroll(-this.minecraft.gui.getChat().getVisibleLineCount() + 1);
                return true;
            }

            if (i == 258 && this.pendingSuggestions != null && this.pendingSuggestions.isDone() && this.currentParse != null) {
                int l = 0;
                CommandSuggestions commandSuggestions = this.pendingSuggestions.join();
                if (commandSuggestions.getSuggestions().size() > 1) {
                    for (String string2 : commandSuggestions.getSuggestions()) {
                        l = Math.max(l, this.textRenderer.getWidth(string2));
                    }

                    int m = MathHelper.clamp(this.chatField.getScreenX(commandSuggestions.getRange().getStart() + 1), 0, this.width - l);
                    this.suggestions = new ChatScreen.SuggestionsList(
                        m,
                        this.height - 12,
                        l,
                        commandSuggestions.getSuggestions(),
                        "/" + this.currentParse.getReader().getString().substring(0, commandSuggestions.getRange().getStart())
                    );
                }
            }

            return this.chatField.keyPressed(i, j, k);
        }
    }

    private void updateCommandInfo() {
        this.currentParse = null;
        this.f_66802828 = this.chatField.getText();
        this.chatField.setSuggestion(null);
        if (this.chatField.getText().startsWith("/")) {
            CommandDispatcher<SuggestionProvider> commandDispatcher = this.minecraft.player.networkHandler.getCommands();
            String string = this.chatField.getText().substring(1);
            this.currentParse = commandDispatcher.parse(string, this.minecraft.player.networkHandler.getSuggestionProvider());
            this.commandUsage.clear();
            this.pendingSuggestions = commandDispatcher.getCompletionSuggestions(this.currentParse);
            this.pendingSuggestions.thenRun(() -> {
                if (this.pendingSuggestions.isDone()) {
                    CommandSuggestions commandSuggestions = this.pendingSuggestions.join();
                    String string2 = StringUtils.getCommonPrefix(commandSuggestions.getSuggestions().toArray(new String[0]));
                    if (string2.length() > string.length() - commandSuggestions.getRange().getStart()) {
                        this.chatField.setSuggestion(string2.substring(string.length() - commandSuggestions.getRange().getStart()));
                    }

                    this.m_33993340();
                }
            });
        } else {
            this.minecraft.gui.getChat().removeMessage(1);
            this.commandUsage.clear();
        }
    }

    private void m_33993340() {
        CommandDispatcher<SuggestionProvider> commandDispatcher = this.minecraft.player.networkHandler.getCommands();
        Formatting[] formattings = new Formatting[]{Formatting.AQUA, Formatting.YELLOW, Formatting.GREEN, Formatting.LIGHT_PURPLE, Formatting.GOLD};
        int i = 0;
        int j = 0;
        CommandContextBuilder<SuggestionProvider> commandContextBuilder = this.currentParse.getContext().getLastChild();
        List<CommandNode<SuggestionProvider>> list = Lists.newArrayList();

        for (Entry<CommandNode<SuggestionProvider>, StringRange> entry : commandContextBuilder.getNodes().entrySet()) {
            if (entry.getKey() instanceof ArgumentCommandNode && ++j == formattings.length) {
                j = 0;
            }

            list.add(entry.getKey());
        }

        CommandSuggestions commandSuggestions = this.pendingSuggestions.join();
        if (commandSuggestions.isEmpty() && !this.currentParse.getExceptions().isEmpty()) {
            int k = 0;

            for (Entry<CommandNode<SuggestionProvider>, CommandSyntaxException> entry2 : this.currentParse.getExceptions().entrySet()) {
                CommandSyntaxException commandSyntaxException = entry2.getValue();
                if (commandSyntaxException.getType() == LiteralCommandNode.ERROR_INCORRECT_LITERAL) {
                    k++;
                } else {
                    this.commandUsage.add(commandSyntaxException.getMessage());
                }
            }

            if (k > 0) {
                this.commandUsage.add(CommandDispatcher.ERROR_UNKNOWN_COMMAND.create().getMessage());
            }
        }

        this.commandUsagePosition = 0;
        this.commandUsageWidth = this.width;
        if (this.commandUsage.isEmpty()) {
            this.m_50084540(Formatting.GRAY);
        }

        this.suggestions = null;
    }

    private String formatChat(String string, int i) {
        i--;
        if (this.currentParse == null) {
            return string;
        }

        Formatting[] formattings = new Formatting[]{Formatting.AQUA, Formatting.YELLOW, Formatting.GREEN, Formatting.LIGHT_PURPLE, Formatting.GOLD};
        String string2 = Formatting.GRAY.toString();
        StringBuilder stringBuilder = new StringBuilder(string2);
        int j = 0;
        int k = -1;
        CommandContextBuilder<SuggestionProvider> commandContextBuilder = this.currentParse.getContext().getLastChild();

        for (ParsedArgument<SuggestionProvider, ?> parsedArgument : commandContextBuilder.getArguments().values()) {
            if (++k >= formattings.length) {
                k = 0;
            }

            int l = Math.max(parsedArgument.getRange().getStart() - i, 0);
            if (l >= string.length()) {
                break;
            }

            int m = Math.min(parsedArgument.getRange().getEnd() - i, string.length());
            if (m > 0) {
                stringBuilder.append(string.substring(j, l));
                stringBuilder.append(formattings[k]);
                stringBuilder.append(string.substring(l, m));
                stringBuilder.append(string2);
                j = m;
            }
        }

        if (this.currentParse.getReader().canRead()) {
            int n = Math.max(this.currentParse.getReader().getCursor() - i, 0);
            if (n < string.length()) {
                int o = Math.min(n + this.currentParse.getReader().getRemainingLength(), string.length());
                stringBuilder.append(string.substring(j, n));
                stringBuilder.append(Formatting.RED);
                stringBuilder.append(string.substring(n, o));
                j = o;
            }
        }

        stringBuilder.append(string.substring(j, string.length()));
        return stringBuilder.toString();
    }

    @Override
    public boolean mouseScrolled(double d) {
        if (d > 1.0) {
            d = 1.0;
        }

        if (d < -1.0) {
            d = -1.0;
        }

        if (this.suggestions != null && this.suggestions.mouseScrolled(d)) {
            return true;
        }

        if (!isShiftDown()) {
            d *= 7.0;
        }

        this.minecraft.gui.getChat().scroll(d);
        return true;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.suggestions != null && this.suggestions.mouseClicked((int)d, (int)e, i)) {
            return true;
        }

        if (i == 0) {
            Text text = this.minecraft.gui.getChat().getMessageAt(d, e);
            if (text != null && this.handleClickEvent(text)) {
                return true;
            }
        }

        return this.chatField.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    protected void insertText(String string, boolean bl) {
        if (bl) {
            this.chatField.setText(string);
        } else {
            this.chatField.write(string);
        }
    }

    public void goThroughHistory(int i) {
        int j = this.messageHistorySize + i;
        int k = this.minecraft.gui.getChat().getRecentMessages().size();
        j = MathHelper.clamp(j, 0, k);
        if (j != this.messageHistorySize) {
            if (j == k) {
                this.messageHistorySize = k;
                this.chatField.setText(this.lastChatMessage);
            } else {
                if (this.messageHistorySize == k) {
                    this.lastChatMessage = this.chatField.getText();
                }

                this.chatField.setText(this.minecraft.gui.getChat().getRecentMessages().get(j));
                this.messageHistorySize = j;
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        fill(2, this.height - 14, this.width - 2, this.height - 2, Integer.MIN_VALUE);
        this.chatField.render(i, j, f);
        if (this.suggestions != null) {
            this.suggestions.render(i, j);
        } else {
            int k = 0;

            for (String string : this.commandUsage) {
                fill(
                    this.commandUsagePosition - 1,
                    this.height - 14 - 13 - 12 * k,
                    this.commandUsagePosition + this.commandUsageWidth + 1,
                    this.height - 2 - 13 - 12 * k,
                    -16777216
                );
                this.textRenderer.drawWithShadow(string, this.commandUsagePosition, this.height - 14 - 13 + 2 - 12 * k, -1);
                k++;
            }
        }

        Text text = this.minecraft.gui.getChat().getMessageAt(i, j);
        if (text != null && text.getStyle().getHoverEvent() != null) {
            this.renderTextHoverEffect(text, i, j);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void m_50084540(Formatting formatting) {
        CommandContextBuilder<SuggestionProvider> commandContextBuilder = this.currentParse.getContext();
        CommandContextBuilder<SuggestionProvider> commandContextBuilder2 = commandContextBuilder.getLastChild();
        if (!commandContextBuilder2.getNodes().isEmpty()) {
            CommandNode<SuggestionProvider> commandNode;
            int i;
            if (this.currentParse.getReader().canRead()) {
                Entry<CommandNode<SuggestionProvider>, StringRange> entry = Iterables.getLast(commandContextBuilder2.getNodes().entrySet());
                commandNode = entry.getKey();
                i = entry.getValue().getEnd() + 1;
            } else if (commandContextBuilder2.getNodes().size() > 1) {
                Entry<CommandNode<SuggestionProvider>, StringRange> entry2 = Iterables.get(
                    commandContextBuilder2.getNodes().entrySet(), commandContextBuilder2.getNodes().size() - 2
                );
                commandNode = entry2.getKey();
                i = entry2.getValue().getEnd() + 1;
            } else {
                if (commandContextBuilder == commandContextBuilder2 || commandContextBuilder2.getNodes().size() <= 0) {
                    return;
                }

                Entry<CommandNode<SuggestionProvider>, StringRange> entry3 = Iterables.getLast(commandContextBuilder2.getNodes().entrySet());
                commandNode = entry3.getKey();
                i = entry3.getValue().getEnd() + 1;
            }

            Map<CommandNode<SuggestionProvider>, String> map = this.minecraft
                .player
                .networkHandler
                .getCommands()
                .getSmartUsage(commandNode, this.minecraft.player.networkHandler.getSuggestionProvider());
            List<String> list = Lists.newArrayList();
            int m = 0;

            for (Entry<CommandNode<SuggestionProvider>, String> entry4 : map.entrySet()) {
                if (!(entry4.getKey() instanceof LiteralCommandNode)) {
                    list.add(formatting + entry4.getValue());
                    m = Math.max(m, this.textRenderer.getWidth(entry4.getValue()));
                }
            }

            if (!list.isEmpty()) {
                this.commandUsage.addAll(list);
                this.commandUsagePosition = this.chatField.getScreenX(i) + this.textRenderer.getWidth(" ");
                this.commandUsageWidth = m;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class SuggestionsList {
        private final C_64846225 box;
        private final List<String> f_90227222;
        private final String f_42935159;
        private int offset;
        private int current = 0;
        private Vec2f mousePos = Vec2f.ZERO;

        private SuggestionsList(int i, int j, int k, List<String> list, String string) {
            this.f_42935159 = string;
            this.box = new C_64846225(i - 1, j - 3 - Math.min(list.size(), 10) * 12, k + 1, Math.min(list.size(), 10) * 12);
            this.f_90227222 = list;
        }

        public void render(int i, int j) {
            int k = Math.min(this.f_90227222.size(), 10);
            int l = -5592406;
            boolean bl = this.offset > 0;
            boolean bl2 = this.f_90227222.size() > this.offset + k;
            boolean bl3 = bl || bl2;
            boolean bl4 = this.mousePos.x != i || this.mousePos.y != j;
            if (bl4) {
                this.mousePos = new Vec2f(i, j);
            }

            if (bl3) {
                GuiElement.fill(this.box.getX(), this.box.getY() - 1, this.box.getX() + this.box.getWidth(), this.box.getY(), -805306368);
                GuiElement.fill(
                    this.box.getX(),
                    this.box.getY() + this.box.getHeight(),
                    this.box.getX() + this.box.getWidth(),
                    this.box.getY() + this.box.getHeight() + 1,
                    -805306368
                );
                if (bl) {
                    for (int m = 0; m < this.box.getWidth(); m++) {
                        if (m % 2 == 0) {
                            GuiElement.fill(this.box.getX() + m, this.box.getY() - 1, this.box.getX() + m + 1, this.box.getY(), -1);
                        }
                    }
                }

                if (bl2) {
                    for (int n = 0; n < this.box.getWidth(); n++) {
                        if (n % 2 == 0) {
                            GuiElement.fill(
                                this.box.getX() + n,
                                this.box.getY() + this.box.getHeight(),
                                this.box.getX() + n + 1,
                                this.box.getY() + this.box.getHeight() + 1,
                                -1
                            );
                        }
                    }
                }
            }

            for (int o = 0; o < k; o++) {
                String string = this.f_90227222.get(o + this.offset);
                GuiElement.fill(this.box.getX(), this.box.getY() + 12 * o, this.box.getX() + this.box.getWidth(), this.box.getY() + 12 * o + 12, -805306368);
                if (bl4
                    && i > this.box.getX()
                    && i < this.box.getX() + this.box.getWidth()
                    && j > this.box.getY() + 12 * o
                    && j < this.box.getY() + 12 * o + 12) {
                    this.current = o + this.offset;
                }

                ChatScreen.this.textRenderer
                    .drawWithShadow(string, this.box.getX() + 1, this.box.getY() + 2 + 12 * o, o + this.offset == this.current ? -256 : -5592406);
            }
        }

        public boolean mouseClicked(int i, int j, int k) {
            if (!this.box.contains(i, j)) {
                return false;
            }

            int l = (j - this.box.getY()) / 12 + this.offset;
            if (l >= 0 && l < this.f_90227222.size()) {
                ChatScreen.this.chatField.setText(this.f_42935159 + this.f_90227222.get(l));
            }

            return true;
        }

        public boolean mouseScrolled(double d) {
            int i = (int)(
                ChatScreen.this.minecraft.mouseHandler.xpos()
                    * ChatScreen.this.minecraft.window.getGuiScaledWidth()
                    / ChatScreen.this.minecraft.window.getScreenWidth()
            );
            int j = (int)(
                ChatScreen.this.minecraft.mouseHandler.ypos()
                    * ChatScreen.this.minecraft.window.getGuiScaledHeight()
                    / ChatScreen.this.minecraft.window.getScreenHeight()
            );
            if (this.box.contains(i, j)) {
                this.offset = MathHelper.clamp((int)(this.offset - d), 0, this.f_90227222.size() - 10);
                return true;
            } else {
                return false;
            }
        }

        public boolean keyPressed(int i, int j, int k) {
            if (i == 265) {
                this.current--;
                if (this.current < 0) {
                    this.current = this.current + this.f_90227222.size();
                }

                int l = this.offset;
                int m = this.offset + 10 - 1;
                if (this.current < l) {
                    this.offset = MathHelper.clamp(this.current, 0, this.f_90227222.size() - 10);
                } else if (this.current > m) {
                    this.offset = MathHelper.clamp(this.current + 1 - 10, 0, this.f_90227222.size() - 10);
                }

                return true;
            } else if (i == 264 || i == 258) {
                this.current++;
                if (this.current >= this.f_90227222.size()) {
                    this.current = this.current - this.f_90227222.size();
                }

                int n = this.offset;
                int o = this.offset + 10 - 1;
                if (this.current < n) {
                    this.offset = MathHelper.clamp(this.current, 0, this.f_90227222.size() - 10);
                } else if (this.current > o) {
                    this.offset = MathHelper.clamp(this.current + 1 - 10, 0, this.f_90227222.size() - 10);
                }

                return true;
            } else if (i != 32 && i != 257) {
                if (i == 256) {
                    ChatScreen.this.suggestions = null;
                    return true;
                } else {
                    return false;
                }
            } else {
                if (this.current != -1) {
                    ChatScreen.this.chatField.setText(this.f_42935159 + this.f_90227222.get(this.current));
                }

                ChatScreen.this.suggestions = null;
                return true;
            }
        }
    }
}

