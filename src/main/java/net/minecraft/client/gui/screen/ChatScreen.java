package net.minecraft.client.gui.screen;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final Set field_7750 = Sets.newHashSet("http", "https");
    private static final Logger LOGGER = LogManager.getLogger();
    private String originalChatText = "";
    private int messageHistorySize = -1;
    private boolean foundNames;
    private boolean waiting;
    private int currentSelection;
    private List suggestions = new ArrayList();
    private URI field_1073;
    protected TextFieldWidget chatField;
    private String lastChatFieldText = "";

    public ChatScreen() {
    }

    public ChatScreen(String var1) {
        this.lastChatFieldText = var1;
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.messageHistorySize = this.field_22534.inGameHud.getChatHud().getMessageHistory().size();
        this.chatField = new TextFieldWidget(this.field_22540, 4, this.field_22536 - 12, this.field_22535 - 4, 12);
        this.chatField.setMaxLength(100);
        this.chatField.setHasBorder(false);
        this.chatField.setFocused(true);
        this.chatField.setText(this.lastChatFieldText);
        this.chatField.setFocusUnlocked(false);
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
        this.field_22534.inGameHud.getChatHud().resetScroll();
    }

    @Override
    public void method_21936() {
        this.chatField.tick();
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.waiting = false;
        if (var2 == 15) {
            this.showSuggestion();
        } else {
            this.foundNames = false;
        }

        if (var2 == 1) {
            this.field_22534.setScreen(null);
        } else if (var2 == 28 || var2 == 156) {
            String var3 = this.chatField.getText().trim();
            if (var3.length() > 0) {
                this.method_6738(var3);
            }

            this.field_22534.setScreen(null);
        } else if (var2 == 200) {
            this.setChatFromHistory(-1);
        } else if (var2 == 208) {
            this.setChatFromHistory(1);
        } else if (var2 == 201) {
            this.field_22534.inGameHud.getChatHud().scroll(this.field_22534.inGameHud.getChatHud().getVisibleLineCount() - 1);
        } else if (var2 == 209) {
            this.field_22534.inGameHud.getChatHud().scroll(-this.field_22534.inGameHud.getChatHud().getVisibleLineCount() + 1);
        } else {
            this.chatField.keyPressed(var1, var2);
        }
    }

    public void method_6738(String var1) {
        this.field_22534.inGameHud.getChatHud().addToMessageHistory(var1);
        this.field_22534.field_3805.method_1262(var1);
    }

    @Override
    public void method_21938() {
        super.method_21938();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0) {
            if (var1 > 1) {
                var1 = 1;
            }

            if (var1 < -1) {
                var1 = -1;
            }

            if (!method_21945()) {
                var1 *= 7;
            }

            this.field_22534.inGameHud.getChatHud().scroll(var1);
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        if (var3 == 0 && this.field_22534.options.chatLink) {
            Text var4 = this.field_22534.inGameHud.getChatHud().getTextAt(Mouse.getX(), Mouse.getY());
            if (var4 != null) {
                ClickEvent var5 = var4.getStyle().getClickEvent();
                if (var5 != null) {
                    if (method_21945()) {
                        this.chatField.write(var4.computeValue());
                    } else if (var5.getAction() == ClickEventAction.OPEN_URL) {
                        try {
                            URI var6 = new URI(var5.getValue());
                            if (!field_7750.contains(var6.getScheme().toLowerCase())) {
                                throw new URISyntaxException(var5.getValue(), "Unsupported protocol: " + var6.getScheme().toLowerCase());
                            }

                            if (this.field_22534.options.chatLinkPrompt) {
                                this.field_1073 = var6;
                                this.field_22534.setScreen(new ConfirmChatLinkScreen(this, var5.getValue(), 0, false));
                            } else {
                                this.method_6739(var6);
                            }
                        } catch (URISyntaxException var7) {
                            LOGGER.error("Can't open url for " + var5, var7);
                        }
                    } else if (var5.getAction() == ClickEventAction.OPEN_FILE) {
                        URI var8 = new File(var5.getValue()).toURI();
                        this.method_6739(var8);
                    } else if (var5.getAction() == ClickEventAction.SUGGEST_COMMAND) {
                        this.chatField.setText(var5.getValue());
                    } else if (var5.getAction() == ClickEventAction.RUN_COMMAND) {
                        this.method_6738(var5.getValue());
                    } else if (var5.getAction() == ClickEventAction.TWITCH_USER_INFO) {
                        ChatUserInfo var9 = this.field_22534.getTwitchStreamProvider().getUserInfo(var5.getValue());
                        if (var9 != null) {
                            this.field_22534.setScreen(new StreamUtilitiesScreen(this.field_22534.getTwitchStreamProvider(), var9));
                        } else {
                            LOGGER.error("Tried to handle twitch user but couldn't find them!");
                        }
                    } else {
                        LOGGER.error("Don't know how to handle " + var5);
                    }

                    return;
                }
            }
        }

        this.chatField.mouseClicked(var1, var2, var3);
        super.method_21926(var1, var2, var3);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 0) {
            if (var1) {
                this.method_6739(this.field_1073);
            }

            this.field_1073 = null;
            this.field_22534.setScreen(this);
        }
    }

    private void method_6739(URI var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, var1);
        } catch (Throwable var4) {
            LOGGER.error("Couldn't open link", var4);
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

            this.field_22534.inGameHud.getChatHud().addMessage(new LiteralText(var4.toString()), 1);
        }

        this.chatField.write((String)this.suggestions.get(this.currentSelection++));
    }

    private void requestAutocomplete(String var1, String var2) {
        if (var1.length() >= 1) {
            this.field_22534.field_3805.field_1667.sendPacket(new RequestCommandCompletionsC2SPacket(var1));
            this.waiting = true;
        }
    }

    public void setChatFromHistory(int var1) {
        int var2 = this.messageHistorySize + var1;
        int var3 = this.field_22534.inGameHud.getChatHud().getMessageHistory().size();
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 > var3) {
            var2 = var3;
        }

        if (var2 != this.messageHistorySize) {
            if (var2 == var3) {
                this.messageHistorySize = var3;
                this.chatField.setText(this.originalChatText);
            } else {
                if (this.messageHistorySize == var3) {
                    this.originalChatText = this.chatField.getText();
                }

                this.chatField.setText((String)this.field_22534.inGameHud.getChatHud().getMessageHistory().get(var2));
                this.messageHistorySize = var2;
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        method_21878(2, this.field_22536 - 14, this.field_22535 - 2, this.field_22536 - 2, Integer.MIN_VALUE);
        this.chatField.render();
        Text var4 = this.field_22534.inGameHud.getChatHud().getTextAt(Mouse.getX(), Mouse.getY());
        if (var4 != null && var4.getStyle().getHoverEvent() != null) {
            HoverEvent var5 = var4.getStyle().getHoverEvent();
            if (var5.getAction() == HoverEventAction.SHOW_ITEM) {
                ItemStack var6 = null;

                try {
                    NbtElement var7 = StringNbtReader.method_7377(var5.getValue().asUnformattedString());
                    if (var7 != null && var7 instanceof NbtCompound) {
                        var6 = ItemStack.fromNbt((NbtCompound)var7);
                    }
                } catch (NbtException var11) {
                }

                if (var6 != null) {
                    this.method_21928(var6, var1, var2);
                } else {
                    this.method_21931(Formatting.RED + "Invalid Item!", var1, var2);
                }
            } else if (var5.getAction() == HoverEventAction.SHOW_TEXT) {
                this.method_21932(Splitter.on("\n").splitToList(var5.getValue().asFormattedString()), var1, var2);
            } else if (var5.getAction() == HoverEventAction.SHOW_ACHIEVEMENT) {
                Stat var12 = Stats.getAStat(var5.getValue().asUnformattedString());
                if (var12 != null) {
                    Text var13 = var12.getText();
                    TranslatableText var8 = new TranslatableText("stats.tooltip.type." + (var12.isAchievement() ? "achievement" : "statistic"));
                    var8.getStyle().setItalic(true);
                    String var9 = var12 instanceof Achievement ? ((Achievement)var12).getDescription() : null;
                    ArrayList var10 = Lists.newArrayList(var13.asFormattedString(), var8.asFormattedString());
                    if (var9 != null) {
                        var10.addAll(this.field_22540.wrapLines(var9, 150));
                    }

                    this.method_21932(var10, var1, var2);
                } else {
                    this.method_21931(Formatting.RED + "Invalid statistic/achievement!", var1, var2);
                }
            }

            GL11.glDisable(2896);
        }

        super.method_21925(var1, var2, var3);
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
    public boolean method_21940() {
        return false;
    }
}

