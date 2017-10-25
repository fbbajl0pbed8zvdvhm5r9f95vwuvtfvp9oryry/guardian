package net.minecraft.client.gui.screen;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.command.CommandSuggestionsConsumer;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen implements CommandSuggestionsConsumer {
    private static final Logger LOGGER = LogManager.getLogger();
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    private net.minecraft.client.command.CommandSuggestions commandSuggestions;
    protected TextFieldWidget chatField;
    private String initialChatText = "";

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
        this.children.add(this.chatField);
        this.commandSuggestions = new ChatScreen.CommandSuggestions(this.chatField);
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

    @Override
    public boolean charTyped(char c, int i) {
        this.commandSuggestions.keyPressed();
        this.commandSuggestions.invalidate();
        return super.charTyped(c, i);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        this.commandSuggestions.keyPressed();
        if (i == 258) {
            this.commandSuggestions.useSuggestion();
            return true;
        }

        this.commandSuggestions.invalidate();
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
            Text text = this.minecraft.gui.getChat().getMessageAt(this.minecraft.mouseHandler.xpos(), this.minecraft.mouseHandler.ypos());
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
        Text text = this.minecraft.gui.getChat().getMessageAt(this.minecraft.mouseHandler.xpos(), this.minecraft.mouseHandler.ypos());
        if (text != null && text.getStyle().getHoverEvent() != null) {
            this.renderTextHoverEffect(text, i, j);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public void accept(String... strings) {
        this.commandSuggestions.acceptSuggestions(strings);
    }

    @Environment(EnvType.CLIENT)
    public static class CommandSuggestions extends net.minecraft.client.command.CommandSuggestions {
        private final Minecraft minecraft = Minecraft.getInstance();

        public CommandSuggestions(TextFieldWidget textFieldWidget) {
            super(textFieldWidget, false);
        }

        @Override
        public void useSuggestion() {
            super.useSuggestion();
            if (this.suggestions.size() > 1) {
                StringBuilder stringBuilder = new StringBuilder();

                for (String string : this.suggestions) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(string);
                }

                this.minecraft.gui.getChat().addMessage(new LiteralText(stringBuilder.toString()), 1);
            }
        }

        @Nullable
        @Override
        public BlockPos getTargetPos() {
            BlockPos blockPos = null;
            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult.Type.BLOCK) {
                blockPos = this.minecraft.crosshairTarget.getPos();
            }

            return blockPos;
        }
    }
}

