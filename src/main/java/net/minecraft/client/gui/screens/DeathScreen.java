package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class DeathScreen extends Screen {
    private int delayTicker;
    private final Component causeOfDeath;
    private final boolean hardcore;

    public DeathScreen(@Nullable Component component, boolean bl) {
        super(new TranslatableComponent(bl ? "deathScreen.title.hardcore" : "deathScreen.title", new Object[0]));
        this.causeOfDeath = component;
        this.hardcore = bl;
    }

    protected void init() {
        this.delayTicker = 0;
        String string3;
        String string4;
        if (this.hardcore) {
            string3 = I18n.get("deathScreen.spectate");
            string4 = I18n.get("deathScreen." + (this.minecraft.isLocalServer() ? "deleteWorld" : "leaveServer"));
        } else {
            string3 = I18n.get("deathScreen.respawn");
            string4 = I18n.get("deathScreen.titleScreen");
        }

        this.addButton(new Button(this.width / 2 - 100, this.height / 4 + 72, 200, 20, string3, (buttonx) -> {
            this.minecraft.player.respawn();
            this.minecraft.setScreen((Screen)null);
        }));
        Button button = (Button)this.addButton(new Button(this.width / 2 - 100, this.height / 4 + 96, 200, 20, string4, (buttonx) -> {
            if (this.hardcore) {
                this.minecraft.setScreen(new TitleScreen());
            } else {
                ConfirmScreen confirmScreen = new ConfirmScreen(this::confirmResult, new TranslatableComponent("deathScreen.quit.confirm", new Object[0]), new TextComponent(""), I18n.get("deathScreen.titleScreen"), I18n.get("deathScreen.respawn"));
                this.minecraft.setScreen(confirmScreen);
                confirmScreen.setDelay(20);
            }
        }));
        if (!this.hardcore && this.minecraft.getUser() == null) {
            button.active = false;
        }

        AbstractWidget abstractWidget;
        for(Iterator var4 = this.buttons.iterator(); var4.hasNext(); abstractWidget.active = false) {
            abstractWidget = (AbstractWidget)var4.next();
        }

    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void confirmResult(boolean bl) {
        if (bl) {
            if (this.minecraft.level != null) {
                this.minecraft.level.disconnect();
            }

            this.minecraft.clearLevel(new GenericDirtMessageScreen(new TranslatableComponent("menu.savingLevel", new Object[0])));
            this.minecraft.setScreen(new TitleScreen());
        } else {
            this.minecraft.player.respawn();
            this.minecraft.setScreen((Screen)null);
        }

    }

    public void render(int i, int j, float f) {
        this.fillGradient(0, 0, this.width, this.height, 1615855616, -1602211792);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(2.0F, 2.0F, 2.0F);
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2 / 2, 30, 16777215);
        GlStateManager.popMatrix();
        if (this.causeOfDeath != null) {
            this.drawCenteredString(this.font, this.causeOfDeath.getColoredString(), this.width / 2, 85, 16777215);
        }

        this.drawCenteredString(this.font, I18n.get("deathScreen.score") + ": " + ChatFormatting.YELLOW + this.minecraft.player.getScore(), this.width / 2, 100, 16777215);
        if (this.causeOfDeath != null && j > 85) {
            this.font.getClass();
            if (j < 85 + 9) {
                Component component = this.getClickedComponentAt(i);
                if (component != null && component.getStyle().getHoverEvent() != null) {
                    this.renderComponentHoverEffect(component, i, j);
                }
            }
        }

        super.render(i, j, f);
    }

    @Nullable
    public Component getClickedComponentAt(int i) {
        if (this.causeOfDeath == null) {
            return null;
        } else {
            int j = this.minecraft.font.width(this.causeOfDeath.getColoredString());
            int k = this.width / 2 - j / 2;
            int l = this.width / 2 + j / 2;
            int m = k;
            if (i >= k && i <= l) {
                Iterator var6 = this.causeOfDeath.iterator();

                Component component;
                do {
                    if (!var6.hasNext()) {
                        return null;
                    }

                    component = (Component)var6.next();
                    m += this.minecraft.font.width(ComponentRenderUtils.stripColor(component.getContents(), false));
                } while(m <= i);

                return component;
            } else {
                return null;
            }
        }
    }

    public boolean mouseClicked(double d, double e, int i) {
        if (this.causeOfDeath != null && e > 85.0) {
            this.font.getClass();
            if (e < (double)(85 + 9)) {
                Component component = this.getClickedComponentAt((int)d);
                if (component != null && component.getStyle().getClickEvent() != null && component.getStyle().getClickEvent().getAction() == ClickEvent.Action.OPEN_URL) {
                    this.handleComponentClicked(component);
                    return false;
                }
            }
        }

        return super.mouseClicked(d, e, i);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public void tick() {
        super.tick();
        ++this.delayTicker;
        AbstractWidget abstractWidget;
        if (this.delayTicker == 20) {
            for(Iterator var1 = this.buttons.iterator(); var1.hasNext(); abstractWidget.active = true) {
                abstractWidget = (AbstractWidget)var1.next();
            }
        }

    }
}

