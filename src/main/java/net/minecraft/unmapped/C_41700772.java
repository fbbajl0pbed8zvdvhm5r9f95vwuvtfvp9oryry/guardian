package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_41700772 extends Screen {
    public static final C_41700772.C_45919617 f_62859221 = new C_41700772.C_45919617() {
        @Override
        public int m_51779022() {
            return 0;
        }

        @Override
        public Text m_00153750(int i) {
            return new LiteralText("");
        }
    };
    public static final Identifier f_23010677 = new Identifier("textures/gui/book.png");
    private C_41700772.C_45919617 f_63151065;
    private int f_81702001;
    private List<Text> f_96244814 = Collections.emptyList();
    private int f_25924130 = -1;
    private C_62213745 f_59668411;
    private C_62213745 f_76739070;

    public C_41700772(C_41700772.C_45919617 c_45919617) {
        this.f_63151065 = c_45919617;
    }

    public C_41700772() {
        this(f_62859221);
    }

    public void m_62110403(C_41700772.C_45919617 c_45919617) {
        this.f_63151065 = c_45919617;
        this.f_81702001 = MathHelper.clamp(this.f_81702001, 0, c_45919617.m_51779022());
        this.m_92245032();
        this.f_25924130 = -1;
    }

    public boolean m_81929277(int i) {
        int j = MathHelper.clamp(i, 0, this.f_63151065.m_51779022() - 1);
        if (j != this.f_81702001) {
            this.f_81702001 = j;
            this.m_92245032();
            this.f_25924130 = -1;
            return true;
        } else {
            return false;
        }
    }

    protected boolean m_70739960(int i) {
        return this.m_81929277(i);
    }

    @Override
    protected void init() {
        this.m_84877155();
        this.m_53597607();
    }

    protected void m_84877155() {
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 200, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_41700772.this.minecraft.openScreen(null);
            }
        });
    }

    protected void m_53597607() {
        int i = (this.width - 192) / 2;
        int j = 2;
        this.f_59668411 = this.addButton(new C_62213745(1, i + 116, 159, true) {
            @Override
            public void click(double d, double e) {
                C_41700772.this.m_52182346();
            }

            @Override
            public void playClickSound(SoundManager soundManager) {
                C_41700772.this.m_30496038();
            }
        });
        this.f_76739070 = this.addButton(new C_62213745(2, i + 43, 159, false) {
            @Override
            public void click(double d, double e) {
                C_41700772.this.m_35072391();
            }

            @Override
            public void playClickSound(SoundManager soundManager) {
                C_41700772.this.m_30496038();
            }
        });
        this.m_92245032();
    }

    private int m_37317148() {
        return this.f_63151065.m_51779022();
    }

    protected void m_35072391() {
        if (this.f_81702001 > 0) {
            this.f_81702001--;
        }

        this.m_92245032();
    }

    protected void m_52182346() {
        if (this.f_81702001 < this.m_37317148() - 1) {
            this.f_81702001++;
        }

        this.m_92245032();
    }

    private void m_92245032() {
        this.f_59668411.visible = this.f_81702001 < this.m_37317148() - 1;
        this.f_76739070.visible = this.f_81702001 > 0;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        switch (i) {
            case 266:
                this.f_76739070.click(0.0, 0.0);
                return true;
            case 267:
                this.f_59668411.click(0.0, 0.0);
                return true;
            default:
                return false;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_23010677);
        int k = (this.width - 192) / 2;
        int l = 2;
        this.drawTexture(k, 2, 0, 0, 192, 192);
        String string = I18n.translate("book.pageIndicator", this.f_81702001 + 1, Math.max(this.m_37317148(), 1));
        if (this.f_25924130 != this.f_81702001) {
            Text text = this.f_63151065.m_40744892(this.f_81702001);
            this.f_96244814 = TextRenderUtils.wrapText(text, 114, this.textRenderer, true, true);
        }

        this.f_25924130 = this.f_81702001;
        int m = this.m_02430482(string);
        this.textRenderer.draw(string, k - m + 192 - 44, 18.0F, 0);
        int n = Math.min(128 / 9, this.f_96244814.size());

        for (int o = 0; o < n; o++) {
            Text text2 = this.f_96244814.get(o);
            this.textRenderer.draw(text2.getFormattedString(), k + 36, 32 + o * 9, 0);
        }

        Text text3 = this.m_25196155(i, j);
        if (text3 != null) {
            this.renderTextHoverEffect(text3, i, j);
        }

        super.render(i, j, f);
    }

    private int m_02430482(String string) {
        return this.textRenderer.getWidth(this.textRenderer.isBidirectional() ? this.textRenderer.bidirectionalShaping(string) : string);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            Text text = this.m_25196155(d, e);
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
                return this.m_70739960(i);
            } catch (Exception var5) {
                return false;
            }
        } else {
            boolean bl = super.handleClickEvent(text);
            if (bl && clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                this.minecraft.openScreen(null);
            }

            return bl;
        }
    }

    @Nullable
    public Text m_25196155(double d, double e) {
        if (this.f_96244814 == null) {
            return null;
        }

        int i = MathHelper.floor(d - (this.width - 192) / 2 - 36.0);
        int j = MathHelper.floor(e - 2.0 - 30.0);
        if (i >= 0 && j >= 0) {
            int k = Math.min(128 / 9, this.f_96244814.size());
            if (i <= 114 && j < 9 * k + k) {
                int l = j / 9;
                if (l >= 0 && l < this.f_96244814.size()) {
                    Text text = this.f_96244814.get(l);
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

    public static List<String> m_11104815(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("pages", 8).copy();
        Builder<String> builder = ImmutableList.builder();

        for (int i = 0; i < nbtList.size(); i++) {
            builder.add(nbtList.getString(i));
        }

        return builder.build();
    }

    protected void m_30496038() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
    }

    @Environment(EnvType.CLIENT)
    public static class C_25917036 implements C_41700772.C_45919617 {
        private final List<String> f_57718271;

        public C_25917036(ItemStack itemStack) {
            this.f_57718271 = m_43320186(itemStack);
        }

        private static List<String> m_43320186(ItemStack itemStack) {
            NbtCompound nbtCompound = itemStack.getNbt();
            return nbtCompound != null ? C_41700772.m_11104815(nbtCompound) : ImmutableList.of();
        }

        @Override
        public int m_51779022() {
            return this.f_57718271.size();
        }

        @Override
        public Text m_00153750(int i) {
            return new LiteralText(this.f_57718271.get(i));
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_45919617 {
        int m_51779022();

        Text m_00153750(int i);

        default Text m_40744892(int i) {
            return i >= 0 && i < this.m_51779022() ? this.m_00153750(i) : new LiteralText("");
        }

        static C_41700772.C_45919617 m_37701800(ItemStack itemStack) {
            Item item = itemStack.getItem();
            if (item == Items.WRITTEN_BOOK) {
                return new C_41700772.C_57142380(itemStack);
            } else {
                return item == Items.WRITABLE_BOOK ? new C_41700772.C_25917036(itemStack) : C_41700772.f_62859221;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_57142380 implements C_41700772.C_45919617 {
        private final List<String> f_81675104;

        public C_57142380(ItemStack itemStack) {
            this.f_81675104 = m_89095664(itemStack);
        }

        private static List<String> m_89095664(ItemStack itemStack) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null) {
                return WrittenBookItem.isValid(nbtCompound)
                    ? C_41700772.m_11104815(nbtCompound)
                    : ImmutableList.of(Formatting.DARK_RED + "* Invalid book tag *");
            } else {
                return ImmutableList.of();
            }
        }

        @Override
        public int m_51779022() {
            return this.f_81675104.size();
        }

        @Override
        public Text m_00153750(int i) {
            String string = this.f_81675104.get(i);

            try {
                Text text = Text.Serializer.fromJson(string);
                if (text != null) {
                    return text;
                }
            } catch (JsonParseException var4) {
            }

            return new LiteralText(string);
        }
    }
}

