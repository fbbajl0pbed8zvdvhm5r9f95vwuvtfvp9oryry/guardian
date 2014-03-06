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
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.Entities;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public class ChatScreen extends Screen implements ConfirmationListener {
    private static final Set WEB_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final Logger LOGGER = LogManager.getLogger();
    private String lastChatMessage = "";
    private int messageHistorySize = -1;
    private boolean reset;
    private boolean completed;
    private int currentMessageId;
    private List messageHistory = Lists.newArrayList();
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
                this.sendMessage(var3);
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

    public void sendMessage(String var1) {
        this.sendMessage(var1, true);
    }

    public void sendMessage(String var1, boolean var2) {
        if (var2) {
            this.minecraft.gui.getChat().addRecentMessage(var1);
        }

        this.minecraft.player.sendChat(var1);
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
            Text var4 = this.minecraft.gui.getChat().getMessageAt(Mouse.getX(), Mouse.getY());
            if (var4 != null) {
                ClickEvent var5 = var4.getStyle().getClickEvent();
                if (isShiftDown()) {
                    if (var4.getStyle().getInsertion() != null) {
                        this.chatField.write(var4.getStyle().getInsertion());
                    }
                } else if (var5 != null) {
                    if (var5.getAction() == ClickEvent__Action.OPEN_URL) {
                        try {
                            URI var6 = new URI(var5.getValue());
                            if (!WEB_PROTOCOLS.contains(var6.getScheme().toLowerCase())) {
                                throw new URISyntaxException(var5.getValue(), "Unsupported protocol: " + var6.getScheme().toLowerCase());
                            }

                            if (this.minecraft.options.chatLinksPrompt) {
                                this.uri = var6;
                                this.minecraft.openScreen(new ConfirmChatLinkScreen(this, var5.getValue(), 0, false));
                            } else {
                                this.openLink(var6);
                            }
                        } catch (URISyntaxException var7) {
                            LOGGER.error("Can't open url for " + var5, var7);
                        }
                    } else if (var5.getAction() == ClickEvent__Action.OPEN_FILE) {
                        URI var8 = new File(var5.getValue()).toURI();
                        this.openLink(var8);
                    } else if (var5.getAction() == ClickEvent__Action.SUGGEST_COMMAND) {
                        this.chatField.setText(var5.getValue());
                    } else if (var5.getAction() == ClickEvent__Action.RUN_COMMAND) {
                        this.sendMessage(var5.getValue(), false);
                    } else if (var5.getAction() == ClickEvent__Action.TWITCH_USER_INFO) {
                        ChatUserInfo var9 = this.minecraft.getTwitchStream().m_98822256(var5.getValue());
                        if (var9 != null) {
                            this.minecraft.openScreen(new TwitchUserInfoScreen(this.minecraft.getTwitchStream(), var9));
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
            LOGGER.error("Couldn't open link", var4);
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

            this.minecraft.gui.getChat().addMessage(new LiteralText(var4.toString()), 1);
        }

        this.chatField.write((String)this.messageHistory.get(this.currentMessageId++));
    }

    private void goThroughHistory(String var1, String var2) {
        if (var1.length() >= 1) {
            this.minecraft.player.networkHandler.sendPacket(new CommandSuggestionsC2SPacket(var1));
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
        Text var4 = this.minecraft.gui.getChat().getMessageAt(Mouse.getX(), Mouse.getY());
        if (var4 != null && var4.getStyle().getHoverEvent() != null) {
            HoverEvent var5 = var4.getStyle().getHoverEvent();
            if (var5.getAction() == HoverEvent__Action.SHOW_ITEM) {
                ItemStack var14 = null;

                try {
                    NbtElement var16 = SnbtParser.parse(var5.getValue().getString());
                    if (var16 != null && var16 instanceof NbtCompound) {
                        var14 = ItemStack.fromNbt((NbtCompound)var16);
                    }
                } catch (NbtException var11) {
                }

                if (var14 != null) {
                    this.renderTooltip(var14, var1, var2);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid Item!", var1, var2);
                }
            } else if (var5.getAction() == HoverEvent__Action.SHOW_ENTITY) {
                if (this.minecraft.options.advancedItemTooltips) {
                    try {
                        NbtElement var13 = SnbtParser.parse(var5.getValue().getString());
                        if (var13 != null && var13 instanceof NbtCompound) {
                            ArrayList var15 = Lists.newArrayList();
                            NbtCompound var17 = (NbtCompound)var13;
                            var15.add(var17.getString("name"));
                            if (var17.contains("type", 8)) {
                                String var18 = var17.getString("type");
                                var15.add("Type: " + var18 + " (" + Entities.getId(var18) + ")");
                            }

                            var15.add(var17.getString("id"));
                            this.renderTooltip(var15, var1, var2);
                        } else {
                            this.renderTooltip(Formatting.RED + "Invalid Entity!", var1, var2);
                        }
                    } catch (NbtException var12) {
                        this.renderTooltip(Formatting.RED + "Invalid Entity!", var1, var2);
                    }
                }
            } else if (var5.getAction() == HoverEvent__Action.SHOW_TEXT) {
                this.renderTooltip(Splitter.on("\n").splitToList(var5.getValue().getFormattedString()), var1, var2);
            } else if (var5.getAction() == HoverEvent__Action.SHOW_ACHIEVEMENT) {
                Stat var6 = Stats.byKey(var5.getValue().getString());
                if (var6 != null) {
                    Text var7 = var6.getDecoratedName();
                    TranslatableText var8 = new TranslatableText("stats.tooltip.type." + (var6.isAchievement() ? "achievement" : "statistic"));
                    var8.getStyle().setItalic(true);
                    String var9 = var6 instanceof AchievementStat ? ((AchievementStat)var6).getDescription() : null;
                    ArrayList var10 = Lists.newArrayList(var7.getFormattedString(), var8.getFormattedString());
                    if (var9 != null) {
                        var10.addAll(this.textRenderer.split(var9, 150));
                    }

                    this.renderTooltip(var10, var1, var2);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid statistic/achievement!", var1, var2);
                }
            }

            GL11.glDisable(2896);
        }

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

            String var6 = this.chatField.getText().substring(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false));
            String var7 = StringUtils.getCommonPrefix(var1);
            if (var7.length() > 0 && !var6.equalsIgnoreCase(var7)) {
                this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
                this.chatField.write(var7);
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

