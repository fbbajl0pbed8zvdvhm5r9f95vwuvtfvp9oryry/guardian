package net.minecraft.client.gui.screen;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.command.CommandSuggestionsConsumer;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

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

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.messageHistorySize = this.minecraft.gui.getChat().getRecentMessages().size();
        this.chatField = new TextFieldWidget(0, this.textRenderer, 4, this.height - 12, this.width - 4, 12);
        this.chatField.setMaxLength(100);
        this.chatField.setHasBorder(false);
        this.chatField.setFocused(true);
        this.chatField.setText(this.initialChatText);
        this.chatField.setFocusUnlocked(false);
        this.commandSuggestions = new ChatScreen.CommandSuggestions(this.chatField);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        this.minecraft.gui.getChat().resetScroll();
    }

    @Override
    public void tick() {
        this.chatField.tick();
    }

    @Override
    protected void keyPressed(char c, int i) {
        this.commandSuggestions.keyPressed();
        if (i == 15) {
            this.commandSuggestions.useSuggestion();
        } else {
            this.commandSuggestions.invalidate();
        }

        if (i == 1) {
            this.minecraft.openScreen(null);
        } else if (i == 28 || i == 156) {
            String string = this.chatField.getText().trim();
            if (!string.isEmpty()) {
                this.sendChatMessage(string);
            }

            this.minecraft.openScreen(null);
        } else if (i == 200) {
            this.goThroughHistory(-1);
        } else if (i == 208) {
            this.goThroughHistory(1);
        } else if (i == 201) {
            this.minecraft.gui.getChat().scroll(this.minecraft.gui.getChat().getVisibleLineCount() - 1);
        } else if (i == 209) {
            this.minecraft.gui.getChat().scroll(-this.minecraft.gui.getChat().getVisibleLineCount() + 1);
        } else {
            this.chatField.keyPressed(c, i);
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        int i = Mouse.getEventDWheel();
        if (i != 0) {
            if (i > 1) {
                i = 1;
            }

            if (i < -1) {
                i = -1;
            }

            if (!isShiftDown()) {
                i *= 7;
            }

            this.minecraft.gui.getChat().scroll(i);
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        if (k == 0) {
            Text text = this.minecraft.gui.getChat().getMessageAt(Mouse.getX(), Mouse.getY());
            if (text != null && this.handleClickEvent(text)) {
                return;
            }
        }

        this.chatField.mouseClicked(i, j, k);
        super.mouseClicked(i, j, k);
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
        this.chatField.render();
        Text text = this.minecraft.gui.getChat().getMessageAt(Mouse.getX(), Mouse.getY());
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

