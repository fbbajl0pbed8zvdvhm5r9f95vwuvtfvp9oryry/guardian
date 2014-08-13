package net.minecraft.client.gui.screen.inventory;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import io.netty.buffer.Unpooled;
import java.io.Serializable;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/book.png");
    private final PlayerEntity reader;
    private final ItemStack book;
    private final boolean unsigned;
    private boolean dirty;
    private boolean signing;
    private int tickCounter;
    private int widthOffset = 192;
    private int horizontalMargin = 192;
    private int verticalMargin = 1;
    private int currentPage;
    private NbtList pagesNbt;
    private String title = "";
    private List lines;
    private int loadedPage = -1;
    private BookEditScreen__BookButton nextPageButton;
    private BookEditScreen__BookButton previousPageButton;
    private ButtonWidget doneButton;
    private ButtonWidget signButton;
    private ButtonWidget finalizeButton;
    private ButtonWidget cancelButton;

    public BookEditScreen(PlayerEntity var1, ItemStack var2, boolean var3) {
        this.reader = var1;
        this.book = var2;
        this.unsigned = var3;
        if (var2.hasNbt()) {
            NbtCompound var4 = var2.getNbt();
            this.pagesNbt = var4.getList("pages", 8);
            if (this.pagesNbt != null) {
                this.pagesNbt = (NbtList)this.pagesNbt.copy();
                this.verticalMargin = this.pagesNbt.size();
                if (this.verticalMargin < 1) {
                    this.verticalMargin = 1;
                }
            }
        }

        if (this.pagesNbt == null && var3) {
            this.pagesNbt = new NbtList();
            this.pagesNbt.addElement(new NbtString(""));
            this.verticalMargin = 1;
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
        if (this.unsigned) {
            this.buttons.add(this.signButton = new ButtonWidget(3, this.width / 2 - 100, 4 + this.horizontalMargin, 98, 20, I18n.translate("book.signButton")));
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 + 2, 4 + this.horizontalMargin, 98, 20, I18n.translate("gui.done")));
            this.buttons
                .add(this.finalizeButton = new ButtonWidget(5, this.width / 2 - 100, 4 + this.horizontalMargin, 98, 20, I18n.translate("book.finalizeButton")));
            this.buttons.add(this.cancelButton = new ButtonWidget(4, this.width / 2 + 2, 4 + this.horizontalMargin, 98, 20, I18n.translate("gui.cancel")));
        } else {
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, 4 + this.horizontalMargin, 200, 20, I18n.translate("gui.done")));
        }

        int var1 = (this.width - this.widthOffset) / 2;
        byte var2 = 2;
        this.buttons.add(this.nextPageButton = new BookEditScreen__BookButton(1, var1 + 120, var2 + 154, true));
        this.buttons.add(this.previousPageButton = new BookEditScreen__BookButton(2, var1 + 38, var2 + 154, false));
        this.updateButtons();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    private void updateButtons() {
        this.nextPageButton.visible = !this.signing && (this.currentPage < this.verticalMargin - 1 || this.unsigned);
        this.previousPageButton.visible = !this.signing && this.currentPage > 0;
        this.doneButton.visible = !this.unsigned || !this.signing;
        if (this.unsigned) {
            this.signButton.visible = !this.signing;
            this.cancelButton.visible = this.signing;
            this.finalizeButton.visible = this.signing;
            this.finalizeButton.active = this.title.trim().length() > 0;
        }
    }

    private void finalizeBook(boolean var1) {
        if (this.unsigned && this.dirty) {
            if (this.pagesNbt != null) {
                while (this.pagesNbt.size() > 1) {
                    String var2 = this.pagesNbt.getString(this.pagesNbt.size() - 1);
                    if (var2.length() != 0) {
                        break;
                    }

                    this.pagesNbt.removeElement(this.pagesNbt.size() - 1);
                }

                if (this.book.hasNbt()) {
                    NbtCompound var6 = this.book.getNbt();
                    var6.put("pages", this.pagesNbt);
                } else {
                    this.book.addToNbt("pages", this.pagesNbt);
                }

                String var7 = "MC|BEdit";
                if (var1) {
                    var7 = "MC|BSign";
                    this.book.addToNbt("author", new NbtString(this.reader.getName()));
                    this.book.addToNbt("title", new NbtString(this.title.trim()));

                    for (int var3 = 0; var3 < this.pagesNbt.size(); var3++) {
                        String var4 = this.pagesNbt.getString(var3);
                        LiteralText var5 = new LiteralText(var4);
                        var4 = Text__Serializer.toJson(var5);
                        this.pagesNbt.setElement(var3, new NbtString(var4));
                    }

                    this.book.setItem(Items.WRITTEN_BOOK);
                }

                PacketByteBuf var8 = new PacketByteBuf(Unpooled.buffer());
                var8.writeItem(this.book);
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var7, var8));
            }
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.minecraft.openScreen(null);
                this.finalizeBook(false);
            } else if (var1.id == 3 && this.unsigned) {
                this.signing = true;
            } else if (var1.id == 1) {
                if (this.currentPage < this.verticalMargin - 1) {
                    this.currentPage++;
                } else if (this.unsigned) {
                    this.appendNewPage();
                    if (this.currentPage < this.verticalMargin - 1) {
                        this.currentPage++;
                    }
                }
            } else if (var1.id == 2) {
                if (this.currentPage > 0) {
                    this.currentPage--;
                }
            } else if (var1.id == 5 && this.signing) {
                this.finalizeBook(true);
                this.minecraft.openScreen(null);
            } else if (var1.id == 4 && this.signing) {
                this.signing = false;
            }

            this.updateButtons();
        }
    }

    private void appendNewPage() {
        if (this.pagesNbt != null && this.pagesNbt.size() < 50) {
            this.pagesNbt.addElement(new NbtString(""));
            this.verticalMargin++;
            this.dirty = true;
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        super.keyPressed(var1, var2);
        if (this.unsigned) {
            if (this.signing) {
                this.handleTitleKeyPresses(var1, var2);
            } else {
                this.handleBookKeyPresses(var1, var2);
            }
        }
    }

    private void handleBookKeyPresses(char var1, int var2) {
        switch (var1) {
            case '\u0016':
                this.handleClipboardPaste(Screen.getClipboard());
                return;
            default:
                switch (var2) {
                    case 14:
                        String var3 = this.getCurrentPageContent();
                        if (var3.length() > 0) {
                            this.setPageContent(var3.substring(0, var3.length() - 1));
                        }

                        return;
                    case 28:
                    case 156:
                        this.handleClipboardPaste("\n");
                        return;
                    default:
                        if (SharedConstants.isValidChatChar(var1)) {
                            this.handleClipboardPaste(Character.toString(var1));
                        }
                }
        }
    }

    private void handleTitleKeyPresses(char var1, int var2) {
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
                    this.minecraft.openScreen(null);
                }

                return;
            default:
                if (this.title.length() < 16 && SharedConstants.isValidChatChar(var1)) {
                    this.title = this.title + Character.toString(var1);
                    this.updateButtons();
                    this.dirty = true;
                }
        }
    }

    private String getCurrentPageContent() {
        return this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size() ? this.pagesNbt.getString(this.currentPage) : "";
    }

    private void setPageContent(String var1) {
        if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
            this.pagesNbt.setElement(this.currentPage, new NbtString(var1));
            this.dirty = true;
        }
    }

    private void handleClipboardPaste(String var1) {
        String var2 = this.getCurrentPageContent();
        String var3 = var2 + var1;
        int var4 = this.textRenderer.splitAndGetHeight(var3 + "" + Formatting.BLACK + "_", 118);
        if (var4 <= 128 && var3.length() < 256) {
            this.setPageContent(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        int var4 = (this.width - this.widthOffset) / 2;
        byte var5 = 2;
        this.drawTexture(var4, var5, 0, 0, this.widthOffset, this.horizontalMargin);
        if (this.signing) {
            String var6 = this.title;
            if (this.unsigned) {
                if (this.tickCounter / 6 % 2 == 0) {
                    var6 = var6 + "" + Formatting.BLACK + "_";
                } else {
                    var6 = var6 + "" + Formatting.GRAY + "_";
                }
            }

            String var7 = I18n.translate("book.editTitle");
            int var8 = this.textRenderer.getWidth(var7);
            this.textRenderer.draw(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
            int var9 = this.textRenderer.getWidth(var6);
            this.textRenderer.draw(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
            Serializable var10 = I18n.translate("book.byAuthor", this.reader.getName());
            int var11 = this.textRenderer.getWidth(var10);
            this.textRenderer.draw(Formatting.DARK_GRAY + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = I18n.translate("book.finalizeWarning");
            this.textRenderer.splitAndDraw(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var14 = I18n.translate("book.pageIndicator", this.currentPage + 1, this.verticalMargin);
            String var15 = "";
            if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
                var15 = this.pagesNbt.getString(this.currentPage);
            }

            if (this.unsigned) {
                if (this.textRenderer.isBidirectional()) {
                    var15 = var15 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    var15 = var15 + "" + Formatting.BLACK + "_";
                } else {
                    var15 = var15 + "" + Formatting.GRAY + "_";
                }
            } else if (this.loadedPage != this.currentPage) {
                if (WrittenBookItem.isValid(this.book.getNbt())) {
                    try {
                        Text var16 = Text__Serializer.fromJson(var15);
                        this.lines = var16 != null ? TextRenderUtils.wrapText(var16, 116, this.textRenderer, true, true) : null;
                    } catch (JsonParseException var13) {
                        this.lines = null;
                    }
                } else {
                    LiteralText var17 = new LiteralText(Formatting.DARK_RED.toString() + "* Invalid book tag *");
                    this.lines = Lists.newArrayList(var17);
                }

                this.loadedPage = this.currentPage;
            }

            int var18 = this.textRenderer.getWidth(var14);
            this.textRenderer.draw(var14, var4 - var18 + this.widthOffset - 44, var5 + 16, 0);
            if (this.lines == null) {
                this.textRenderer.splitAndDraw(var15, var4 + 36, var5 + 16 + 16, 116, 0);
            } else {
                int var19 = Math.min(128 / this.textRenderer.fontHeight, this.lines.size());

                for (int var20 = 0; var20 < var19; var20++) {
                    Text var22 = (Text)this.lines.get(var20);
                    this.textRenderer.draw(var22.getString(), var4 + 36, var5 + 16 + 16 + var20 * this.textRenderer.fontHeight, 0);
                }

                Text var21 = this.getHoveredText(var1, var2);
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
            Text var4 = this.getHoveredText(var1, var2);
            if (this.handleClickEvent(var4)) {
                return;
            }
        }

        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected boolean handleClickEvent(Text var1) {
        ClickEvent var2 = var1 == null ? null : var1.getStyle().getClickEvent();
        if (var2 == null) {
            return false;
        }

        if (var2.getAction() == ClickEvent__Action.CHANGE_PAGE) {
            String var6 = var2.getValue();

            try {
                int var4 = Integer.parseInt(var6) - 1;
                if (var4 >= 0 && var4 < this.verticalMargin && var4 != this.currentPage) {
                    this.currentPage = var4;
                    this.updateButtons();
                    return true;
                }
            } catch (Throwable var5) {
            }

            return false;
        } else {
            boolean var3 = super.handleClickEvent(var1);
            if (var3 && var2.getAction() == ClickEvent__Action.RUN_COMMAND) {
                this.minecraft.openScreen(null);
            }

            return var3;
        }
    }

    public Text getHoveredText(int var1, int var2) {
        if (this.lines == null) {
            return null;
        }

        int var3 = var1 - (this.width - this.widthOffset) / 2 - 36;
        int var4 = var2 - 2 - 16 - 16;
        if (var3 >= 0 && var4 >= 0) {
            int var5 = Math.min(128 / this.textRenderer.fontHeight, this.lines.size());
            if (var3 <= 116 && var4 < this.minecraft.textRenderer.fontHeight * var5 + var5) {
                int var6 = var4 / this.minecraft.textRenderer.fontHeight;
                if (var6 >= 0 && var6 < this.lines.size()) {
                    Text var7 = (Text)this.lines.get(var6);
                    int var8 = 0;

                    for (Text var10 : var7) {
                        if (var10 instanceof LiteralText) {
                            var8 += this.minecraft.textRenderer.getWidth(((LiteralText)var10).getRawString());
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

