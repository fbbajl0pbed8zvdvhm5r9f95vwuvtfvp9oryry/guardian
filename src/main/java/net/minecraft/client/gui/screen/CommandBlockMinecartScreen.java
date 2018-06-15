package net.minecraft.client.gui.screen;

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
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Formatting;
import net.minecraft.text.TextUtils;
import net.minecraft.unmapped.C_4431058;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

@Environment(EnvType.CLIENT)
public abstract class CommandBlockMinecartScreen extends Screen {
    protected TextFieldWidget input;
    protected TextFieldWidget output;
    protected ButtonWidget doneButton;
    protected ButtonWidget cancelButton;
    protected ButtonWidget toggleOutputButton;
    protected boolean trackOutput;
    protected final List<String> commandUsage = Lists.newArrayList();
    protected int commandUsagePosition;
    protected int commandUsageWidth;
    protected ParseResults<SuggestionProvider> currentParse;
    protected CompletableFuture<Suggestions> pendingSuggestions;
    protected CommandBlockMinecartScreen.SuggestionsList suggestions;
    protected String f_2387519 = "";

    @Override
    public void tick() {
        this.input.tick();
    }

    abstract CommandExecutor getCommandExecutor();

    abstract int getPrevY();

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                CommandBlockMinecartScreen.this.updateCommandOutput();
            }
        });
        this.cancelButton = this.addButton(new ButtonWidget(1, this.width / 2 + 4, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                CommandBlockMinecartScreen.this.m_2295116();
            }
        });
        this.toggleOutputButton = this.addButton(new ButtonWidget(4, this.width / 2 + 150 - 20, this.getPrevY(), 20, 20, "O") {
            @Override
            public void click(double d, double e) {
                CommandExecutor commandExecutor = CommandBlockMinecartScreen.this.getCommandExecutor();
                commandExecutor.setTrackOutput(!commandExecutor.trackOutput());
                CommandBlockMinecartScreen.this.updateToggleOutputButton();
            }
        });
        this.input = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 150, 50, 300, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    CommandBlockMinecartScreen.this.output.setFocused(false);
                }
            }
        };
        this.input.setMaxLength(32500);
        this.input.setFormatter(this::m_1473961);
        this.input.setResponder(this::m_9212341);
        this.children.add(this.input);
        this.output = new TextFieldWidget(3, this.textRenderer, this.width / 2 - 150, this.getPrevY(), 276, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    CommandBlockMinecartScreen.this.input.setFocused(false);
                }
            }
        };
        this.output.setMaxLength(32500);
        this.output.setEditable(false);
        this.output.setText("-");
        this.children.add(this.output);
        this.input.setFocused(true);
        this.setFocused(this.input);
        this.updateCommandInfo();
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.input.getText();
        this.init(minecraft, i, j);
        this.m_9668007(string);
        this.updateCommandInfo();
    }

    protected void updateToggleOutputButton() {
        if (this.getCommandExecutor().trackOutput()) {
            this.toggleOutputButton.message = "O";
            this.output.setText(this.getCommandExecutor().getLastOutput().getString());
        } else {
            this.toggleOutputButton.message = "X";
            this.output.setText("-");
        }
    }

    protected void updateCommandOutput() {
        CommandExecutor commandExecutor = this.getCommandExecutor();
        PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
        this.syncSettingsToServer(commandExecutor, packetByteBuf);
        if (!commandExecutor.trackOutput()) {
            commandExecutor.setLastOutput(null);
        }

        this.minecraft.openScreen(null);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    protected abstract void syncSettingsToServer(CommandExecutor commandExecutor, PacketByteBuf packetByteBuf);

    protected void m_2295116() {
        this.getCommandExecutor().setTrackOutput(this.trackOutput);
        this.minecraft.openScreen(null);
    }

    @Override
    public void close() {
        this.m_2295116();
    }

    private void m_9212341(int i, String string) {
        if (!this.input.getText().equals(this.f_2387519)) {
            this.updateCommandInfo();
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 257 || i == 335) {
            this.updateCommandOutput();
            return true;
        }

        if (this.suggestions != null && this.suggestions.m_3484180(i, j, k)) {
            return true;
        }

        if (i == 258) {
            this.m_2908966();
        }

        return super.keyPressed(i, j, k);
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.suggestions != null && this.suggestions.m_8973911(MathHelper.clamp(d, -1.0, 1.0)) ? true : super.mouseScrolled(d);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.suggestions != null && this.suggestions.m_4086964((int)d, (int)e, i) ? true : super.mouseClicked(d, e, i);
    }

    protected void updateCommandInfo() {
        this.currentParse = null;
        this.f_2387519 = this.input.getText();
        this.input.setSuggestion(null);
        this.suggestions = null;
        this.commandUsage.clear();
        CommandDispatcher<SuggestionProvider> commandDispatcher = this.minecraft.player.networkHandler.getCommands();
        String string = this.input.getText();
        string = string.startsWith("/") ? string.substring(1) : string;
        this.currentParse = commandDispatcher.parse(string, this.minecraft.player.networkHandler.getSuggestionProvider());
        this.pendingSuggestions = commandDispatcher.getCompletionSuggestions(this.currentParse);
        this.pendingSuggestions.thenRun(() -> {
            if (this.pendingSuggestions.isDone()) {
                this.m_0222231();
            }
        });
    }

    private void m_0222231() {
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
            this.m_5085778(Formatting.GRAY);
        }

        this.suggestions = null;
        if (this.minecraft.options.autoSuggestions) {
            this.m_2908966();
        }
    }

    private String m_1473961(String string, int i) {
        if (this.input.getText().startsWith("/")) {
            i--;
        }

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

    private void m_5085778(Formatting formatting) {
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
                this.commandUsagePosition = MathHelper.clamp(
                    this.input.getScreenX(i) + this.textRenderer.getWidth(" "),
                    0,
                    this.input.getScreenX(0) + this.textRenderer.getWidth(" ") + this.input.getInnerWidth() - m
                );
                this.commandUsageWidth = m;
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("advMode.setCommand"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("advMode.command"), this.width / 2 - 150, 40, 10526880);
        this.input.render(i, j, f);
        int k = 75;
        if (!this.output.getText().isEmpty()) {
            k += 5 * this.textRenderer.fontHeight + 1 + this.getPrevY() - 135;
            this.drawString(this.textRenderer, I18n.translate("advMode.previousOutput"), this.width / 2 - 150, k + 4, 10526880);
            this.output.render(i, j, f);
        }

        super.render(i, j, f);
        if (this.suggestions != null) {
            this.suggestions.m_0559312(i, j);
        } else {
            k = 0;

            for (String string : this.commandUsage) {
                fill(this.commandUsagePosition - 1, 72 + 12 * k, this.commandUsagePosition + this.commandUsageWidth + 1, 84 + 12 * k, Integer.MIN_VALUE);
                this.textRenderer.drawWithShadow(string, this.commandUsagePosition, 74 + 12 * k, -1);
                k++;
            }
        }
    }

    public void m_2908966() {
        if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
            Suggestions suggestions = this.pendingSuggestions.join();
            if (!suggestions.isEmpty()) {
                int i = 0;

                for (Suggestion suggestion : suggestions.getList()) {
                    i = Math.max(i, this.textRenderer.getWidth(suggestion.getText()));
                }

                int j = MathHelper.clamp(
                    this.input.getScreenX(suggestions.getRange().getStart()) + this.textRenderer.getWidth(" "),
                    0,
                    this.input.getScreenX(0) + this.textRenderer.getWidth(" ") + this.input.getInnerWidth() - i
                );
                this.suggestions = new CommandBlockMinecartScreen.SuggestionsList(j, 72, i, suggestions, new CommandBlockMinecartScreen.C_6471260());
            }
        }
    }

    protected void m_9668007(String string) {
        this.f_2387519 = string;
        this.input.setText(string);
    }

    @Environment(EnvType.CLIENT)
    abstract class C_4162832 {
        private final String f_3463382;

        public C_4162832(String string) {
            this.f_3463382 = string.startsWith("/") ? string.substring(1) : string;
        }

        protected abstract void m_4899641(Suggestion suggestion);

        protected abstract void m_3472668(Suggestion suggestion);

        protected String m_7980719(Suggestion suggestion) {
            return suggestion.apply(this.f_3463382);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6471260 extends CommandBlockMinecartScreen.C_4162832 {
        public C_6471260() {
            super(CommandBlockMinecartScreen.this.input.getText());
        }

        @Nullable
        private String m_8007154(String string, String string2) {
            String string3 = string.startsWith("/") ? string.substring(1) : string;
            return string2.startsWith(string3) ? string2.substring(string3.length()) : null;
        }

        @Override
        protected void m_4899641(Suggestion suggestion) {
            CommandBlockMinecartScreen.this.input.setSuggestion(this.m_8007154(CommandBlockMinecartScreen.this.input.getText(), this.m_7980719(suggestion)));
        }

        @Override
        protected void m_3472668(Suggestion suggestion) {
            String string = CommandBlockMinecartScreen.this.input.getText().startsWith("/") ? "/" : "";
            CommandBlockMinecartScreen.this.m_9668007(string + this.m_7980719(suggestion));
        }
    }

    @Environment(EnvType.CLIENT)
    class SuggestionsList {
        private final C_4431058 f_6694495;
        private final Suggestions f_3141110;
        private final CommandBlockMinecartScreen.C_4162832 f_9487152;
        private int f_4694926;
        private int f_4679239;
        private Vec2f f_4293441 = Vec2f.ZERO;
        private boolean f_2863608;

        private SuggestionsList(int i, int j, int k, Suggestions suggestions, CommandBlockMinecartScreen.C_4162832 c_4162832) {
            this.f_9487152 = c_4162832;
            this.f_6694495 = new C_4431058(i - 1, j, k + 1, Math.min(suggestions.getList().size(), 7) * 12);
            this.f_3141110 = suggestions;
            this.m_5115157(0);
        }

        public void m_0559312(int i, int j) {
            int k = Math.min(this.f_3141110.getList().size(), 7);
            int l = Integer.MIN_VALUE;
            int m = -5592406;
            boolean bl = this.f_4694926 > 0;
            boolean bl2 = this.f_3141110.getList().size() > this.f_4694926 + k;
            boolean bl3 = bl || bl2;
            boolean bl4 = this.f_4293441.x != i || this.f_4293441.y != j;
            if (bl4) {
                this.f_4293441 = new Vec2f(i, j);
            }

            if (bl3) {
                GuiElement.fill(
                    this.f_6694495.getX(),
                    this.f_6694495.getY() - 1,
                    this.f_6694495.getX() + this.f_6694495.getWidth(),
                    this.f_6694495.getY(),
                    Integer.MIN_VALUE
                );
                GuiElement.fill(
                    this.f_6694495.getX(),
                    this.f_6694495.getY() + this.f_6694495.getHeight(),
                    this.f_6694495.getX() + this.f_6694495.getWidth(),
                    this.f_6694495.getY() + this.f_6694495.getHeight() + 1,
                    Integer.MIN_VALUE
                );
                if (bl) {
                    for (int n = 0; n < this.f_6694495.getWidth(); n++) {
                        if (n % 2 == 0) {
                            GuiElement.fill(this.f_6694495.getX() + n, this.f_6694495.getY() - 1, this.f_6694495.getX() + n + 1, this.f_6694495.getY(), -1);
                        }
                    }
                }

                if (bl2) {
                    for (int o = 0; o < this.f_6694495.getWidth(); o++) {
                        if (o % 2 == 0) {
                            GuiElement.fill(
                                this.f_6694495.getX() + o,
                                this.f_6694495.getY() + this.f_6694495.getHeight(),
                                this.f_6694495.getX() + o + 1,
                                this.f_6694495.getY() + this.f_6694495.getHeight() + 1,
                                -1
                            );
                        }
                    }
                }
            }

            boolean bl5 = false;

            for (int p = 0; p < k; p++) {
                Suggestion suggestion = this.f_3141110.getList().get(p + this.f_4694926);
                GuiElement.fill(
                    this.f_6694495.getX(),
                    this.f_6694495.getY() + 12 * p,
                    this.f_6694495.getX() + this.f_6694495.getWidth(),
                    this.f_6694495.getY() + 12 * p + 12,
                    Integer.MIN_VALUE
                );
                if (i > this.f_6694495.getX()
                    && i < this.f_6694495.getX() + this.f_6694495.getWidth()
                    && j > this.f_6694495.getY() + 12 * p
                    && j < this.f_6694495.getY() + 12 * p + 12) {
                    if (bl4) {
                        this.m_5115157(p + this.f_4694926);
                    }

                    bl5 = true;
                }

                CommandBlockMinecartScreen.this.textRenderer
                    .drawWithShadow(
                        suggestion.getText(),
                        this.f_6694495.getX() + 1,
                        this.f_6694495.getY() + 2 + 12 * p,
                        p + this.f_4694926 == this.f_4679239 ? -256 : -5592406
                    );
            }

            if (bl5) {
                Message message = this.f_3141110.getList().get(this.f_4679239).getTooltip();
                if (message != null) {
                    CommandBlockMinecartScreen.this.renderTooltip(TextUtils.fromMessage(message).getFormattedString(), i, j);
                }
            }
        }

        public boolean m_4086964(int i, int j, int k) {
            if (!this.f_6694495.contains(i, j)) {
                return false;
            }

            int l = (j - this.f_6694495.getY()) / 12 + this.f_4694926;
            if (l >= 0 && l < this.f_3141110.getList().size()) {
                this.m_5115157(l);
                this.m_3855179();
            }

            return true;
        }

        public boolean m_8973911(double d) {
            int i = (int)(
                CommandBlockMinecartScreen.this.minecraft.mouseHandler.xpos()
                    * CommandBlockMinecartScreen.this.minecraft.window.getGuiScaledWidth()
                    / CommandBlockMinecartScreen.this.minecraft.window.getScreenWidth()
            );
            int j = (int)(
                CommandBlockMinecartScreen.this.minecraft.mouseHandler.ypos()
                    * CommandBlockMinecartScreen.this.minecraft.window.getGuiScaledHeight()
                    / CommandBlockMinecartScreen.this.minecraft.window.getScreenHeight()
            );
            if (this.f_6694495.contains(i, j)) {
                this.f_4694926 = MathHelper.clamp((int)(this.f_4694926 - d), 0, Math.max(this.f_3141110.getList().size() - 7, 0));
                return true;
            } else {
                return false;
            }
        }

        public boolean m_3484180(int i, int j, int k) {
            if (i == 265) {
                this.m_4995051(-1);
                this.f_2863608 = false;
                return true;
            }

            if (i == 264) {
                this.m_4995051(1);
                this.f_2863608 = false;
                return true;
            }

            if (i == 258) {
                if (this.f_2863608) {
                    this.m_4995051(Screen.isShiftDown() ? -1 : 1);
                }

                this.m_3855179();
                return true;
            } else if (i == 256) {
                this.m_8675714();
                return true;
            } else {
                return false;
            }
        }

        public void m_4995051(int i) {
            this.m_5115157(this.f_4679239 + i);
            int j = this.f_4694926;
            int k = this.f_4694926 + 7 - 1;
            if (this.f_4679239 < j) {
                this.f_4694926 = MathHelper.clamp(this.f_4679239, 0, Math.max(this.f_3141110.getList().size() - 7, 0));
            } else if (this.f_4679239 > k) {
                this.f_4694926 = MathHelper.clamp(this.f_4679239 + 1 - 7, 0, Math.max(this.f_3141110.getList().size() - 7, 0));
            }
        }

        public void m_5115157(int i) {
            this.f_4679239 = i;
            if (this.f_4679239 < 0) {
                this.f_4679239 = this.f_4679239 + this.f_3141110.getList().size();
            }

            if (this.f_4679239 >= this.f_3141110.getList().size()) {
                this.f_4679239 = this.f_4679239 - this.f_3141110.getList().size();
            }

            Suggestion suggestion = this.f_3141110.getList().get(this.f_4679239);
            this.f_9487152.m_4899641(suggestion);
        }

        public void m_3855179() {
            Suggestion suggestion = this.f_3141110.getList().get(this.f_4679239);
            this.f_9487152.m_3472668(suggestion);
            this.m_5115157(this.f_4679239);
            this.f_2863608 = true;
        }

        public void m_8675714() {
            CommandBlockMinecartScreen.this.suggestions = null;
        }
    }
}

