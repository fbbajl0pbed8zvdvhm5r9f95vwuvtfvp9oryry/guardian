package net.minecraft.client.gui.screen.inventory;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import io.netty.buffer.Unpooled;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
    private final int widthOffset = 192;
    private final int horizontalMargin = 192;
    private int verticalMargin = 1;
    private int currentPage;
    private NbtList pagesNbt;
    private String title = "";
    private List<Text> lines;
    private int loadedPage = -1;
    private BookEditScreen.BookButton nextPageButton;
    private BookEditScreen.BookButton previousPageButton;
    private ButtonWidget doneButton;
    private ButtonWidget signButton;
    private ButtonWidget finalizeButton;
    private ButtonWidget cancelButton;

    public BookEditScreen(PlayerEntity playerEntity, ItemStack itemStack, boolean bl) {
        this.reader = playerEntity;
        this.book = itemStack;
        this.unsigned = bl;
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt();
            this.pagesNbt = nbtCompound.getList("pages", 8).copy();
            this.verticalMargin = this.pagesNbt.size();
            if (this.verticalMargin < 1) {
                this.verticalMargin = 1;
            }
        }

        if (this.pagesNbt == null && bl) {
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
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        if (this.unsigned) {
            this.signButton = this.addButton(new ButtonWidget(3, this.width / 2 - 100, 196, 98, 20, I18n.translate("book.signButton")) {
                @Override
                public void click(double d, double e) {
                    BookEditScreen.this.signing = true;
                    BookEditScreen.this.updateButtons();
                }
            });
            this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 + 2, 196, 98, 20, I18n.translate("gui.done")) {
                @Override
                public void click(double d, double e) {
                    BookEditScreen.this.minecraft.openScreen(null);
                    BookEditScreen.this.finalizeBook(false);
                }
            });
            this.finalizeButton = this.addButton(new ButtonWidget(5, this.width / 2 - 100, 196, 98, 20, I18n.translate("book.finalizeButton")) {
                @Override
                public void click(double d, double e) {
                    if (BookEditScreen.this.signing) {
                        BookEditScreen.this.finalizeBook(true);
                        BookEditScreen.this.minecraft.openScreen(null);
                    }
                }
            });
            this.cancelButton = this.addButton(new ButtonWidget(4, this.width / 2 + 2, 196, 98, 20, I18n.translate("gui.cancel")) {
                @Override
                public void click(double d, double e) {
                    if (BookEditScreen.this.signing) {
                        BookEditScreen.this.signing = false;
                    }

                    BookEditScreen.this.updateButtons();
                }
            });
        } else {
            this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 200, 20, I18n.translate("gui.done")) {
                @Override
                public void click(double d, double e) {
                    BookEditScreen.this.minecraft.openScreen(null);
                    BookEditScreen.this.finalizeBook(false);
                }
            });
        }

        int i = (this.width - 192) / 2;
        int j = 2;
        this.nextPageButton = this.addButton(new BookEditScreen.BookButton(1, i + 120, 156, true) {
            @Override
            public void click(double d, double e) {
                if (BookEditScreen.this.currentPage < BookEditScreen.this.verticalMargin - 1) {
                    BookEditScreen.this.currentPage++;
                } else if (BookEditScreen.this.unsigned) {
                    BookEditScreen.this.appendNewPage();
                    if (BookEditScreen.this.currentPage < BookEditScreen.this.verticalMargin - 1) {
                        BookEditScreen.this.currentPage++;
                    }
                }

                BookEditScreen.this.updateButtons();
            }
        });
        this.previousPageButton = this.addButton(new BookEditScreen.BookButton(2, i + 38, 156, false) {
            @Override
            public void click(double d, double e) {
                if (BookEditScreen.this.currentPage > 0) {
                    BookEditScreen.this.currentPage--;
                }

                BookEditScreen.this.updateButtons();
            }
        });
        this.updateButtons();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void updateButtons() {
        this.nextPageButton.visible = !this.signing && (this.currentPage < this.verticalMargin - 1 || this.unsigned);
        this.previousPageButton.visible = !this.signing && this.currentPage > 0;
        this.doneButton.visible = !this.unsigned || !this.signing;
        if (this.unsigned) {
            this.signButton.visible = !this.signing;
            this.cancelButton.visible = this.signing;
            this.finalizeButton.visible = this.signing;
            this.finalizeButton.active = !this.title.trim().isEmpty();
        }
    }

    private void finalizeBook(boolean bl) {
        if (this.unsigned && this.dirty) {
            if (this.pagesNbt != null) {
                while (this.pagesNbt.size() > 1) {
                    String string = this.pagesNbt.getString(this.pagesNbt.size() - 1);
                    if (!string.isEmpty()) {
                        break;
                    }

                    this.pagesNbt.removeElement(this.pagesNbt.size() - 1);
                }

                if (this.book.hasNbt()) {
                    NbtCompound nbtCompound = this.book.getNbt();
                    nbtCompound.put("pages", this.pagesNbt);
                } else {
                    this.book.addToNbt("pages", this.pagesNbt);
                }

                String string2 = "MC|BEdit";
                if (bl) {
                    string2 = "MC|BSign";
                    this.book.addToNbt("author", new NbtString(this.reader.getName()));
                    this.book.addToNbt("title", new NbtString(this.title.trim()));
                }

                PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
                packetByteBuf.writeItem(this.book);
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(string2, packetByteBuf));
            }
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
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        } else if (this.unsigned) {
            return this.signing ? this.handleTitleKeyPresses(i, j, k) : this.handleBookKeyPresses(i, j, k);
        } else {
            return false;
        }
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (super.charTyped(c, i)) {
            return true;
        }

        if (this.unsigned) {
            if (this.signing) {
                if (this.title.length() < 16 && SharedConstants.isValidChatChar(c)) {
                    this.title = this.title + Character.toString(c);
                    this.updateButtons();
                    this.dirty = true;
                    return true;
                } else {
                    return false;
                }
            } else if (SharedConstants.isValidChatChar(c)) {
                this.handleClipboardPaste(Character.toString(c));
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean handleBookKeyPresses(int i, int j, int k) {
        if (Screen.isPaste(i)) {
            this.handleClipboardPaste(this.minecraft.keyboardHandler.getClipboard());
            return true;
        }

        switch (i) {
            case 257:
            case 335:
                this.handleClipboardPaste("\n");
                return true;
            case 259:
                String string = this.getCurrentPageContent();
                if (!string.isEmpty()) {
                    this.setPageContent(string.substring(0, string.length() - 1));
                }

                return true;
            default:
                return false;
        }
    }

    private boolean handleTitleKeyPresses(int i, int j, int k) {
        switch (i) {
            case 257:
            case 335:
                if (!this.title.isEmpty()) {
                    this.finalizeBook(true);
                    this.minecraft.openScreen(null);
                }

                return true;
            case 259:
                if (!this.title.isEmpty()) {
                    this.title = this.title.substring(0, this.title.length() - 1);
                    this.updateButtons();
                }

                return true;
            default:
                return false;
        }
    }

    private String getCurrentPageContent() {
        return this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size() ? this.pagesNbt.getString(this.currentPage) : "";
    }

    private void setPageContent(String string) {
        if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
            this.pagesNbt.setElement(this.currentPage, new NbtString(string));
            this.dirty = true;
        }
    }

    private void handleClipboardPaste(String string) {
        String string2 = this.getCurrentPageContent();
        String string3 = string2 + string;
        int i = this.textRenderer.splitAndGetHeight(string3 + "" + Formatting.BLACK + "_", 118);
        if (i <= 128 && string3.length() < 256) {
            this.setPageContent(string3);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        int k = (this.width - 192) / 2;
        int l = 2;
        this.drawTexture(k, 2, 0, 0, 192, 192);
        if (this.signing) {
            String string = this.title;
            if (this.unsigned) {
                if (this.tickCounter / 6 % 2 == 0) {
                    string = string + "" + Formatting.BLACK + "_";
                } else {
                    string = string + "" + Formatting.GRAY + "_";
                }
            }

            String string2 = I18n.translate("book.editTitle");
            int m = this.textRenderer.getWidth(string2);
            this.textRenderer.draw(string2, k + 36 + (116 - m) / 2, 34, 0);
            int n = this.textRenderer.getWidth(string);
            this.textRenderer.draw(string, k + 36 + (116 - n) / 2, 50, 0);
            String string3 = I18n.translate("book.byAuthor", this.reader.getName());
            int o = this.textRenderer.getWidth(string3);
            this.textRenderer.draw(Formatting.DARK_GRAY + string3, k + 36 + (116 - o) / 2, 60, 0);
            String string4 = I18n.translate("book.finalizeWarning");
            this.textRenderer.splitAndDraw(string4, k + 36, 82, 116, 0);
        } else {
            String string5 = I18n.translate("book.pageIndicator", this.currentPage + 1, this.verticalMargin);
            String string6 = "";
            if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
                string6 = this.pagesNbt.getString(this.currentPage);
            }

            if (this.unsigned) {
                if (this.textRenderer.isBidirectional()) {
                    string6 = string6 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    string6 = string6 + "" + Formatting.BLACK + "_";
                } else {
                    string6 = string6 + "" + Formatting.GRAY + "_";
                }
            } else if (this.loadedPage != this.currentPage) {
                if (WrittenBookItem.isValid(this.book.getNbt())) {
                    try {
                        Text text = Text.Serializer.fromJson(string6);
                        this.lines = text != null ? TextRenderUtils.wrapText(text, 116, this.textRenderer, true, true) : null;
                    } catch (JsonParseException jsonParseException) {
                        this.lines = null;
                    }
                } else {
                    LiteralText literalText = new LiteralText(Formatting.DARK_RED + "* Invalid book tag *");
                    this.lines = Lists.newArrayList(literalText);
                }

                this.loadedPage = this.currentPage;
            }

            int p = this.textRenderer.getWidth(string5);
            this.textRenderer.draw(string5, k - p + 192 - 44, 18, 0);
            if (this.lines == null) {
                this.textRenderer.splitAndDraw(string6, k + 36, 34, 116, 0);
            } else {
                int q = Math.min(128 / this.textRenderer.fontHeight, this.lines.size());

                for (int r = 0; r < q; r++) {
                    Text text2 = this.lines.get(r);
                    this.textRenderer.draw(text2.getString(), k + 36, 34 + r * this.textRenderer.fontHeight, 0);
                }

                Text text3 = this.getHoveredText(i, j);
                if (text3 != null) {
                    this.renderTextHoverEffect(text3, i, j);
                }
            }
        }

        super.render(i, j, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            Text text = this.getHoveredText(d, e);
            if (text != null && this.handleClickEvent(text)) {
                return true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean handleClickEvent(Text text) {
        ClickEvent clickEvent = text.getStyle().getClickEvent();
        if (clickEvent == null) {
            return false;
        }

        if (clickEvent.getAction() == ClickEvent.Action.CHANGE_PAGE) {
            String string = clickEvent.getValue();

            try {
                int i = Integer.parseInt(string) - 1;
                if (i >= 0 && i < this.verticalMargin && i != this.currentPage) {
                    this.currentPage = i;
                    this.updateButtons();
                    return true;
                }
            } catch (Throwable var5) {
            }

            return false;
        } else {
            boolean bl = super.handleClickEvent(text);
            if (bl && clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                this.minecraft.openScreen(null);
            }

            return bl;
        }
    }

    @Nullable
    public Text getHoveredText(double d, double e) {
        if (this.lines == null) {
            return null;
        }

        int i = MathHelper.floor(d - (this.width - 192) / 2 - 36.0);
        int j = MathHelper.floor(e - 2.0 - 16.0 - 16.0);
        if (i >= 0 && j >= 0) {
            int k = Math.min(128 / this.textRenderer.fontHeight, this.lines.size());
            if (i <= 116 && j < this.minecraft.textRenderer.fontHeight * k + k) {
                int l = j / this.minecraft.textRenderer.fontHeight;
                if (l >= 0 && l < this.lines.size()) {
                    Text text = this.lines.get(l);
                    int m = 0;

                    for (Text text2 : text) {
                        if (text2 instanceof LiteralText) {
                            m += this.minecraft.textRenderer.getWidth(((LiteralText)text2).getRawString());
                            if (m > i) {
                                return text2;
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

    @Environment(EnvType.CLIENT)
    abstract static class BookButton extends ButtonWidget {
        private final boolean clickable;

        public BookButton(int i, int j, int k, boolean bl) {
            super(i, j, k, 23, 13, "");
            this.clickable = bl;
        }

        @Override
        public void render(int i, int j, float f) {
            if (this.visible) {
                boolean bl = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                Minecraft.getInstance().getTextureManager().bind(BookEditScreen.BACKGROUND_LOCATION);
                int k = 0;
                int l = 192;
                if (bl) {
                    k += 23;
                }

                if (!this.clickable) {
                    l += 13;
                }

                this.drawTexture(this.x, this.y, k, l, 23, 13);
            }
        }
    }
}

