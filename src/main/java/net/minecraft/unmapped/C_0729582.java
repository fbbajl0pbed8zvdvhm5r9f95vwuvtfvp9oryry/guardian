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
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_0729582 extends Screen {
    public static final Identifier f_5276970 = new Identifier("textures/gui/book.png");
    private final List<String> f_4641767;
    private int f_7070084;
    private List<Text> f_0663190 = Collections.emptyList();
    private int f_0570116 = -1;
    private C_7331599 f_9253208;
    private C_7331599 f_1016233;

    public C_0729582(ItemStack itemStack) {
        this.f_4641767 = m_2197866(itemStack);
    }

    private static List<String> m_2197866(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound == null) {
            return ImmutableList.of();
        }

        if (!WrittenBookItem.isValid(nbtCompound)) {
            return ImmutableList.of(Formatting.DARK_RED + "* Invalid book tag *");
        }

        NbtList nbtList = nbtCompound.getList("pages", 8).copy();
        Builder<String> builder = ImmutableList.builder();

        for (int i = 0; i < nbtList.size(); i++) {
            builder.add(nbtList.getString(i));
        }

        return builder.build();
    }

    @Override
    protected void init() {
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 200, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.minecraft.openScreen(null);
            }
        });
        int i = (this.width - 192) / 2;
        int j = 2;
        this.f_9253208 = this.addButton(new C_7331599(1, i + 116, 159, true) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.m_6756277();
            }
        });
        this.f_1016233 = this.addButton(new C_7331599(2, i + 43, 159, false) {
            @Override
            public void click(double d, double e) {
                C_0729582.this.m_5068666();
            }
        });
        this.m_8821732();
    }

    private int m_9937619() {
        return this.f_4641767.size();
    }

    private String m_4473674() {
        return this.f_7070084 >= 0 && this.f_7070084 < this.f_4641767.size() ? this.f_4641767.get(this.f_7070084) : "";
    }

    private void m_5068666() {
        if (this.f_7070084 > 0) {
            this.f_7070084--;
        }

        this.m_8821732();
    }

    private void m_6756277() {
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
        String string = I18n.translate("book.pageIndicator", this.f_7070084 + 1, this.m_9937619());
        if (this.f_0570116 != this.f_7070084) {
            Text text = m_7588808(this.m_4473674());
            this.f_0663190 = TextRenderUtils.wrapText(text, 114, this.textRenderer, true, true);
        }

        this.f_0570116 = this.f_7070084;
        int m = this.m_1352430(string);
        this.textRenderer.draw(string, k - m + 192 - 44, 18.0F, 0);
        int n = Math.min(128 / this.textRenderer.fontHeight, this.f_0663190.size());

        for (int o = 0; o < n; o++) {
            Text text2 = this.f_0663190.get(o);
            this.textRenderer.draw(text2.getFormattedString(), k + 36, 32 + o * this.textRenderer.fontHeight, 0);
        }

        Text text3 = this.m_0614028(i, j);
        if (text3 != null) {
            this.renderTextHoverEffect(text3, i, j);
        }

        super.render(i, j, f);
    }

    private static Text m_7588808(String string) {
        try {
            Text text = Text.Serializer.fromJson(string);
            if (text != null) {
                return text;
            }
        } catch (JsonParseException var2) {
        }

        return new LiteralText(string);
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
                if (i >= 0 && i < this.m_9937619() && i != this.f_7070084) {
                    this.f_7070084 = i;
                    this.m_8821732();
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
    public Text m_0614028(double d, double e) {
        if (this.f_0663190 == null) {
            return null;
        }

        int i = MathHelper.floor(d - (this.width - 192) / 2 - 36.0);
        int j = MathHelper.floor(e - 2.0 - 16.0 - 16.0);
        if (i >= 0 && j >= 0) {
            int k = Math.min(128 / this.textRenderer.fontHeight, this.f_0663190.size());
            if (i <= 114 && j < this.minecraft.textRenderer.fontHeight * k + k) {
                int l = j / this.minecraft.textRenderer.fontHeight;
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
}

