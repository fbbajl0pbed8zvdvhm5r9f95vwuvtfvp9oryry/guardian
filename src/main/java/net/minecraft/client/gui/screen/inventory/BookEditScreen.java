package net.minecraft.client.gui.screen.inventory;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Formatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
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
            this.pagesNbt = var4.getList("pages");
            if (this.pagesNbt != null) {
                this.pagesNbt = (NbtList)this.pagesNbt.copy();
                this.verticalMargin = this.pagesNbt.size();
                if (this.verticalMargin < 1) {
                    this.verticalMargin = 1;
                }
            }
        }

        if (this.pagesNbt == null && var3) {
            this.pagesNbt = new NbtList("pages");
            this.pagesNbt.addElement(new NbtString("1", ""));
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
                    NbtString var2 = (NbtString)this.pagesNbt.get(this.pagesNbt.size() - 1);
                    if (var2.value != null && var2.value.length() != 0) {
                        break;
                    }

                    this.pagesNbt.removeElement(this.pagesNbt.size() - 1);
                }

                if (this.book.hasNbt()) {
                    NbtCompound var7 = this.book.getNbt();
                    var7.put("pages", this.pagesNbt);
                } else {
                    this.book.addToNbt("pages", this.pagesNbt);
                }

                String var8 = "MC|BEdit";
                if (var1) {
                    var8 = "MC|BSign";
                    this.book.addToNbt("author", new NbtString("author", this.reader.getCommandSourceName()));
                    this.book.addToNbt("title", new NbtString("title", this.title.trim()));
                    this.book.id = Item.WRITTEN_BOOK.id;
                }

                ByteArrayOutputStream var3 = new ByteArrayOutputStream();
                DataOutputStream var4 = new DataOutputStream(var3);

                try {
                    Packet.writeItem(this.book, var4);
                    this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadPacket(var8, var3.toByteArray()));
                } catch (Exception var6) {
                    var6.printStackTrace();
                }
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
            this.pagesNbt.addElement(new NbtString("" + (this.verticalMargin + 1), ""));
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
        if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
            NbtString var1 = (NbtString)this.pagesNbt.get(this.currentPage);
            return var1.toString();
        } else {
            return "";
        }
    }

    private void setPageContent(String var1) {
        if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
            NbtString var2 = (NbtString)this.pagesNbt.get(this.currentPage);
            var2.value = var1;
            this.dirty = true;
        }
    }

    private void handleClipboardPaste(String var1) {
        String var2 = this.getCurrentPageContent();
        String var3 = var2 + var1;
        int var4 = this.textRenderer.splitAndGetHeight(var3 + "" + Formatting.BLACK + "_", 118);
        if (var4 <= 118 && var3.length() < 256) {
            this.setPageContent(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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
            Serializable var10 = String.format(I18n.translate("book.byAuthor"), this.reader.getCommandSourceName());
            int var11 = this.textRenderer.getWidth(var10);
            this.textRenderer.draw(Formatting.DARK_GRAY + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = I18n.translate("book.finalizeWarning");
            this.textRenderer.splitAndDraw(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var13 = String.format(I18n.translate("book.pageIndicator"), this.currentPage + 1, this.verticalMargin);
            String var14 = "";
            if (this.pagesNbt != null && this.currentPage >= 0 && this.currentPage < this.pagesNbt.size()) {
                NbtString var15 = (NbtString)this.pagesNbt.get(this.currentPage);
                var14 = var15.toString();
            }

            if (this.unsigned) {
                if (this.textRenderer.isBidirectional()) {
                    var14 = var14 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    var14 = var14 + "" + Formatting.BLACK + "_";
                } else {
                    var14 = var14 + "" + Formatting.GRAY + "_";
                }
            }

            int var16 = this.textRenderer.getWidth(var13);
            this.textRenderer.draw(var13, var4 - var16 + this.widthOffset - 44, var5 + 16, 0);
            this.textRenderer.splitAndDraw(var14, var4 + 36, var5 + 16 + 16, 116, 0);
        }

        super.render(var1, var2, var3);
    }
}

