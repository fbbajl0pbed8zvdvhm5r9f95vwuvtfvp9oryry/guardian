package net.minecraft.client.gui.screen.ingame;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.GlStateManager;
import io.netty.buffer.Unpooled;
import java.io.Serializable;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.client.class_411;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Texts;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.SharedConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TEXTURE = new Identifier("textures/gui/book.png");
    private final PlayerEntity reader;
    private final ItemStack item;
    private final boolean writeable;
    private boolean dirty;
    private boolean signing;
    private int tickCounter;
    private int pageWidth = 192;
    private int pageHeight = 192;
    private int totalPages = 1;
    private int currentPage;
    private NbtList pages;
    private String title = "";
    private List bookText;
    private int lastClickIndex = -1;
    private class_411 field_1364;
    private class_411 field_1365;
    private ButtonWidget doneButton;
    private ButtonWidget signButton;
    private ButtonWidget finalizeButton;
    private ButtonWidget cancelButton;

    public BookEditScreen(PlayerEntity var1, ItemStack var2, boolean var3) {
        this.reader = var1;
        this.item = var2;
        this.writeable = var3;
        if (var2.hasNbt()) {
            NbtCompound var4 = var2.getNbt();
            this.pages = var4.getList("pages", 8);
            if (this.pages != null) {
                this.pages = (NbtList)this.pages.copy();
                this.totalPages = this.pages.size();
                if (this.totalPages < 1) {
                    this.totalPages = 1;
                }
            }
        }

        if (this.pages == null && var3) {
            this.pages = new NbtList();
            this.pages.add(new NbtString(""));
            this.totalPages = 1;
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.tickCounter++;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        if (this.writeable) {
            this.buttons.add(this.signButton = new ButtonWidget(3, this.width / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.translate("book.signButton")));
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.translate("gui.done")));
            this.buttons
                .add(this.finalizeButton = new ButtonWidget(5, this.width / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.translate("book.finalizeButton")));
            this.buttons.add(this.cancelButton = new ButtonWidget(4, this.width / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.translate("gui.cancel")));
        } else {
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, 4 + this.pageHeight, 200, 20, I18n.translate("gui.done")));
        }

        int var1 = (this.width - this.pageWidth) / 2;
        byte var2 = 2;
        this.buttons.add(this.field_1364 = new class_411(1, var1 + 120, var2 + 154, true));
        this.buttons.add(this.field_1365 = new class_411(2, var1 + 38, var2 + 154, false));
        this.updateButtons();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    private void updateButtons() {
        this.field_1364.visible = !this.signing && (this.currentPage < this.totalPages - 1 || this.writeable);
        this.field_1365.visible = !this.signing && this.currentPage > 0;
        this.doneButton.visible = !this.writeable || !this.signing;
        if (this.writeable) {
            this.signButton.visible = !this.signing;
            this.cancelButton.visible = this.signing;
            this.finalizeButton.visible = this.signing;
            this.finalizeButton.active = this.title.trim().length() > 0;
        }
    }

    private void finalizeBook(boolean var1) {
        if (this.writeable && this.dirty) {
            if (this.pages != null) {
                while (this.pages.size() > 1) {
                    String var2 = this.pages.getString(this.pages.size() - 1);
                    if (var2.length() != 0) {
                        break;
                    }

                    this.pages.remove(this.pages.size() - 1);
                }

                if (this.item.hasNbt()) {
                    NbtCompound var6 = this.item.getNbt();
                    var6.put("pages", this.pages);
                } else {
                    this.item.putSubNbt("pages", this.pages);
                }

                String var7 = "MC|BEdit";
                if (var1) {
                    var7 = "MC|BSign";
                    this.item.putSubNbt("author", new NbtString(this.reader.getTranslationKey()));
                    this.item.putSubNbt("title", new NbtString(this.title.trim()));

                    for (int var3 = 0; var3 < this.pages.size(); var3++) {
                        String var4 = this.pages.getString(var3);
                        LiteralText var5 = new LiteralText(var4);
                        var4 = class_1983.method_7476(var5);
                        this.pages.set(var3, new NbtString(var4));
                    }

                    this.item.setItem(Items.WRITTEN_BOOK);
                }

                PacketByteBuf var8 = new PacketByteBuf(Unpooled.buffer());
                var8.writeItemStack(this.item);
                this.client.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var7, var8));
            }
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.client.setScreen(null);
                this.finalizeBook(false);
            } else if (var1.id == 3 && this.writeable) {
                this.signing = true;
            } else if (var1.id == 1) {
                if (this.currentPage < this.totalPages - 1) {
                    this.currentPage++;
                } else if (this.writeable) {
                    this.appendNewPage();
                    if (this.currentPage < this.totalPages - 1) {
                        this.currentPage++;
                    }
                }
            } else if (var1.id == 2) {
                if (this.currentPage > 0) {
                    this.currentPage--;
                }
            } else if (var1.id == 5 && this.signing) {
                this.finalizeBook(true);
                this.client.setScreen(null);
            } else if (var1.id == 4 && this.signing) {
                this.signing = false;
            }

            this.updateButtons();
        }
    }

    private void appendNewPage() {
        if (this.pages != null && this.pages.size() < 50) {
            this.pages.add(new NbtString(""));
            this.totalPages++;
            this.dirty = true;
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        super.keyPressed(var1, var2);
        if (this.writeable) {
            if (this.signing) {
                this.keyPressedSignMode(var1, var2);
            } else {
                this.keyPressedEditMode(var1, var2);
            }
        }
    }

    private void keyPressedEditMode(char var1, int var2) {
        if (Screen.isPaste(var2)) {
            this.writeText(Screen.getClipboard());
        } else {
            switch (var2) {
                case 14:
                    String var3 = this.getCurrentPageContent();
                    if (var3.length() > 0) {
                        this.setPageContent(var3.substring(0, var3.length() - 1));
                    }

                    return;
                case 28:
                case 156:
                    this.writeText("\n");
                    return;
                default:
                    if (SharedConstants.isValidChar(var1)) {
                        this.writeText(Character.toString(var1));
                    }
            }
        }
    }

    private void keyPressedSignMode(char var1, int var2) {
        switch (var2) {
            case 14:
                if (!this.title.isEmpty()) {
                    this.title = this.title.substring(0, this.title.length() - 1);
                    this.updateButtons();
                }

                return;
            case 28:
            case 156:
                if (!this.title.isEmpty()) {
                    this.finalizeBook(true);
                    this.client.setScreen(null);
                }

                return;
            default:
                if (this.title.length() < 16 && SharedConstants.isValidChar(var1)) {
                    this.title = this.title + Character.toString(var1);
                    this.updateButtons();
                    this.dirty = true;
                }
        }
    }

    private String getCurrentPageContent() {
        return this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size() ? this.pages.getString(this.currentPage) : "";
    }

    private void setPageContent(String var1) {
        if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
            this.pages.set(this.currentPage, new NbtString(var1));
            this.dirty = true;
        }
    }

    private void writeText(String var1) {
        String var2 = this.getCurrentPageContent();
        String var3 = var2 + var1;
        int var4 = this.textRenderer.getHeightSplit(var3 + "" + Formatting.BLACK + "_", 118);
        if (var4 <= 128 && var3.length() < 256) {
            this.setPageContent(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.pageWidth) / 2;
        byte var5 = 2;
        this.drawTexture(var4, var5, 0, 0, this.pageWidth, this.pageHeight);
        if (this.signing) {
            String var6 = this.title;
            if (this.writeable) {
                if (this.tickCounter / 6 % 2 == 0) {
                    var6 = var6 + "" + Formatting.BLACK + "_";
                } else {
                    var6 = var6 + "" + Formatting.GRAY + "_";
                }
            }

            String var7 = I18n.translate("book.editTitle");
            int var8 = this.textRenderer.getStringWidth(var7);
            this.textRenderer.draw(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
            int var9 = this.textRenderer.getStringWidth(var6);
            this.textRenderer.draw(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
            Serializable var10 = I18n.translate("book.byAuthor", this.reader.getTranslationKey());
            int var11 = this.textRenderer.getStringWidth(var10);
            this.textRenderer.draw(Formatting.DARK_GRAY + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = I18n.translate("book.finalizeWarning");
            this.textRenderer.drawTrimmed(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var14 = I18n.translate("book.pageIndicator", this.currentPage + 1, this.totalPages);
            String var15 = "";
            if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
                var15 = this.pages.getString(this.currentPage);
            }

            if (this.writeable) {
                if (this.textRenderer.isRightToLeft()) {
                    var15 = var15 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    var15 = var15 + "" + Formatting.BLACK + "_";
                } else {
                    var15 = var15 + "" + Formatting.GRAY + "_";
                }
            } else if (this.lastClickIndex != this.currentPage) {
                if (WrittenBookItem.isValid(this.item.getNbt())) {
                    try {
                        Text var16 = class_1983.method_7479(var15);
                        this.bookText = var16 != null ? Texts.wrapLines(var16, 116, this.textRenderer, true, true) : null;
                    } catch (JsonParseException var13) {
                        this.bookText = null;
                    }
                } else {
                    LiteralText var17 = new LiteralText(Formatting.DARK_RED.toString() + "* Invalid book tag *");
                    this.bookText = Lists.newArrayList(var17);
                }

                this.lastClickIndex = this.currentPage;
            }

            int var18 = this.textRenderer.getStringWidth(var14);
            this.textRenderer.draw(var14, var4 - var18 + this.pageWidth - 44, var5 + 16, 0);
            if (this.bookText == null) {
                this.textRenderer.drawTrimmed(var15, var4 + 36, var5 + 16 + 16, 116, 0);
            } else {
                int var19 = Math.min(128 / this.textRenderer.fontHeight, this.bookText.size());

                for (int var20 = 0; var20 < var19; var20++) {
                    Text var22 = (Text)this.bookText.get(var20);
                    this.textRenderer.draw(var22.asUnformattedString(), var4 + 36, var5 + 16 + 16 + var20 * this.textRenderer.fontHeight, 0);
                }

                Text var21 = this.getTextAt(var1, var2);
                if (var21 != null) {
                    this.renderTextHoverEffect(var21, var1, var2);
                }
            }
        }

        super.render(var1, var2, var3);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            Text var4 = this.getTextAt(var1, var2);
            if (this.handleTextClick(var4)) {
                return;
            }
        }

        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected boolean handleTextClick(Text var1) {
        ClickEvent var2 = var1 == null ? null : var1.getStyle().getClickEvent();
        if (var2 == null) {
            return false;
        }

        if (var2.getAction() == ClickEventAction.CHANGE_PAGE) {
            String var6 = var2.getValue();

            try {
                int var4 = Integer.parseInt(var6) - 1;
                if (var4 >= 0 && var4 < this.totalPages && var4 != this.currentPage) {
                    this.currentPage = var4;
                    this.updateButtons();
                    return true;
                }
            } catch (Throwable var5) {
            }

            return false;
        } else {
            boolean var3 = super.handleTextClick(var1);
            if (var3 && var2.getAction() == ClickEventAction.RUN_COMMAND) {
                this.client.setScreen(null);
            }

            return var3;
        }
    }

    public Text getTextAt(int var1, int var2) {
        if (this.bookText == null) {
            return null;
        }

        int var3 = var1 - (this.width - this.pageWidth) / 2 - 36;
        int var4 = var2 - 2 - 16 - 16;
        if (var3 >= 0 && var4 >= 0) {
            int var5 = Math.min(128 / this.textRenderer.fontHeight, this.bookText.size());
            if (var3 <= 116 && var4 < this.client.textRenderer.fontHeight * var5 + var5) {
                int var6 = var4 / this.client.textRenderer.fontHeight;
                if (var6 >= 0 && var6 < this.bookText.size()) {
                    Text var7 = (Text)this.bookText.get(var6);
                    int var8 = 0;

                    for (Text var10 : var7) {
                        if (var10 instanceof LiteralText) {
                            var8 += this.client.textRenderer.getStringWidth(((LiteralText)var10).getRawString());
                            if (var8 > var3) {
                                return var10;
                            }
                        }
                    }
                }

                return null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}

