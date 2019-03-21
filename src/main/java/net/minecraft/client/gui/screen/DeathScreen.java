package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class DeathScreen extends Screen {
    private int ticksSinceDeath;
    private final Text text;
    private final boolean f_56397661;

    public DeathScreen(@Nullable Text text, boolean bl) {
        super(new TranslatableText(bl ? "deathScreen.title.hardcore" : "deathScreen.title"));
        this.text = text;
        this.f_56397661 = bl;
    }

    @Override
    protected void init() {
        this.ticksSinceDeath = 0;
        String string;
        String string2;
        if (this.f_56397661) {
            string = I18n.translate("deathScreen.spectate");
            string2 = I18n.translate("deathScreen." + (this.minecraft.isIntegratedServerRunning() ? "deleteWorld" : "leaveServer"));
        } else {
            string = I18n.translate("deathScreen.respawn");
            string2 = I18n.translate("deathScreen.titleScreen");
        }

        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 72, 200, 20, string, c_01559903x -> {
            this.minecraft.player.respawn();
            this.minecraft.openScreen(null);
        }));
        C_01559903 c_01559903 = this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                this.height / 4 + 96,
                200,
                20,
                string2,
                c_01559903x -> {
                    if (this.f_56397661) {
                        this.minecraft.openScreen(new TitleScreen());
                    } else {
                        ConfirmScreen confirmScreen = new ConfirmScreen(
                            this,
                            new TranslatableText("deathScreen.quit.confirm"),
                            new LiteralText(""),
                            I18n.translate("deathScreen.titleScreen"),
                            I18n.translate("deathScreen.respawn"),
                            0
                        );
                        this.minecraft.openScreen(confirmScreen);
                        confirmScreen.disableButtons(20);
                    }
                }
            )
        );
        if (!this.f_56397661 && this.minecraft.getSession() == null) {
            c_01559903.active = false;
        }

        for (ButtonWidget buttonWidget : this.buttons) {
            buttonWidget.active = false;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 31102009) {
            super.confirmResult(bl, i);
        } else if (bl) {
            if (this.minecraft.world != null) {
                this.minecraft.world.disconnect();
            }

            this.minecraft.m_62273487(new GenericDirtMessageScreen(new TranslatableText("menu.savingLevel")));
            this.minecraft.openScreen(new TitleScreen());
        } else {
            this.minecraft.player.respawn();
            this.minecraft.openScreen(null);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.fillGradient(0, 0, this.width, this.height, 1615855616, -1602211792);
        GlStateManager.pushMatrix();
        GlStateManager.scale(2.0F, 2.0F, 2.0F);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2 / 2, 30, 16777215);
        GlStateManager.popMatrix();
        if (this.text != null) {
            this.drawCenteredString(this.textRenderer, this.text.getFormattedString(), this.width / 2, 85, 16777215);
        }

        this.drawCenteredString(
            this.textRenderer, I18n.translate("deathScreen.score") + ": " + Formatting.YELLOW + this.minecraft.player.getScore(), this.width / 2, 100, 16777215
        );
        if (this.text != null && j > 85 && j < 85 + 9) {
            Text text = this.getHoverText(i);
            if (text != null && text.getStyle().getHoverEvent() != null) {
                this.renderTextHoverEffect(text, i, j);
            }
        }

        super.render(i, j, f);
    }

    @Nullable
    public Text getHoverText(int i) {
        if (this.text == null) {
            return null;
        }

        int j = this.minecraft.textRenderer.getWidth(this.text.getFormattedString());
        int k = this.width / 2 - j / 2;
        int l = this.width / 2 + j / 2;
        int m = k;
        if (i >= k && i <= l) {
            for (Text text : this.text) {
                m += this.minecraft.textRenderer.getWidth(TextRenderUtils.prepareText(text.getContent(), false));
                if (m > i) {
                    return text;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.text != null && e > 85.0 && e < 85 + 9) {
            Text text = this.getHoverText((int)d);
            if (text != null && text.getStyle().getClickEvent() != null && text.getStyle().getClickEvent().getAction() == ClickEvent.Action.OPEN_URL) {
                this.handleClickEvent(text);
                return false;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticksSinceDeath++;
        if (this.ticksSinceDeath == 20) {
            for (ButtonWidget buttonWidget : this.buttons) {
                buttonWidget.active = true;
            }
        }
    }
}

