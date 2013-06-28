package net.minecraft.client.gui.screen.ingame;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_411;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.SharedConstants;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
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
            this.pages = var4.getList("pages");
            if (this.pages != null) {
                this.pages = (NbtList)this.pages.copy();
                this.totalPages = this.pages.size();
                if (this.totalPages < 1) {
                    this.totalPages = 1;
                }
            }
        }

        if (this.pages == null && var3) {
            this.pages = new NbtList("pages");
            this.pages.addItem(new NbtString("1", ""));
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
            this.buttons.add(this.signButton = new ButtonWidget(3, this.width / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.method_5933("book.signButton")));
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.method_5933("gui.done")));
            this.buttons
                .add(this.finalizeButton = new ButtonWidget(5, this.width / 2 - 100, 4 + this.pageHeight, 98, 20, I18n.method_5933("book.finalizeButton")));
            this.buttons.add(this.cancelButton = new ButtonWidget(4, this.width / 2 + 2, 4 + this.pageHeight, 98, 20, I18n.method_5933("gui.cancel")));
        } else {
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, 4 + this.pageHeight, 200, 20, I18n.method_5933("gui.done")));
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

    private void method_1137(boolean var1) {
        if (this.writeable && this.dirty) {
            if (this.pages != null) {
                while (this.pages.size() > 1) {
                    NbtString var2 = (NbtString)this.pages.getItem(this.pages.size() - 1);
                    if (var2.value != null && var2.value.length() != 0) {
                        break;
                    }

                    this.pages.remove(this.pages.size() - 1);
                }

                if (this.item.hasNbt()) {
                    NbtCompound var7 = this.item.getNbt();
                    var7.put("pages", this.pages);
                } else {
                    this.item.putSubNbt("pages", this.pages);
                }

                String var8 = "MC|BEdit";
                if (var1) {
                    var8 = "MC|BSign";
                    this.item.putSubNbt("author", new NbtString("author", this.reader.getUsername()));
                    this.item.putSubNbt("title", new NbtString("title", this.title.trim()));
                    this.item.id = Item.WRITTEN_BOOK.id;
                }

                ByteArrayOutputStream var3 = new ByteArrayOutputStream();
                DataOutputStream var4 = new DataOutputStream(var3);

                try {
                    Packet.writeStack(this.item, var4);
                    this.client.method_2960().sendPacket(new CustomPayloadC2SPacket(var8, var3.toByteArray()));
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
                this.client.setScreen(null);
                this.method_1137(false);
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
                this.method_1137(true);
                this.client.setScreen(null);
            } else if (var1.id == 4 && this.signing) {
                this.signing = false;
            }

            this.updateButtons();
        }
    }

    private void appendNewPage() {
        if (this.pages != null && this.pages.size() < 50) {
            this.pages.addItem(new NbtString("" + (this.totalPages + 1), ""));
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
        switch (var1) {
            case '\u0016':
                this.writeText(Screen.getClipboard());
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
                if (this.title.length() > 0) {
                    this.title = this.title.substring(0, this.title.length() - 1);
                    this.updateButtons();
                }

                return;
            case 28:
                if (this.title.length() > 0) {
                    this.method_1137(true);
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
        if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
            NbtString var1 = (NbtString)this.pages.getItem(this.currentPage);
            return var1.toString();
        } else {
            return "";
        }
    }

    private void setPageContent(String var1) {
        if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
            NbtString var2 = (NbtString)this.pages.getItem(this.currentPage);
            var2.value = var1;
            this.dirty = true;
        }
    }

    private void writeText(String var1) {
        String var2 = this.getCurrentPageContent();
        String var3 = var2 + var1;
        int var4 = this.textRenderer.getHeightSplit(var3 + "" + Formatting.BLACK + "_", 118);
        if (var4 <= 118 && var3.length() < 256) {
            this.setPageContent(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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

            String var7 = I18n.method_5933("book.editTitle");
            int var8 = this.textRenderer.getStringWidth(var7);
            this.textRenderer.draw(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
            int var9 = this.textRenderer.getStringWidth(var6);
            this.textRenderer.draw(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
            Serializable var10 = String.format(I18n.method_5933("book.byAuthor"), this.reader.getUsername());
            int var11 = this.textRenderer.getStringWidth(var10);
            this.textRenderer.draw(Formatting.DARK_GRAY + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = I18n.method_5933("book.finalizeWarning");
            this.textRenderer.drawTrimmed(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var13 = String.format(I18n.method_5933("book.pageIndicator"), this.currentPage + 1, this.totalPages);
            String var14 = "";
            if (this.pages != null && this.currentPage >= 0 && this.currentPage < this.pages.size()) {
                NbtString var15 = (NbtString)this.pages.getItem(this.currentPage);
                var14 = var15.toString();
            }

            if (this.writeable) {
                if (this.textRenderer.isRightToLeft()) {
                    var14 = var14 + "_";
                } else if (this.tickCounter / 6 % 2 == 0) {
                    var14 = var14 + "" + Formatting.BLACK + "_";
                } else {
                    var14 = var14 + "" + Formatting.GRAY + "_";
                }
            }

            int var16 = this.textRenderer.getStringWidth(var13);
            this.textRenderer.draw(var13, var4 - var16 + this.pageWidth - 44, var5 + 16, 0);
            this.textRenderer.drawTrimmed(var14, var4 + 36, var5 + 16 + 16, 116, 0);
        }

        super.render(var1, var2, var3);
    }
}

