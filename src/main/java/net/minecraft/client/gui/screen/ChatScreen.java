package net.minecraft.client.gui.screen;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.unmapped.C_64846225;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("(\\s+)");
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    protected TextFieldWidget chatField;
    private String initialChatText = "";
    protected final List<String> commandUsage = Lists.newArrayList();
    protected int commandUsagePosition;
    protected int commandUsageWidth;
    private ParseResults<SuggestionProvider> currentParse;
    private CompletableFuture<Suggestions> pendingSuggestions;
    private ChatScreen.SuggestionsList suggestions;
    private String f_66802828 = "";
    private boolean hasEdits;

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
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.chatField.getText();
        this.init(minecraft, i, j);
        this.setChatLine(string);
        this.updateCommandInfo();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.gui.getChat().resetScroll();
    }

    @Override
    public void tick() {
        this.chatField.tick();
    }

    private void onEdited(int i, String string) {
        String string2 = this.chatField.getText();
        this.hasEdits = !string2.equals(this.initialChatText);
        if (!string2.equals(this.f_66802828)) {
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

            if (i == 258) {
                this.hasEdits = true;
                this.showSuggestions();
            }

            return this.chatField.keyPressed(i, j, k);
        }
    }

    public void showSuggestions() {
        if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
            int i = 0;
            Suggestions suggestions = this.pendingSuggestions.join();
            if (!suggestions.getList().isEmpty()) {
                for (Suggestion suggestion : suggestions.getList()) {
                    i = Math.max(i, this.textRenderer.getWidth(suggestion.getText()));
                }

                int j = this.m_99247910() ? 1 : 0;
                int k = MathHelper.clamp(this.chatField.getScreenX(suggestions.getRange().getStart() + j), 0, this.width - i);
                this.suggestions = new ChatScreen.SuggestionsList(
                    k, this.height - 12, i, suggestions, this.m_99247910() ? new ChatScreen.C_02365426() : new ChatScreen.C_78637641()
                );
            }
        }
    }

    private static int getIndexOfLastWord(String string) {
        if (Strings.isNullOrEmpty(string)) {
            return 0;
        }

        int i = 0;
        Matcher matcher = WHITESPACE_PATTERN.matcher(string);

        while (matcher.find()) {
            i = matcher.end();
        }

        return i;
    }

    private void updateCommandInfo() {
        this.currentParse = null;
        this.f_66802828 = this.chatField.getText();
        this.chatField.setSuggestion(null);
        this.suggestions = null;
        this.commandUsage.clear();
        if (this.m_99247910()) {
            CommandDispatcher<SuggestionProvider> commandDispatcher = this.minecraft.player.networkHandler.getCommands();
            String string = this.chatField.getText().substring(1);
            this.currentParse = commandDispatcher.parse(string, this.minecraft.player.networkHandler.getSuggestionProvider());
            this.pendingSuggestions = commandDispatcher.getCompletionSuggestions(this.currentParse);
            this.pendingSuggestions.thenRun(() -> {
                if (this.pendingSuggestions.isDone()) {
                    this.m_33993340();
                }
            });
        } else {
            int i = getIndexOfLastWord(this.f_66802828);
            Collection<String> collection = this.minecraft.player.networkHandler.getSuggestionProvider().getPlayerNames();
            this.pendingSuggestions = SuggestionProvider.suggestMatching(collection, new SuggestionsBuilder(this.f_66802828, i));
        }
    }

    private boolean m_99247910() {
        return this.chatField.getText().startsWith("/");
    }

    private void m_33993340() {
        if (this.pendingSuggestions.join().isEmpty() && !this.currentParse.getExceptions().isEmpty()) {
            int i = 0;

            for (Entry<CommandNode<SuggestionProvider>, CommandSyntaxException> entry : this.currentParse.getExceptions().entrySet()) {
                CommandSyntaxException commandSyntaxException = entry.getValue();
                if (commandSyntaxException.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect()) {
                    i++;
                } else {
                    this.commandUsage.add(commandSyntaxException.getMessage());
                }
            }

            if (i > 0) {
                this.commandUsage.add(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create().getMessage());
            }
        }

        this.commandUsagePosition = 0;
        this.commandUsageWidth = this.width;
        if (this.commandUsage.isEmpty()) {
            this.m_50084540(Formatting.GRAY);
        }

        this.suggestions = null;
        if (this.hasEdits && this.minecraft.options.autoSuggestions) {
            this.showSuggestions();
        }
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
                stringBuilder.append(string, j, l);
                stringBuilder.append(formattings[k]);
                stringBuilder.append(string, l, m);
                stringBuilder.append(string2);
                j = m;
            }
        }

        if (this.currentParse.getReader().canRead()) {
            int n = Math.max(this.currentParse.getReader().getCursor() - i, 0);
            if (n < string.length()) {
                int o = Math.min(n + this.currentParse.getReader().getRemainingLength(), string.length());
                stringBuilder.append(string, j, n);
                stringBuilder.append(Formatting.RED);
                stringBuilder.append(string, n, o);
                j = o;
            }
        }

        stringBuilder.append(string, j, string.length());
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
                this.suggestions = null;
                this.messageHistorySize = j;
                this.hasEdits = false;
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
                if (commandContextBuilder == commandContextBuilder2 || commandContextBuilder2.getNodes().isEmpty()) {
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
                this.commandUsagePosition = MathHelper.clamp(this.chatField.getScreenX(i) + this.textRenderer.getWidth(" "), 0, this.width - m);
                this.commandUsageWidth = m;
            }
        }
    }

    @Nullable
    private static String m_37267861(String string, String string2) {
        return string2.startsWith(string) ? string2.substring(string.length()) : null;
    }

    private void setChatLine(String string) {
        this.f_66802828 = string;
        this.chatField.setText(string);
    }

    @Environment(EnvType.CLIENT)
    class C_02365426 extends ChatScreen.C_16032646 {
        public C_02365426() {
            super(ChatScreen.this.chatField.getText().substring(1));
        }

        @Override
        protected void m_76692664(Suggestion suggestion) {
            ChatScreen.this.chatField.setSuggestion(ChatScreen.m_37267861(ChatScreen.this.chatField.getText(), "/" + this.m_33750665(suggestion)));
        }

        @Override
        protected void m_99820946(Suggestion suggestion) {
            ChatScreen.this.setChatLine("/" + this.m_33750665(suggestion));
        }
    }

    @Environment(EnvType.CLIENT)
    abstract class C_16032646 {
        private final String f_77126640;

        public C_16032646(String string) {
            this.f_77126640 = string;
        }

        protected abstract void m_76692664(Suggestion suggestion);

        protected abstract void m_99820946(Suggestion suggestion);

        protected String m_33750665(Suggestion suggestion) {
            return suggestion.apply(this.f_77126640);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_78637641 extends ChatScreen.C_16032646 {
        public C_78637641() {
            super(ChatScreen.this.chatField.getText());
        }

        @Override
        protected void m_76692664(Suggestion suggestion) {
            ChatScreen.this.chatField.setSuggestion(ChatScreen.m_37267861(ChatScreen.this.chatField.getText(), this.m_33750665(suggestion)));
        }

        @Override
        public void m_99820946(Suggestion suggestion) {
            ChatScreen.this.setChatLine(this.m_33750665(suggestion));
        }
    }

    @Environment(EnvType.CLIENT)
    class SuggestionsList {
        private final C_64846225 box;
        private final Suggestions suggestions;
        private final ChatScreen.C_16032646 input;
        private int offset;
        private int current;
        private Vec2f mousePos = Vec2f.ZERO;
        private boolean cycle;

        private SuggestionsList(int i, int j, int k, Suggestions suggestions, ChatScreen.C_16032646 c_16032646) {
            this.input = c_16032646;
            this.box = new C_64846225(i - 1, j - 3 - Math.min(suggestions.getList().size(), 10) * 12, k + 1, Math.min(suggestions.getList().size(), 10) * 12);
            this.suggestions = suggestions;
            this.select(0);
        }

        public void render(int i, int j) {
            int k = Math.min(this.suggestions.getList().size(), 10);
            int l = -5592406;
            boolean bl = this.offset > 0;
            boolean bl2 = this.suggestions.getList().size() > this.offset + k;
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

            boolean bl5 = false;

            for (int o = 0; o < k; o++) {
                Suggestion suggestion = this.suggestions.getList().get(o + this.offset);
                GuiElement.fill(this.box.getX(), this.box.getY() + 12 * o, this.box.getX() + this.box.getWidth(), this.box.getY() + 12 * o + 12, -805306368);
                if (i > this.box.getX() && i < this.box.getX() + this.box.getWidth() && j > this.box.getY() + 12 * o && j < this.box.getY() + 12 * o + 12) {
                    if (bl4) {
                        this.select(o + this.offset);
                    }

                    bl5 = true;
                }

                ChatScreen.this.textRenderer
                    .drawWithShadow(suggestion.getText(), this.box.getX() + 1, this.box.getY() + 2 + 12 * o, o + this.offset == this.current ? -256 : -5592406);
            }

            if (bl5) {
                Message message = this.suggestions.getList().get(this.current).getTooltip();
                if (message != null) {
                    ChatScreen.this.renderTooltip(TextUtils.fromMessage(message).getFormattedString(), i, j);
                }
            }
        }

        public boolean mouseClicked(int i, int j, int k) {
            if (!this.box.contains(i, j)) {
                return false;
            }

            int l = (j - this.box.getY()) / 12 + this.offset;
            if (l >= 0 && l < this.suggestions.getList().size()) {
                this.select(l);
                this.useSuggestion();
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
                this.offset = MathHelper.clamp((int)(this.offset - d), 0, Math.max(this.suggestions.getList().size() - 10, 0));
                return true;
            } else {
                return false;
            }
        }

        public boolean keyPressed(int i, int j, int k) {
            if (i == 265) {
                this.cycle(-1);
                this.cycle = false;
                return true;
            }

            if (i == 264) {
                this.cycle(1);
                this.cycle = false;
                return true;
            }

            if (i == 258) {
                if (this.cycle) {
                    this.cycle(Screen.isShiftDown() ? -1 : 1);
                }

                this.useSuggestion();
                return true;
            } else if (i == 256) {
                this.hide();
                return true;
            } else {
                return false;
            }
        }

        public void cycle(int i) {
            this.select(this.current + i);
            int j = this.offset;
            int k = this.offset + 10 - 1;
            if (this.current < j) {
                this.offset = MathHelper.clamp(this.current, 0, Math.max(this.suggestions.getList().size() - 10, 0));
            } else if (this.current > k) {
                this.offset = MathHelper.clamp(this.current + 1 - 10, 0, Math.max(this.suggestions.getList().size() - 10, 0));
            }
        }

        public void select(int i) {
            this.current = i;
            if (this.current < 0) {
                this.current = this.current + this.suggestions.getList().size();
            }

            if (this.current >= this.suggestions.getList().size()) {
                this.current = this.current - this.suggestions.getList().size();
            }

            Suggestion suggestion = this.suggestions.getList().get(this.current);
            this.input.m_76692664(suggestion);
        }

        public void useSuggestion() {
            Suggestion suggestion = this.suggestions.getList().get(this.current);
            this.input.m_99820946(suggestion);
            this.select(this.current);
            this.cycle = true;
        }

        public void hide() {
            ChatScreen.this.suggestions = null;
        }
    }
}

