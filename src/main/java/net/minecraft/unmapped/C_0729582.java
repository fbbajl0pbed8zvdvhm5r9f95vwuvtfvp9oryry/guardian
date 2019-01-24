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
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_0729582 extends Screen {
    public static final C_0729582.C_6940260 f_1104380 = new C_0729582.C_6940260() {
        @Override
        public int m_8441939() {
            return 0;
        }

        @Override
        public Text m_4350791(int i) {
            return new LiteralText("");
        }
    };
    public static final Identifier f_5276970 = new Identifier("textures/gui/book.png");
    private C_0729582.C_6940260 f_7136897;
    private int f_7070084;
    private List<Text> f_0663190 = Collections.emptyList();
    private int f_0570116 = -1;
    private C_7331599 f_9253208;
    private C_7331599 f_1016233;

    public C_0729582(C_0729582.C_6940260 c_6940260) {
        this.f_7136897 = c_6940260;
    }

    public C_0729582() {
        this(f_1104380);
    }

    public void m_0129542(C_0729582.C_6940260 c_6940260) {
        this.f_7136897 = c_6940260;
        this.f_7070084 = MathHelper.clamp(this.f_7070084, 0, c_6940260.m_8441939());
        this.m_8821732();
        this.f_0570116 = -1;
    }

    public boolean m_4686138(int i) {
        int j = MathHelper.clamp(i, 0, this.f_7136897.m_8441939() - 1);
        if (j != this.f_7070084) {
            this.f_7070084 = j;
            this.m_8821732();
            this.f_0570116 = -1;
            return true;
        } else {
            return false;
        }
    }

    protected boolean m_7651182(int i) {
        return this.m_4686138(i);
    }

    @Override
    protected void init() {
        this.m_9521805();
        this.m_6529004();
    }

    protected void m_9521805() {
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 200, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.minecraft.openScreen(null);
            }
        });
    }

    protected void m_6529004() {
        int i = (this.width - 192) / 2;
        int j = 2;
        this.f_9253208 = this.addButton(new C_7331599(1, i + 116, 159, true) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.m_6756277();
            }

            @Override
            public void playClickSound(SoundManager soundManager) {
                C_0729582.this.m_2467892();
            }
        });
        this.f_1016233 = this.addButton(new C_7331599(2, i + 43, 159, false) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.m_5068666();
            }

            @Override
            public void playClickSound(SoundManager soundManager) {
                C_0729582.this.m_2467892();
            }
        });
        this.m_8821732();
    }

    private int m_9937619() {
        return this.f_7136897.m_8441939();
    }

    protected void m_5068666() {
        if (this.f_7070084 > 0) {
            this.f_7070084--;
        }

        this.m_8821732();
    }

    protected void m_6756277() {
        if (this.f_7070084 < this.m_9937619() - 1) {
            this.f_7070084++;
        }

        this.m_8821732();
    }

    private void m_8821732() {
        this.f_9253208.visible = this.f_7070084 < this.m_9937619() - 1;
        this.f_1016233.visible = this.f_7070084 > 0;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        switch (i) {
            case 266:
                this.f_1016233.click(0.0, 0.0);
                return true;
            case 267:
                this.f_9253208.click(0.0, 0.0);
                return true;
            default:
                return false;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_5276970);
        int k = (this.width - 192) / 2;
        int l = 2;
        this.drawTexture(k, 2, 0, 0, 192, 192);
        String string = I18n.translate("book.pageIndicator", this.f_7070084 + 1, Math.max(this.m_9937619(), 1));
        if (this.f_0570116 != this.f_7070084) {
            Text text = this.f_7136897.m_0373123(this.f_7070084);
            this.f_0663190 = TextRenderUtils.wrapText(text, 114, this.textRenderer, true, true);
        }

        this.f_0570116 = this.f_7070084;
        int m = this.m_1352430(string);
        this.textRenderer.draw(string, k - m + 192 - 44, 18.0F, 0);
        int n = Math.min(128 / 9, this.f_0663190.size());

        for (int o = 0; o < n; o++) {
            Text text2 = this.f_0663190.get(o);
            this.textRenderer.draw(text2.getFormattedString(), k + 36, 32 + o * 9, 0);
        }

        Text text3 = this.m_0614028(i, j);
        if (text3 != null) {
            this.renderTextHoverEffect(text3, i, j);
        }

        super.render(i, j, f);
    }

    private int m_1352430(String string) {
        return this.textRenderer.getWidth(this.textRenderer.isBidirectional() ? this.textRenderer.bidirectionalShaping(string) : string);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            Text text = this.m_0614028(d, e);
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
                return this.m_7651182(i);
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
    public Text m_0614028(double d, double e) {
        if (this.f_0663190 == null) {
            return null;
        }

        int i = MathHelper.floor(d - (this.width - 192) / 2 - 36.0);
        int j = MathHelper.floor(e - 2.0 - 30.0);
        if (i >= 0 && j >= 0) {
            int k = Math.min(128 / 9, this.f_0663190.size());
            if (i <= 114 && j < 9 * k + k) {
                int l = j / 9;
                if (l >= 0 && l < this.f_0663190.size()) {
                    Text text = this.f_0663190.get(l);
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

    public static List<String> m_9311679(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("pages", 8).copy();
        Builder<String> builder = ImmutableList.builder();

        for (int i = 0; i < nbtList.size(); i++) {
            builder.add(nbtList.getString(i));
        }

        return builder.build();
    }

    protected void m_2467892() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.f_7289514, 1.0F));
    }

    @Environment(EnvType.CLIENT)
    public static class C_4164332 implements C_0729582.C_6940260 {
        private final List<String> f_0162806;

        public C_4164332(ItemStack itemStack) {
            this.f_0162806 = m_7126338(itemStack);
        }

        private static List<String> m_7126338(ItemStack itemStack) {
            NbtCompound nbtCompound = itemStack.getNbt();
            return nbtCompound != null ? C_0729582.m_9311679(nbtCompound) : ImmutableList.of();
        }

        @Override
        public int m_8441939() {
            return this.f_0162806.size();
        }

        @Override
        public Text m_4350791(int i) {
            return new LiteralText(this.f_0162806.get(i));
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_6940260 {
        int m_8441939();

        Text m_4350791(int i);

        default Text m_0373123(int i) {
            return i >= 0 && i < this.m_8441939() ? this.m_4350791(i) : new LiteralText("");
        }

        static C_0729582.C_6940260 m_4168331(ItemStack itemStack) {
            Item item = itemStack.getItem();
            if (item == Items.WRITTEN_BOOK) {
                return new C_0729582.C_9254112(itemStack);
            } else {
                return item == Items.WRITABLE_BOOK ? new C_0729582.C_4164332(itemStack) : C_0729582.f_1104380;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_9254112 implements C_0729582.C_6940260 {
        private final List<String> f_3532071;

        public C_9254112(ItemStack itemStack) {
            this.f_3532071 = m_3563940(itemStack);
        }

        private static List<String> m_3563940(ItemStack itemStack) {
            NbtCompound nbtCompound = itemStack.getNbt();
            return nbtCompound != null && WrittenBookItem.isValid(nbtCompound)
                ? C_0729582.m_9311679(nbtCompound)
                : ImmutableList.of(new TranslatableText("book.invalid.tag").setFormatting(Formatting.DARK_RED).getFormattedString());
        }

        @Override
        public int m_8441939() {
            return this.f_3532071.size();
        }

        @Override
        public Text m_4350791(int i) {
            String string = this.f_3532071.get(i);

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

