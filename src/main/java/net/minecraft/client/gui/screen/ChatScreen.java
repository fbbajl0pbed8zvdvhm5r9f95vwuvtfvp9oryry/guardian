package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    protected TextFieldWidget chatField;
    private String initialChatText = "";
    protected final List<String> commandUsage = Lists.newArrayList();
    private ParseResults<SuggestionProvider> currentParse;
    private CompletableFuture<CommandSuggestions> pendingSuggestions;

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
        this.updateCommandInfo();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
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
        } else if (i == 265) {
            this.goThroughHistory(-1);
            return true;
        } else if (i == 264) {
            this.goThroughHistory(1);
            return true;
        } else if (i == 266) {
            this.minecraft.gui.getChat().scroll(this.minecraft.gui.getChat().getVisibleLineCount() - 1);
            return true;
        } else if (i == 267) {
            this.minecraft.gui.getChat().scroll(-this.minecraft.gui.getChat().getVisibleLineCount() + 1);
            return true;
        } else {
            return this.chatField.keyPressed(i, j, k);
        }
    }

    private void updateCommandInfo() {
        this.currentParse = null;
        this.chatField.setSuggestion(null);
        if (this.chatField.getText().startsWith("/")) {
            CommandDispatcher<SuggestionProvider> commandDispatcher = this.minecraft.player.networkHandler.getCommands();
            String string = this.chatField.getText().substring(1);
            this.currentParse = commandDispatcher.parse(string, this.minecraft.player.networkHandler.getSuggestionProvider());
            StringBuilder stringBuilder = new StringBuilder(Formatting.GRAY.toString());
            List<CommandNode<SuggestionProvider>> list = Lists.newArrayList(commandDispatcher.getRoot());
            Formatting[] formattings = new Formatting[]{Formatting.AQUA, Formatting.YELLOW, Formatting.GREEN, Formatting.LIGHT_PURPLE, Formatting.GOLD};
            int i = 0;
            CommandContextBuilder<SuggestionProvider> commandContextBuilder = this.currentParse.getContext();

            while (commandContextBuilder.getChild() != null) {
                commandContextBuilder = commandContextBuilder.getChild();
            }

            for (Entry<CommandNode<SuggestionProvider>, StringRange> entry : commandContextBuilder.getNodes().entrySet()) {
                boolean bl = false;
                if (entry.getKey() instanceof ArgumentCommandNode) {
                    stringBuilder.append(formattings[i]);
                    if (++i == formattings.length) {
                        i = 0;
                    }

                    bl = true;
                }

                stringBuilder.append(entry.getKey().getUsageText());
                if (bl) {
                    stringBuilder.append(Formatting.GRAY);
                }

                stringBuilder.append(" ");
                list.add(entry.getKey());
            }

            stringBuilder.append(Formatting.GRAY);
            this.commandUsage.clear();
            this.pendingSuggestions = commandDispatcher.getCompletionSuggestions(this.currentParse);
            this.pendingSuggestions.thenRun(() -> {
                if (this.pendingSuggestions.isDone()) {
                    CommandSuggestions commandSuggestions = this.pendingSuggestions.join();
                    String string2 = StringUtils.getCommonPrefix(commandSuggestions.getSuggestions().toArray(new String[0]));
                    if (string2.length() > string.length() - commandSuggestions.getRange().getStart()) {
                        this.chatField.setSuggestion(string2.substring(string.length() - commandSuggestions.getRange().getStart()));
                    }
                }
            });
            if (list.size() > 0) {
                Map<CommandNode<SuggestionProvider>, String> map = commandDispatcher.getSmartUsage(
                    list.get(list.size() - 1), this.minecraft.player.networkHandler.getSuggestionProvider()
                );
                if (!map.isEmpty()) {
                    Set<String> set = Sets.newLinkedHashSet();
                    Set<String> set2 = Sets.newLinkedHashSet();

                    for (Entry<CommandNode<SuggestionProvider>, String> entry2 : map.entrySet()) {
                        CommandSyntaxException commandSyntaxException = this.currentParse.getExceptions().get(entry2.getKey());
                        if (commandSyntaxException != null
                            && (!this.pendingSuggestions.isDone() || this.pendingSuggestions.join().isEmpty() && this.currentParse.getReader().canRead())) {
                            if (commandSyntaxException.getType() != LiteralCommandNode.ERROR_INCORRECT_LITERAL) {
                                set.add(Formatting.RED.toString() + commandSyntaxException.getMessage());
                            }

                            set.add(stringBuilder + Formatting.RED.toString() + entry2.getValue());
                        } else {
                            set2.add(stringBuilder + entry2.getValue());
                        }
                    }

                    if (set2.isEmpty()) {
                        this.commandUsage.addAll(set);
                    } else {
                        this.commandUsage.addAll(set2);
                    }
                } else {
                    this.commandUsage.add(stringBuilder.toString());
                }
            } else {
                this.commandUsage.add(stringBuilder.toString());
            }
        } else {
            this.minecraft.gui.getChat().removeMessage(1);
            this.commandUsage.clear();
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
        CommandContextBuilder<SuggestionProvider> commandContextBuilder = this.currentParse.getContext();

        while (commandContextBuilder.getChild() != null) {
            commandContextBuilder = commandContextBuilder.getChild();
        }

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

        if (!isShiftDown()) {
            d *= 7.0;
        }

        this.minecraft.gui.getChat().scroll(d);
        return true;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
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

        for (int k = 0; k < this.commandUsage.size(); k++) {
            String string = this.commandUsage.get(k);
            fill(2, this.height - 14 - 13 - 12 * k, this.width - 2, this.height - 2 - 13 - 12 * k, -16777216);
            this.textRenderer.drawWithShadow(string, 4.0F, this.height - 14 - 13 + 2 - 12 * k, -1);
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
}

