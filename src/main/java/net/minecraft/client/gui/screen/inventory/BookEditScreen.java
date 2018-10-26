package net.minecraft.client.gui.screen.inventory;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.c2s.play.EditBookC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/book.png");
    private final PlayerEntity reader;
    private final ItemStack book;
    private final boolean unsigned;
    private boolean dirty;
    private boolean signing;
    private int tickCounter;
    private int verticalMargin = 1;
    private int currentPage;
    private NbtList pagesNbt;
    private String title = "";
    private List<Text> lines;
    private int loadedPage = -1;
    private int f_7933263 = 0;
    private int f_1715666 = 0;
    private long f_0134937;
    private int f_1244710 = -1;
    private BookEditScreen.BookButton nextPageButton;
    private BookEditScreen.BookButton previousPageButton;
    private ButtonWidget doneButton;
    private ButtonWidget signButton;
    private ButtonWidget finalizeButton;
    private ButtonWidget cancelButton;
    private final InteractionHand f_7608009;

    public BookEditScreen(PlayerEntity playerEntity, ItemStack itemStack, boolean bl, InteractionHand interactionHand) {
        this.reader = playerEntity;
        this.book = itemStack;
        this.unsigned = bl;
        this.f_7608009 = interactionHand;
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt();
            this.pagesNbt = nbtCompound.getList("pages", 8).copy();
            this.verticalMargin = this.pagesNbt.size();
            if (this.verticalMargin < 1) {
                this.pagesNbt.add(new NbtString(""));
                this.verticalMargin = 1;
            }
        }

        if (this.pagesNbt == null && bl) {
            this.pagesNbt = new NbtList();
            this.pagesNbt.add(new NbtString(""));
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
        this.nextPageButton = this.addButton(new BookEditScreen.BookButton(1, i + 116, 159, true) {
            @Override
            public void click(double d, double e) {
                BookEditScreen.this.m_8012153();
            }
        });
        this.previousPageButton = this.addButton(new BookEditScreen.BookButton(2, i + 43, 159, false) {
            @Override
            public void click(double d, double e) {
                BookEditScreen.this.m_9982317();
            }
        });
        this.updateButtons();
    }

    private void m_9982317() {
        if (this.currentPage > 0) {
            this.currentPage--;
            this.f_7933263 = 0;
            this.f_1715666 = this.f_7933263;
        }

        this.updateButtons();
    }

    private void m_8012153() {
        if (this.currentPage < this.verticalMargin - 1) {
            this.currentPage++;
            this.f_7933263 = 0;
            this.f_1715666 = this.f_7933263;
        } else if (this.unsigned) {
            this.appendNewPage();
            if (this.currentPage < this.verticalMargin - 1) {
                this.currentPage++;
            }

            this.f_7933263 = 0;
            this.f_1715666 = this.f_7933263;
        }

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

                    this.pagesNbt.remove(this.pagesNbt.size() - 1);
                }

                this.book.addToNbt("pages", this.pagesNbt);
                if (bl) {
                    this.book.addToNbt("author", new NbtString(this.reader.getGameProfile().getName()));
                    this.book.addToNbt("title", new NbtString(this.title.trim()));
                }

                this.minecraft.getNetworkHandler().sendPacket(new EditBookC2SPacket(this.book, bl, this.f_7608009));
            }
        }
    }

    private void appendNewPage() {
        if (this.pagesNbt != null && this.pagesNbt.size() < 100) {
            this.pagesNbt.add(new NbtString(""));
            this.verticalMargin++;
            this.dirty = true;
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        if (this.unsigned) {
            return this.signing ? this.handleTitleKeyPresses(i, j, k) : this.handleBookKeyPresses(i, j, k);
        }

        switch (i) {
            case 266:
                this.previousPageButton.click(0.0, 0.0);
                return true;
            case 267:
                this.nextPageButton.click(0.0, 0.0);
                return true;
            default:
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
        String string = this.getCurrentPageContent();
        if (Screen.isSelectAll(i)) {
            this.f_1715666 = 0;
            this.f_7933263 = this.getCurrentPageContent().length();
            return true;
        }

        if (Screen.isCopy(i)) {
            this.minecraft.keyboardHandler.setClipboard(this.m_6443087());
            return true;
        }

        if (Screen.isPaste(i)) {
            this.handleClipboardPaste(SharedConstants.stripInvalidChars(Formatting.strip(this.minecraft.keyboardHandler.getClipboard().replaceAll("\\r", ""))));
            this.f_1715666 = this.f_7933263;
            return true;
        }

        if (Screen.isCut(i)) {
            this.minecraft.keyboardHandler.setClipboard(this.m_6443087());
            this.m_5143532();
            return true;
        }

        switch (i) {
            case 257:
            case 335:
                this.handleClipboardPaste("\n");
                return true;
            case 259:
                this.m_7179020(string);
                return true;
            case 261:
                this.m_3251192(string);
                return true;
            case 262:
                this.m_0225064(string);
                return true;
            case 263:
                this.m_6072716(string);
                return true;
            case 264:
                this.m_5367635(string);
                return true;
            case 265:
                this.m_3996816(string);
                return true;
            case 266:
                this.previousPageButton.click(0.0, 0.0);
                return true;
            case 267:
                this.nextPageButton.click(0.0, 0.0);
                return true;
            case 268:
                this.m_9884490(string);
                return true;
            case 269:
                this.m_6427050(string);
                return true;
            default:
                return false;
        }
    }

    private void m_7179020(String string) {
        if (!string.isEmpty()) {
            if (this.f_1715666 != this.f_7933263) {
                this.m_5143532();
            } else if (this.f_7933263 > 0) {
                String string2 = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_7933263 - 1)).toString();
                this.setPageContent(string2);
                this.f_7933263 = Math.max(0, this.f_7933263 - 1);
                this.f_1715666 = this.f_7933263;
            }
        }
    }

    private void m_3251192(String string) {
        if (!string.isEmpty()) {
            if (this.f_1715666 != this.f_7933263) {
                this.m_5143532();
            } else if (this.f_7933263 < string.length()) {
                String string2 = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_7933263)).toString();
                this.setPageContent(string2);
            }
        }
    }

    private void m_6072716(String string) {
        int i = this.textRenderer.isBidirectional() ? 1 : -1;
        if (Screen.isControlDown()) {
            this.f_7933263 = this.m_1729286(string, i, this.f_7933263, true);
        } else {
            this.f_7933263 = Math.max(0, this.f_7933263 + i);
        }

        if (!Screen.isShiftDown()) {
            this.f_1715666 = this.f_7933263;
        }
    }

    private void m_0225064(String string) {
        int i = this.textRenderer.isBidirectional() ? -1 : 1;
        if (Screen.isControlDown()) {
            this.f_7933263 = this.m_1729286(string, i, this.f_7933263, true);
        } else {
            this.f_7933263 = Math.min(string.length(), this.f_7933263 + i);
        }

        if (!Screen.isShiftDown()) {
            this.f_1715666 = this.f_7933263;
        }
    }

    private void m_3996816(String string) {
        if (!string.isEmpty()) {
            BookEditScreen.C_8940795 c_8940795 = this.m_9988241(string, this.f_7933263);
            if (c_8940795.f_8043674 == 0) {
                this.f_7933263 = 0;
                if (!Screen.isShiftDown()) {
                    this.f_1715666 = this.f_7933263;
                }
            } else {
                int i = this.m_0559361(
                    string,
                    new BookEditScreen.C_8940795(
                        c_8940795.f_3562750 + this.m_5859138(string, this.f_7933263) / 3, c_8940795.f_8043674 - this.textRenderer.fontHeight
                    )
                );
                if (i >= 0) {
                    this.f_7933263 = i;
                    if (!Screen.isShiftDown()) {
                        this.f_1715666 = this.f_7933263;
                    }
                }
            }
        }
    }

    private void m_5367635(String string) {
        if (!string.isEmpty()) {
            BookEditScreen.C_8940795 c_8940795 = this.m_9988241(string, this.f_7933263);
            int i = this.textRenderer.splitAndGetHeight(string + "" + Formatting.BLACK + "_", 114);
            if (c_8940795.f_8043674 + this.textRenderer.fontHeight == i) {
                this.f_7933263 = string.length();
                if (!Screen.isShiftDown()) {
                    this.f_1715666 = this.f_7933263;
                }
            } else {
                int j = this.m_0559361(
                    string,
                    new BookEditScreen.C_8940795(
                        c_8940795.f_3562750 + this.m_5859138(string, this.f_7933263) / 3, c_8940795.f_8043674 + this.textRenderer.fontHeight
                    )
                );
                if (j >= 0) {
                    this.f_7933263 = j;
                    if (!Screen.isShiftDown()) {
                        this.f_1715666 = this.f_7933263;
                    }
                }
            }
        }
    }

    private void m_9884490(String string) {
        this.f_7933263 = this.m_0559361(string, new BookEditScreen.C_8940795(0, this.m_9988241(string, this.f_7933263).f_8043674));
        if (!Screen.isShiftDown()) {
            this.f_1715666 = this.f_7933263;
        }
    }

    private void m_6427050(String string) {
        this.f_7933263 = this.m_0559361(string, new BookEditScreen.C_8940795(113, this.m_9988241(string, this.f_7933263).f_8043674));
        if (!Screen.isShiftDown()) {
            this.f_1715666 = this.f_7933263;
        }
    }

    private void m_5143532() {
        if (this.f_1715666 != this.f_7933263) {
            String string = this.getCurrentPageContent();
            int i = Math.min(this.f_7933263, this.f_1715666);
            int j = Math.max(this.f_7933263, this.f_1715666);
            String string2 = string.substring(0, i) + string.substring(j, string.length());
            this.f_7933263 = i;
            this.f_1715666 = this.f_7933263;
            this.setPageContent(string2);
        }
    }

    private int m_5859138(String string, int i) {
        return (int)this.textRenderer.getWidth(string.charAt(MathHelper.clamp(i, 0, string.length() - 1)));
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
            this.pagesNbt.set(this.currentPage, new NbtString(string));
            this.dirty = true;
        }
    }

    private void handleClipboardPaste(String string) {
        if (this.f_1715666 != this.f_7933263) {
            this.m_5143532();
        }

        String string2 = this.getCurrentPageContent();
        this.f_7933263 = MathHelper.clamp(this.f_7933263, 0, string2.length());
        String string3 = new StringBuilder(string2).insert(this.f_7933263, string).toString();
        int i = this.textRenderer.splitAndGetHeight(string3 + "" + Formatting.BLACK + "_", 114);
        if (i <= 128 && string3.length() < 1024) {
            this.setPageContent(string3);
            this.f_7933263 = Math.min(this.getCurrentPageContent().length(), this.f_7933263 + string.length());
            this.f_1715666 = this.f_7933263;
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
            int m = this.m_6141797(string2);
            this.textRenderer.draw(string2, k + 36 + (114 - m) / 2, 34.0F, 0);
            int n = this.m_6141797(string);
            this.textRenderer.draw(string, k + 36 + (114 - n) / 2, 50.0F, 0);
            String string3 = I18n.translate("book.byAuthor", this.reader.getName().getString());
            int o = this.m_6141797(string3);
            this.textRenderer.draw(Formatting.DARK_GRAY + string3, k + 36 + (114 - o) / 2, 60.0F, 0);
            String string4 = I18n.translate("book.finalizeWarning");
            this.textRenderer.splitAndDraw(string4, k + 36, 82, 114, 0);
        } else {
            String string5 = I18n.translate("book.pageIndicator", this.currentPage + 1, this.verticalMargin);
            String string6 = "";
            if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
                string6 = this.pagesNbt.getString(this.currentPage);
            }

            if (!this.unsigned && this.loadedPage != this.currentPage) {
                if (WrittenBookItem.isValid(this.book.getNbt())) {
                    try {
                        Text text = Text.Serializer.fromJson(string6);
                        this.lines = text != null ? TextRenderUtils.wrapText(text, 114, this.textRenderer, true, true) : null;
                    } catch (JsonParseException jsonParseException) {
                        this.lines = null;
                    }
                } else {
                    LiteralText literalText = new LiteralText(Formatting.DARK_RED + "* Invalid book tag *");
                    this.lines = Lists.newArrayList(literalText);
                }

                this.loadedPage = this.currentPage;
            }

            int p = this.m_6141797(string5);
            this.textRenderer.draw(string5, k - p + 192 - 44, 18.0F, 0);
            if (this.lines == null) {
                this.textRenderer.splitAndDraw(string6, k + 36, 32, 114, 0);
                if (this.unsigned) {
                    this.m_1406738(string6);
                    BookEditScreen.C_8940795 c_8940795 = this.m_9988241(string6, this.f_7933263);
                    String string7 = "_";
                    if (this.textRenderer.isBidirectional()) {
                        this.m_9963165(c_8940795);
                        c_8940795.f_3562750 -= 4;
                    } else if (this.tickCounter / 6 % 2 == 0) {
                        string7 = "" + Formatting.BLACK + "_";
                    } else {
                        string7 = "" + Formatting.GRAY + "_";
                    }

                    this.m_1071094(c_8940795);
                    this.textRenderer.draw(string7, c_8940795.f_3562750, c_8940795.f_8043674, 0);
                }
            } else {
                int q = Math.min(128 / this.textRenderer.fontHeight, this.lines.size());

                for (int r = 0; r < q; r++) {
                    Text text2 = this.lines.get(r);
                    this.textRenderer.draw(text2.getFormattedString(), k + 36, 32 + r * this.textRenderer.fontHeight, 0);
                }

                Text text3 = this.getHoveredText(i, j);
                if (text3 != null) {
                    this.renderTextHoverEffect(text3, i, j);
                }
            }
        }

        super.render(i, j, f);
    }

    private int m_6141797(String string) {
        return this.textRenderer.getWidth(this.textRenderer.isBidirectional() ? this.textRenderer.bidirectionalShaping(string) : string);
    }

    private int m_5211226(String string, int i) {
        return this.textRenderer.indexAtWidth(string, i);
    }

    private String m_6443087() {
        String string = this.getCurrentPageContent();
        int i = Math.min(this.f_7933263, this.f_1715666);
        int j = Math.max(this.f_7933263, this.f_1715666);
        return string.substring(i, j);
    }

    private void m_1406738(String string) {
        if (this.f_1715666 != this.f_7933263) {
            int i = Math.min(this.f_7933263, this.f_1715666);
            int j = Math.max(this.f_7933263, this.f_1715666);
            String string2 = string.substring(i, j);
            int k = this.m_1729286(string, 1, j, true);
            String string3 = string.substring(i, k);
            BookEditScreen.C_8940795 c_8940795 = this.m_9988241(string, i);

            for (BookEditScreen.C_8940795 c_89407952 = new BookEditScreen.C_8940795(c_8940795.f_3562750, c_8940795.f_8043674 + this.textRenderer.fontHeight);
                !string2.isEmpty();
                c_89407952.f_8043674 = c_89407952.f_8043674 + this.textRenderer.fontHeight
            ) {
                int l = this.m_5211226(string3, 114 - c_8940795.f_3562750);
                if (string2.length() <= l) {
                    c_89407952.f_3562750 = c_8940795.f_3562750 + this.m_6141797(string2);
                    this.m_8356062(c_8940795, c_89407952);
                    break;
                }

                l = Math.min(l, string2.length() - 1);
                String string4 = string2.substring(0, l);
                char c = string2.charAt(l);
                boolean bl = c == ' ' || c == '\n';
                string2 = Formatting.getLastColors(string4) + string2.substring(l + (bl ? 1 : 0));
                string3 = Formatting.getLastColors(string4) + string3.substring(l + (bl ? 1 : 0));
                c_89407952.f_3562750 = c_8940795.f_3562750 + this.m_6141797(string4 + " ");
                this.m_8356062(c_8940795, c_89407952);
                c_8940795.f_3562750 = 0;
                c_8940795.f_8043674 = c_8940795.f_8043674 + this.textRenderer.fontHeight;
            }
        }
    }

    private void m_8356062(BookEditScreen.C_8940795 c_8940795, BookEditScreen.C_8940795 c_89407952) {
        BookEditScreen.C_8940795 c_89407953 = new BookEditScreen.C_8940795(c_8940795.f_3562750, c_8940795.f_8043674);
        BookEditScreen.C_8940795 c_89407954 = new BookEditScreen.C_8940795(c_89407952.f_3562750, c_89407952.f_8043674);
        if (this.textRenderer.isBidirectional()) {
            this.m_9963165(c_89407953);
            this.m_9963165(c_89407954);
            int i = c_89407954.f_3562750;
            c_89407954.f_3562750 = c_89407953.f_3562750;
            c_89407953.f_3562750 = i;
        }

        this.m_1071094(c_89407953);
        this.m_1071094(c_89407954);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.color4f(0.0F, 0.0F, 255.0F, 255.0F);
        GlStateManager.disableTexture();
        GlStateManager.enableColorLogicOp();
        GlStateManager.logicOp(GlStateManager.o.f_1901352);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(c_89407953.f_3562750, c_89407954.f_8043674, 0.0).nextVertex();
        bufferBuilder.vertex(c_89407954.f_3562750, c_89407954.f_8043674, 0.0).nextVertex();
        bufferBuilder.vertex(c_89407954.f_3562750, c_89407953.f_8043674, 0.0).nextVertex();
        bufferBuilder.vertex(c_89407953.f_3562750, c_89407953.f_8043674, 0.0).nextVertex();
        tesselator.end();
        GlStateManager.disableColorLogicOp();
        GlStateManager.enableTexture();
    }

    private BookEditScreen.C_8940795 m_9988241(String string, int i) {
        BookEditScreen.C_8940795 c_8940795 = new BookEditScreen.C_8940795();
        int j = 0;
        int k = 0;

        for (String string2 = string; !string2.isEmpty(); k = j) {
            int l = this.m_5211226(string2, 114);
            if (string2.length() <= l) {
                String string3 = string2.substring(0, Math.min(Math.max(i - k, 0), string2.length()));
                c_8940795.f_3562750 = c_8940795.f_3562750 + this.m_6141797(string3);
                break;
            }

            String string4 = string2.substring(0, l);
            char c = string2.charAt(l);
            boolean bl = c == ' ' || c == '\n';
            string2 = Formatting.getLastColors(string4) + string2.substring(l + (bl ? 1 : 0));
            j += string4.length() + (bl ? 1 : 0);
            if (j - 1 >= i) {
                String string5 = string4.substring(0, Math.min(Math.max(i - k, 0), string4.length()));
                c_8940795.f_3562750 = c_8940795.f_3562750 + this.m_6141797(string5);
                break;
            }

            c_8940795.f_8043674 = c_8940795.f_8043674 + this.textRenderer.fontHeight;
        }

        return c_8940795;
    }

    private void m_9963165(BookEditScreen.C_8940795 c_8940795) {
        if (this.textRenderer.isBidirectional()) {
            c_8940795.f_3562750 = 114 - c_8940795.f_3562750;
        }
    }

    private void m_0220640(BookEditScreen.C_8940795 c_8940795) {
        c_8940795.f_3562750 = c_8940795.f_3562750 - (this.width - 192) / 2 - 36;
        c_8940795.f_8043674 -= 32;
    }

    private void m_1071094(BookEditScreen.C_8940795 c_8940795) {
        c_8940795.f_3562750 = c_8940795.f_3562750 + (this.width - 192) / 2 + 36;
        c_8940795.f_8043674 += 32;
    }

    private int m_8079394(String string, int i) {
        if (i < 0) {
            return 0;
        }

        float f = 0.0F;
        boolean bl = false;
        String string2 = string + " ";

        for (int j = 0; j < string2.length(); j++) {
            char c = string2.charAt(j);
            float g = this.textRenderer.getWidth(c);
            if (c == 167 && j < string2.length() - 1) {
                c = string2.charAt(++j);
                if (c == 'l' || c == 'L') {
                    bl = true;
                } else if (c == 'r' || c == 'R') {
                    bl = false;
                }

                g = 0.0F;
            }

            float h = f;
            f += g;
            if (bl && g > 0.0F) {
                f++;
            }

            if (i >= h && i < f) {
                return j;
            }
        }

        return i >= f ? string2.length() - 1 : -1;
    }

    private int m_0559361(String string, BookEditScreen.C_8940795 c_8940795) {
        int i = 16 * this.textRenderer.fontHeight;
        if (c_8940795.f_8043674 > i) {
            return -1;
        }

        int j = Integer.MIN_VALUE;
        int k = this.textRenderer.fontHeight;
        int l = 0;

        for (String string2 = string; !string2.isEmpty() && j < i; k += this.textRenderer.fontHeight) {
            int m = this.m_5211226(string2, 114);
            if (m < string2.length()) {
                String string3 = string2.substring(0, m);
                if (c_8940795.f_8043674 >= j && c_8940795.f_8043674 < k) {
                    int n = this.m_8079394(string3, c_8940795.f_3562750);
                    return n < 0 ? -1 : l + n;
                }

                char c = string2.charAt(m);
                boolean bl = c == ' ' || c == '\n';
                string2 = Formatting.getLastColors(string3) + string2.substring(m + (bl ? 1 : 0));
                l += string3.length() + (bl ? 1 : 0);
            } else if (c_8940795.f_8043674 >= j && c_8940795.f_8043674 < k) {
                int o = this.m_8079394(string2, c_8940795.f_3562750);
                return o < 0 ? -1 : l + o;
            }

            j = k;
        }

        return string.length();
    }

    private int m_1729286(String string, int i, int j, boolean bl) {
        int k = j;
        boolean bl2 = i < 0;
        int l = Math.abs(i);

        for (int m = 0; m < l; m++) {
            if (bl2) {
                while (bl && k > 0 && (string.charAt(k - 1) == ' ' || string.charAt(k - 1) == '\n')) {
                    k--;
                }

                while (k > 0 && string.charAt(k - 1) != ' ' && string.charAt(k - 1) != '\n') {
                    k--;
                }
            } else {
                int n = string.length();
                int o = string.indexOf(32, k);
                int p = string.indexOf(10, k);
                if (o == -1 && p == -1) {
                    k = -1;
                } else if (o != -1 && p != -1) {
                    k = Math.min(o, p);
                } else if (o != -1) {
                    k = o;
                } else {
                    k = p;
                }

                if (k == -1) {
                    k = n;
                } else {
                    while (bl && k < n && (string.charAt(k) == ' ' || string.charAt(k) == '\n')) {
                        k++;
                    }
                }
            }
        }

        return k;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            long l = Utils.getTimeMillis();
            Text text = this.getHoveredText(d, e);
            if (text != null && this.handleClickEvent(text)) {
                return true;
            }

            String string = this.getCurrentPageContent();
            if (!string.isEmpty()) {
                BookEditScreen.C_8940795 c_8940795 = new BookEditScreen.C_8940795((int)d, (int)e);
                this.m_0220640(c_8940795);
                this.m_9963165(c_8940795);
                int j = this.m_0559361(string, c_8940795);
                if (j >= 0) {
                    if (j != this.f_1244710 || l - this.f_0134937 >= 250L) {
                        this.f_7933263 = j;
                        if (!Screen.isShiftDown()) {
                            this.f_1715666 = this.f_7933263;
                        }
                    } else if (this.f_1715666 == this.f_7933263) {
                        this.f_1715666 = this.m_1729286(string, -1, j, false);
                        this.f_7933263 = this.m_1729286(string, 1, j, false);
                    } else {
                        this.f_1715666 = 0;
                        this.f_7933263 = this.getCurrentPageContent().length();
                    }
                }

                this.f_1244710 = j;
            }

            this.f_0134937 = l;
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (i == 0 && this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
            String string = this.pagesNbt.getString(this.currentPage);
            BookEditScreen.C_8940795 c_8940795 = new BookEditScreen.C_8940795((int)d, (int)e);
            this.m_0220640(c_8940795);
            this.m_9963165(c_8940795);
            int j = this.m_0559361(string, c_8940795);
            if (j >= 0) {
                this.f_7933263 = j;
            }
        }

        return super.mouseDragged(d, e, i, f, g);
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
            } catch (Exception var5) {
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
            if (i <= 114 && j < this.minecraft.textRenderer.fontHeight * k + k) {
                int l = j / this.minecraft.textRenderer.fontHeight;
                if (l >= 0 && l < this.lines.size()) {
                    Text text = this.lines.get(l);
                    int m = 0;

                    for (Text text2 : text) {
                        if (text2 instanceof LiteralText) {
                            m += this.minecraft.textRenderer.getWidth(text2.getFormattedString());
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

    @Environment(EnvType.CLIENT)
    class C_8940795 {
        int f_3562750;
        int f_8043674;

        C_8940795() {
        }

        C_8940795(int i, int j) {
            this.f_3562750 = i;
            this.f_8043674 = j;
        }
    }
}

