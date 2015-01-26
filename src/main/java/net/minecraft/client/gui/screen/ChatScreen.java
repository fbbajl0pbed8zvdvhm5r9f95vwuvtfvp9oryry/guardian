package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    private boolean reset;
    private boolean completed;
    private int currentMessageId;
    private List<String> messageHistory = Lists.newArrayList();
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
        this.completed = false;
        if (i == 15) {
            this.reset();
        } else {
            this.reset = false;
        }

        if (i == 1) {
            this.minecraft.openScreen(null);
        } else if (i == 28 || i == 156) {
            String string = this.chatField.getText().trim();
            if (string.length() > 0) {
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
            if (this.handleClickEvent(text)) {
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

    public void reset() {
        if (this.reset) {
            this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
            if (this.currentMessageId >= this.messageHistory.size()) {
                this.currentMessageId = 0;
            }
        } else {
            int i = this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false);
            this.messageHistory.clear();
            this.currentMessageId = 0;
            String string = this.chatField.getText().substring(i).toLowerCase();
            String string2 = this.chatField.getText().substring(0, this.chatField.getCursor());
            this.goThroughHistory(string2, string);
            if (this.messageHistory.isEmpty()) {
                return;
            }

            this.reset = true;
            this.chatField.eraseCharacters(i - this.chatField.getCursor());
        }

        if (this.messageHistory.size() > 1) {
            StringBuilder stringBuilder = new StringBuilder();

            for (String string3 : this.messageHistory) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }

                stringBuilder.append(string3);
            }

            this.minecraft.gui.getChat().addMessage(new LiteralText(stringBuilder.toString()), 1);
        }

        this.chatField.write(this.messageHistory.get(this.currentMessageId++));
    }

    private void goThroughHistory(String string, String string2) {
        if (string.length() >= 1) {
            BlockPos blockPos = null;
            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult.Type.BLOCK) {
                blockPos = this.minecraft.crosshairTarget.getPos();
            }

            this.minecraft.player.networkHandler.sendPacket(new CommandSuggestionsC2SPacket(string, blockPos));
            this.completed = true;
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

    public void setMessageHistory(String[] strings) {
        if (this.completed) {
            this.reset = false;
            this.messageHistory.clear();

            for (String string : strings) {
                if (string.length() > 0) {
                    this.messageHistory.add(string);
                }
            }

            String string2 = this.chatField.getText().substring(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false));
            String string3 = StringUtils.getCommonPrefix(strings);
            if (string3.length() > 0 && !string2.equalsIgnoreCase(string3)) {
                this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
                this.chatField.write(string3);
            } else if (this.messageHistory.size() > 0) {
                this.reset = true;
                this.reset();
            }
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}

