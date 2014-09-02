package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private String originalChatText = "";
    private int messageHistorySize = -1;
    private boolean foundNames;
    private boolean waiting;
    private int currentSelection;
    private List suggestions = Lists.newArrayList();
    protected TextFieldWidget chatField;
    private String lastChatFieldText = "";

    public ChatScreen() {
    }

    public ChatScreen(String var1) {
        this.lastChatFieldText = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.messageHistorySize = this.client.inGameHud.getChatHud().getMessageHistory().size();
        this.chatField = new TextFieldWidget(0, this.textRenderer, 4, this.height - 12, this.width - 4, 12);
        this.chatField.setMaxLength(100);
        this.chatField.setHasBorder(false);
        this.chatField.setFocused(true);
        this.chatField.setText(this.lastChatFieldText);
        this.chatField.setFocusUnlocked(false);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        this.client.inGameHud.getChatHud().resetScroll();
    }

    @Override
    public void tick() {
        this.chatField.tick();
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.waiting = false;
        if (var2 == 15) {
            this.showSuggestion();
        } else {
            this.foundNames = false;
        }

        if (var2 == 1) {
            this.client.setScreen(null);
        } else if (var2 == 28 || var2 == 156) {
            String var3 = this.chatField.getText().trim();
            if (var3.length() > 0) {
                this.sendMessage(var3);
            }

            this.client.setScreen(null);
        } else if (var2 == 200) {
            this.setChatFromHistory(-1);
        } else if (var2 == 208) {
            this.setChatFromHistory(1);
        } else if (var2 == 201) {
            this.client.inGameHud.getChatHud().scroll(this.client.inGameHud.getChatHud().getVisibleLineCount() - 1);
        } else if (var2 == 209) {
            this.client.inGameHud.getChatHud().scroll(-this.client.inGameHud.getChatHud().getVisibleLineCount() + 1);
        } else {
            this.chatField.keyPressed(var1, var2);
        }
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0) {
            if (var1 > 1) {
                var1 = 1;
            }

            if (var1 < -1) {
                var1 = -1;
            }

            if (!hasShiftDown()) {
                var1 *= 7;
            }

            this.client.inGameHud.getChatHud().scroll(var1);
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            Text var4 = this.client.inGameHud.getChatHud().getTextAt(Mouse.getX(), Mouse.getY());
            if (this.handleTextClick(var4)) {
                return;
            }
        }

        this.chatField.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void insertText(String var1, boolean var2) {
        if (var2) {
            this.chatField.setText(var1);
        } else {
            this.chatField.write(var1);
        }
    }

    public void showSuggestion() {
        if (this.foundNames) {
            this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
            if (this.currentSelection >= this.suggestions.size()) {
                this.currentSelection = 0;
            }
        } else {
            int var1 = this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false);
            this.suggestions.clear();
            this.currentSelection = 0;
            String var2 = this.chatField.getText().substring(var1).toLowerCase();
            String var3 = this.chatField.getText().substring(0, this.chatField.getCursor());
            this.requestAutocomplete(var3, var2);
            if (this.suggestions.isEmpty()) {
                return;
            }

            this.foundNames = true;
            this.chatField.eraseCharacters(var1 - this.chatField.getCursor());
        }

        if (this.suggestions.size() > 1) {
            StringBuilder var4 = new StringBuilder();

            for (String var6 : this.suggestions) {
                if (var4.length() > 0) {
                    var4.append(", ");
                }

                var4.append(var6);
            }

            this.client.inGameHud.getChatHud().addMessage(new LiteralText(var4.toString()), 1);
        }

        this.chatField.write((String)this.suggestions.get(this.currentSelection++));
    }

    private void requestAutocomplete(String var1, String var2) {
        if (var1.length() >= 1) {
            BlockPos var3 = null;
            if (this.client.result != null && this.client.result.hitResult == HitResultType.BLOCK) {
                var3 = this.client.result.getBlockPos();
            }

            this.client.player.networkHandler.sendPacket(new RequestCommandCompletionsC2SPacket(var1, var3));
            this.waiting = true;
        }
    }

    public void setChatFromHistory(int var1) {
        int var2 = this.messageHistorySize + var1;
        int var3 = this.client.inGameHud.getChatHud().getMessageHistory().size();
        var2 = MathHelper.clamp(var2, 0, var3);
        if (var2 != this.messageHistorySize) {
            if (var2 == var3) {
                this.messageHistorySize = var3;
                this.chatField.setText(this.originalChatText);
            } else {
                if (this.messageHistorySize == var3) {
                    this.originalChatText = this.chatField.getText();
                }

                this.chatField.setText((String)this.client.inGameHud.getChatHud().getMessageHistory().get(var2));
                this.messageHistorySize = var2;
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        fill(2, this.height - 14, this.width - 2, this.height - 2, Integer.MIN_VALUE);
        this.chatField.render();
        Text var4 = this.client.inGameHud.getChatHud().getTextAt(Mouse.getX(), Mouse.getY());
        if (var4 != null && var4.getStyle().getHoverEvent() != null) {
            this.renderTextHoverEffect(var4, var1, var2);
        }

        super.render(var1, var2, var3);
    }

    public void setSuggestions(String[] var1) {
        if (this.waiting) {
            this.foundNames = false;
            this.suggestions.clear();

            for (String var5 : var1) {
                if (var5.length() > 0) {
                    this.suggestions.add(var5);
                }
            }

            String var6 = this.chatField.getText().substring(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false));
            String var7 = StringUtils.getCommonPrefix(var1);
            if (var7.length() > 0 && !var6.equalsIgnoreCase(var7)) {
                this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
                this.chatField.write(var7);
            } else if (this.suggestions.size() > 0) {
                this.foundNames = true;
                this.showSuggestion();
            }
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}

