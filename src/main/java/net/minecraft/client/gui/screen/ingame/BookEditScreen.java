package net.minecraft.client.gui.screen.ingame;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_411;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.SharedConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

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
    public void method_21936() {
        super.method_21936();
        this.tickCounter++;
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        Keyboard.enableRepeatEvents(true);
        if (this.writeable) {
            this.field_22537
                .add(this.signButton = new ButtonWidget(3, this.field_22535 / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.translate("book.signButton")));
            this.field_22537.add(this.doneButton = new ButtonWidget(0, this.field_22535 / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.translate("gui.done")));
            this.field_22537
                .add(this.finalizeButton = new ButtonWidget(5, this.field_22535 / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.translate("book.finalizeButton")));
            this.field_22537.add(this.cancelButton = new ButtonWidget(4, this.field_22535 / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.translate("gui.cancel")));
        } else {
            this.field_22537.add(this.doneButton = new ButtonWidget(0, this.field_22535 / 2 - 100, 4 + this.pageHeight, 200, 20, I18n.translate("gui.done")));
        }

        int var1 = (this.field_22535 - this.pageWidth) / 2;
        byte var2 = 2;
        this.field_22537.add(this.field_1364 = new class_411(1, var1 + 120, var2 + 154, true));
        this.field_22537.add(this.field_1365 = new class_411(2, var1 + 38, var2 + 154, false));
        this.updateButtons();
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    private void updateButtons() {
        this.field_1364.field_22512 = !this.signing && (this.currentPage < this.totalPages - 1 || this.writeable);
        this.field_1365.field_22512 = !this.signing && this.currentPage > 0;
        this.doneButton.field_22512 = !this.writeable || !this.signing;
        if (this.writeable) {
            this.signButton.field_22512 = !this.signing;
            this.cancelButton.field_22512 = this.signing;
            this.finalizeButton.field_22512 = this.signing;
            this.finalizeButton.field_22511 = this.title.trim().length() > 0;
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
                    NbtCompound var10 = this.item.getNbt();
                    var10.put("pages", this.pages);
                } else {
                    this.item.putSubNbt("pages", this.pages);
                }

                String var11 = "MC|BEdit";
                if (var1) {
                    var11 = "MC|BSign";
                    this.item.putSubNbt("author", new NbtString(this.reader.getTranslationKey()));
                    this.item.putSubNbt("title", new NbtString(this.title.trim()));
                    this.item.setItem(Items.WRITTEN_BOOK);
                }

                ByteBuf var3 = Unpooled.buffer();

                try {
                    new PacketByteBuf(var3).writeItemStack(this.item);
                    this.field_22534.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var11, var3));
                } catch (Exception var8) {
                    LOGGER.error("Couldn't send book info", var8);
                } finally {
                    var3.release();
                }
            }
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 0) {
                this.field_22534.setScreen(null);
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
                this.field_22534.setScreen(null);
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
    protected void method_21924(char var1, int var2) {
        super.method_21924(var1, var2);
        if (this.writeable) {
            if (this.signing) {
                this.keyPressedSignMode(var1, var2);
            } else {
                this.keyPressedEditMode(var1, var2);
            }
        }
    }

    private void keyPressedEditMode(char var1, int var2) {
        switch (var1) {
            case '\u0016':
                this.writeText(Screen.method_21941());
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
                    this.field_22534.setScreen(null);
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
        int var4 = this.field_22540.getHeightSplit(var3 + "" + Formatting.BLACK + "_", 118);
        if (var4 <= 118 && var3.length() < 256) {
            this.setPageContent(var3);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.pageWidth) / 2;
        byte var5 = 2;
        this.method_21883(var4, var5, 0, 0, this.pageWidth, this.pageHeight);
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
            int var8 = this.field_22540.getStringWidth(var7);
            this.field_22540.draw(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
            int var9 = this.field_22540.getStringWidth(var6);
            this.field_22540.draw(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
            Serializable var10 = I18n.translate("book.byAuthor", this.reader.getTranslationKey());
            int var11 = this.field_22540.getStringWidth(var10);
            this.field_22540.draw(Formatting.DARK_GRAY + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = I18n.translate("book.finalizeWarning");
            this.field_22540.drawTrimmed(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var13 = I18n.translate("book.pageIndicator", this.currentPage + 1, this.totalPages);
            String var14 = "";
            if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
                var14 = this.pages.getString(this.currentPage);
            }

            if (this.writeable) {
                if (this.field_22540.isRightToLeft()) {
                    var14 = var14 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    var14 = var14 + "" + Formatting.BLACK + "_";
                } else {
                    var14 = var14 + "" + Formatting.GRAY + "_";
                }
            }

            int var15 = this.field_22540.getStringWidth(var13);
            this.field_22540.draw(var13, var4 - var15 + this.pageWidth - 44, var5 + 16, 0);
            this.field_22540.drawTrimmed(var14, var4 + 36, var5 + 16 + 16, 116, 0);
        }

        super.method_21925(var1, var2, var3);
    }
}

