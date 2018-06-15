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
import net.minecraft.unmapped.C_64846225;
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
    protected String f_22499615 = "";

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
                CommandBlockMinecartScreen.this.m_16214988();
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
        this.input.setFormatter(this::m_10245591);
        this.input.setResponder(this::m_07993107);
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
        this.m_63133396(string);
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

    protected void m_16214988() {
        this.getCommandExecutor().setTrackOutput(this.trackOutput);
        this.minecraft.openScreen(null);
    }

    @Override
    public void close() {
        this.m_16214988();
    }

    private void m_07993107(int i, String string) {
        if (!this.input.getText().equals(this.f_22499615)) {
            this.updateCommandInfo();
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 257 || i == 335) {
            this.updateCommandOutput();
            return true;
        }

        if (this.suggestions != null && this.suggestions.m_61655459(i, j, k)) {
            return true;
        }

        if (i == 258) {
            this.m_27041948();
        }

        return super.keyPressed(i, j, k);
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.suggestions != null && this.suggestions.m_17695460(MathHelper.clamp(d, -1.0, 1.0)) ? true : super.mouseScrolled(d);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.suggestions != null && this.suggestions.m_06973581((int)d, (int)e, i) ? true : super.mouseClicked(d, e, i);
    }

    protected void updateCommandInfo() {
        this.currentParse = null;
        this.f_22499615 = this.input.getText();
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
                this.m_76660388();
            }
        });
    }

    private void m_76660388() {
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
            this.m_73129581(Formatting.GRAY);
        }

        this.suggestions = null;
        if (this.minecraft.options.autoSuggestions) {
            this.m_27041948();
        }
    }

    private String m_10245591(String string, int i) {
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

    private void m_73129581(Formatting formatting) {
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
            this.suggestions.m_24624705(i, j);
        } else {
            k = 0;

            for (String string : this.commandUsage) {
                fill(this.commandUsagePosition - 1, 72 + 12 * k, this.commandUsagePosition + this.commandUsageWidth + 1, 84 + 12 * k, Integer.MIN_VALUE);
                this.textRenderer.drawWithShadow(string, this.commandUsagePosition, 74 + 12 * k, -1);
                k++;
            }
        }
    }

    public void m_27041948() {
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
                this.suggestions = new CommandBlockMinecartScreen.SuggestionsList(j, 72, i, suggestions, new CommandBlockMinecartScreen.C_89510710());
            }
        }
    }

    protected void m_63133396(String string) {
        this.f_22499615 = string;
        this.input.setText(string);
    }

    @Environment(EnvType.CLIENT)
    abstract class C_12734566 {
        private final String f_15134360;

        public C_12734566(String string) {
            this.f_15134360 = string.startsWith("/") ? string.substring(1) : string;
        }

        protected abstract void m_44330867(Suggestion suggestion);

        protected abstract void m_01045392(Suggestion suggestion);

        protected String m_01174558(Suggestion suggestion) {
            return suggestion.apply(this.f_15134360);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_89510710 extends CommandBlockMinecartScreen.C_12734566 {
        public C_89510710() {
            super(CommandBlockMinecartScreen.this.input.getText());
        }

        @Nullable
        private String m_36809386(String string, String string2) {
            String string3 = string.startsWith("/") ? string.substring(1) : string;
            return string2.startsWith(string3) ? string2.substring(string3.length()) : null;
        }

        @Override
        protected void m_44330867(Suggestion suggestion) {
            CommandBlockMinecartScreen.this.input.setSuggestion(this.m_36809386(CommandBlockMinecartScreen.this.input.getText(), this.m_01174558(suggestion)));
        }

        @Override
        protected void m_01045392(Suggestion suggestion) {
            String string = CommandBlockMinecartScreen.this.input.getText().startsWith("/") ? "/" : "";
            CommandBlockMinecartScreen.this.m_63133396(string + this.m_01174558(suggestion));
        }
    }

    @Environment(EnvType.CLIENT)
    class SuggestionsList {
        private final C_64846225 f_19163889;
        private final Suggestions f_56230606;
        private final CommandBlockMinecartScreen.C_12734566 f_02293817;
        private int f_26716284;
        private int f_90390771;
        private Vec2f f_75339776 = Vec2f.ZERO;
        private boolean f_54563013;

        private SuggestionsList(int i, int j, int k, Suggestions suggestions, CommandBlockMinecartScreen.C_12734566 c_12734566) {
            this.f_02293817 = c_12734566;
            this.f_19163889 = new C_64846225(i - 1, j, k + 1, Math.min(suggestions.getList().size(), 7) * 12);
            this.f_56230606 = suggestions;
            this.m_18406209(0);
        }

        public void m_24624705(int i, int j) {
            int k = Math.min(this.f_56230606.getList().size(), 7);
            int l = Integer.MIN_VALUE;
            int m = -5592406;
            boolean bl = this.f_26716284 > 0;
            boolean bl2 = this.f_56230606.getList().size() > this.f_26716284 + k;
            boolean bl3 = bl || bl2;
            boolean bl4 = this.f_75339776.x != i || this.f_75339776.y != j;
            if (bl4) {
                this.f_75339776 = new Vec2f(i, j);
            }

            if (bl3) {
                GuiElement.fill(
                    this.f_19163889.getX(),
                    this.f_19163889.getY() - 1,
                    this.f_19163889.getX() + this.f_19163889.getWidth(),
                    this.f_19163889.getY(),
                    Integer.MIN_VALUE
                );
                GuiElement.fill(
                    this.f_19163889.getX(),
                    this.f_19163889.getY() + this.f_19163889.getHeight(),
                    this.f_19163889.getX() + this.f_19163889.getWidth(),
                    this.f_19163889.getY() + this.f_19163889.getHeight() + 1,
                    Integer.MIN_VALUE
                );
                if (bl) {
                    for (int n = 0; n < this.f_19163889.getWidth(); n++) {
                        if (n % 2 == 0) {
                            GuiElement.fill(this.f_19163889.getX() + n, this.f_19163889.getY() - 1, this.f_19163889.getX() + n + 1, this.f_19163889.getY(), -1);
                        }
                    }
                }

                if (bl2) {
                    for (int o = 0; o < this.f_19163889.getWidth(); o++) {
                        if (o % 2 == 0) {
                            GuiElement.fill(
                                this.f_19163889.getX() + o,
                                this.f_19163889.getY() + this.f_19163889.getHeight(),
                                this.f_19163889.getX() + o + 1,
                                this.f_19163889.getY() + this.f_19163889.getHeight() + 1,
                                -1
                            );
                        }
                    }
                }
            }

            boolean bl5 = false;

            for (int p = 0; p < k; p++) {
                Suggestion suggestion = this.f_56230606.getList().get(p + this.f_26716284);
                GuiElement.fill(
                    this.f_19163889.getX(),
                    this.f_19163889.getY() + 12 * p,
                    this.f_19163889.getX() + this.f_19163889.getWidth(),
                    this.f_19163889.getY() + 12 * p + 12,
                    Integer.MIN_VALUE
                );
                if (i > this.f_19163889.getX()
                    && i < this.f_19163889.getX() + this.f_19163889.getWidth()
                    && j > this.f_19163889.getY() + 12 * p
                    && j < this.f_19163889.getY() + 12 * p + 12) {
                    if (bl4) {
                        this.m_18406209(p + this.f_26716284);
                    }

                    bl5 = true;
                }

                CommandBlockMinecartScreen.this.textRenderer
                    .drawWithShadow(
                        suggestion.getText(),
                        this.f_19163889.getX() + 1,
                        this.f_19163889.getY() + 2 + 12 * p,
                        p + this.f_26716284 == this.f_90390771 ? -256 : -5592406
                    );
            }

            if (bl5) {
                Message message = this.f_56230606.getList().get(this.f_90390771).getTooltip();
                if (message != null) {
                    CommandBlockMinecartScreen.this.renderTooltip(TextUtils.fromMessage(message).getFormattedString(), i, j);
                }
            }
        }

        public boolean m_06973581(int i, int j, int k) {
            if (!this.f_19163889.contains(i, j)) {
                return false;
            }

            int l = (j - this.f_19163889.getY()) / 12 + this.f_26716284;
            if (l >= 0 && l < this.f_56230606.getList().size()) {
                this.m_18406209(l);
                this.m_76726662();
            }

            return true;
        }

        public boolean m_17695460(double d) {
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
            if (this.f_19163889.contains(i, j)) {
                this.f_26716284 = MathHelper.clamp((int)(this.f_26716284 - d), 0, Math.max(this.f_56230606.getList().size() - 7, 0));
                return true;
            } else {
                return false;
            }
        }

        public boolean m_61655459(int i, int j, int k) {
            if (i == 265) {
                this.m_85748044(-1);
                this.f_54563013 = false;
                return true;
            }

            if (i == 264) {
                this.m_85748044(1);
                this.f_54563013 = false;
                return true;
            }

            if (i == 258) {
                if (this.f_54563013) {
                    this.m_85748044(Screen.isShiftDown() ? -1 : 1);
                }

                this.m_76726662();
                return true;
            } else if (i == 256) {
                this.m_37853298();
                return true;
            } else {
                return false;
            }
        }

        public void m_85748044(int i) {
            this.m_18406209(this.f_90390771 + i);
            int j = this.f_26716284;
            int k = this.f_26716284 + 7 - 1;
            if (this.f_90390771 < j) {
                this.f_26716284 = MathHelper.clamp(this.f_90390771, 0, Math.max(this.f_56230606.getList().size() - 7, 0));
            } else if (this.f_90390771 > k) {
                this.f_26716284 = MathHelper.clamp(this.f_90390771 + 1 - 7, 0, Math.max(this.f_56230606.getList().size() - 7, 0));
            }
        }

        public void m_18406209(int i) {
            this.f_90390771 = i;
            if (this.f_90390771 < 0) {
                this.f_90390771 = this.f_90390771 + this.f_56230606.getList().size();
            }

            if (this.f_90390771 >= this.f_56230606.getList().size()) {
                this.f_90390771 = this.f_90390771 - this.f_56230606.getList().size();
            }

            Suggestion suggestion = this.f_56230606.getList().get(this.f_90390771);
            this.f_02293817.m_44330867(suggestion);
        }

        public void m_76726662() {
            Suggestion suggestion = this.f_56230606.getList().get(this.f_90390771);
            this.f_02293817.m_01045392(suggestion);
            this.m_18406209(this.f_90390771);
            this.f_54563013 = true;
        }

        public void m_37853298() {
            CommandBlockMinecartScreen.this.suggestions = null;
        }
    }
}

