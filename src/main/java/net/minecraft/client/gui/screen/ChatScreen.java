package net.minecraft.client.gui.screen;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ChatMessageUri;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.packet.CommandSuggestionsPacket;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen {
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    private boolean reset;
    private boolean completed;
    private int currentMessageId;
    private List messageHistory = new ArrayList();
    private URI uri;
    protected TextFieldWidget chatField;
    private String initialChatText = "";

    public ChatScreen() {
    }

    public ChatScreen(String var1) {
        this.initialChatText = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.messageHistorySize = this.minecraft.gui.getChat().getRecentMessages().size();
        this.chatField = new TextFieldWidget(this.textRenderer, 4, this.height - 12, this.width - 4, 12);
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
    protected void keyPressed(char var1, int var2) {
        this.completed = false;
        if (var2 == 15) {
            this.reset();
        } else {
            this.reset = false;
        }

        if (var2 == 1) {
            this.minecraft.openScreen(null);
        } else if (var2 == 28 || var2 == 156) {
            String var3 = this.chatField.getText().trim();
            if (var3.length() > 0) {
                this.minecraft.gui.getChat().addRecentMessage(var3);
                if (!this.minecraft.isIllegalChatMessage(var3)) {
                    this.minecraft.player.sendChat(var3);
                }
            }

            this.minecraft.openScreen(null);
        } else if (var2 == 200) {
            this.goThroughHistory(-1);
        } else if (var2 == 208) {
            this.goThroughHistory(1);
        } else if (var2 == 201) {
            this.minecraft.gui.getChat().scroll(this.minecraft.gui.getChat().getVisibleLineCount() - 1);
        } else if (var2 == 209) {
            this.minecraft.gui.getChat().scroll(-this.minecraft.gui.getChat().getVisibleLineCount() + 1);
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

            if (!isShiftDown()) {
                var1 *= 7;
            }

            this.minecraft.gui.getChat().scroll(var1);
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0 && this.minecraft.options.chatLinks) {
            ChatMessageUri var4 = this.minecraft.gui.getChat().getUriAt(Mouse.getX(), Mouse.getY());
            if (var4 != null) {
                URI var5 = var4.getUri();
                if (var5 != null) {
                    if (this.minecraft.options.chatLinksPrompt) {
                        this.uri = var5;
                        this.minecraft.openScreen(new ConfirmChatLinkScreen(this, var4.getRawUri(), 0, false));
                    } else {
                        this.openLink(var5);
                    }

                    return;
                }
            }
        }

        this.chatField.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 0) {
            if (var1) {
                this.openLink(this.uri);
            }

            this.uri = null;
            this.minecraft.openScreen(this);
        }
    }

    private void openLink(URI var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, var1);
        } catch (Throwable var4) {
            var4.printStackTrace();
        }
    }

    public void reset() {
        if (this.reset) {
            this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
            if (this.currentMessageId >= this.messageHistory.size()) {
                this.currentMessageId = 0;
            }
        } else {
            int var1 = this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false);
            this.messageHistory.clear();
            this.currentMessageId = 0;
            String var2 = this.chatField.getText().substring(var1).toLowerCase();
            String var3 = this.chatField.getText().substring(0, this.chatField.getCursor());
            this.goThroughHistory(var3, var2);
            if (this.messageHistory.isEmpty()) {
                return;
            }

            this.reset = true;
            this.chatField.eraseCharacters(var1 - this.chatField.getCursor());
        }

        if (this.messageHistory.size() > 1) {
            StringBuilder var4 = new StringBuilder();

            for (String var6 : this.messageHistory) {
                if (var4.length() > 0) {
                    var4.append(", ");
                }

                var4.append(var6);
            }

            this.minecraft.gui.getChat().addMessage(var4.toString(), 1);
        }

        this.chatField.write((String)this.messageHistory.get(this.currentMessageId++));
    }

    private void goThroughHistory(String var1, String var2) {
        if (var1.length() >= 1) {
            this.minecraft.player.networkHandler.sendPacket(new CommandSuggestionsPacket(var1));
            this.completed = true;
        }
    }

    public void goThroughHistory(int var1) {
        int var2 = this.messageHistorySize + var1;
        int var3 = this.minecraft.gui.getChat().getRecentMessages().size();
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 > var3) {
            var2 = var3;
        }

        if (var2 != this.messageHistorySize) {
            if (var2 == var3) {
                this.messageHistorySize = var3;
                this.chatField.setText(this.lastChatMessage);
            } else {
                if (this.messageHistorySize == var3) {
                    this.lastChatMessage = this.chatField.getText();
                }

                this.chatField.setText((String)this.minecraft.gui.getChat().getRecentMessages().get(var2));
                this.messageHistorySize = var2;
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        fill(2, this.height - 14, this.width - 2, this.height - 2, Integer.MIN_VALUE);
        this.chatField.render();
        super.render(var1, var2, var3);
    }

    public void setMessageHistory(String[] var1) {
        if (this.completed) {
            this.reset = false;
            this.messageHistory.clear();

            for (String var5 : var1) {
                if (var5.length() > 0) {
                    this.messageHistory.add(var5);
                }
            }

            if (this.messageHistory.size() > 0) {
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

