package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DeathScreen extends Screen implements IdentifiableBooleanConsumer {
    private int ticksSinceDeath;
    private boolean isHardcore = false;

    @Override
    public void init() {
        this.buttons.clear();
        if (this.minecraft.world.getLevelProperties().isHardcore()) {
            if (this.minecraft.isIntegratedServerRunning()) {
                this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96, I18n.translate("deathScreen.deleteWorld")));
            } else {
                this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96, I18n.translate("deathScreen.leaveServer")));
            }
        } else {
            this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 72, I18n.translate("deathScreen.respawn")));
            this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96, I18n.translate("deathScreen.titleScreen")));
            if (this.minecraft.getSession() == null) {
                ((ButtonWidget)this.buttons.get(1)).active = false;
            }
        }

        for (ButtonWidget var2 : this.buttons) {
            var2.active = false;
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.minecraft.field_3805.requestRespawn();
                this.minecraft.setScreen(null);
                break;
            case 1:
                ConfirmScreen var2 = new ConfirmScreen(
                    this, I18n.translate("deathScreen.quit.confirm"), "", I18n.translate("deathScreen.titleScreen"), I18n.translate("deathScreen.respawn"), 0
                );
                this.minecraft.setScreen(var2);
                var2.disableButtons(20);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.minecraft.world.disconnect();
            this.minecraft.connect(null);
            this.minecraft.setScreen(new TitleScreen());
        } else {
            this.minecraft.field_3805.requestRespawn();
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.fillGradient(0, 0, this.width, this.height, 1615855616, -1602211792);
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        boolean var4 = this.minecraft.world.getLevelProperties().isHardcore();
        String var5 = var4 ? I18n.translate("deathScreen.title.hardcore") : I18n.translate("deathScreen.title");
        this.drawCenteredString(this.font, var5, this.width / 2 / 2, 30, 16777215);
        GL11.glPopMatrix();
        if (var4) {
            this.drawCenteredString(this.font, I18n.translate("deathScreen.hardcoreInfo"), this.width / 2, 144, 16777215);
        }

        this.drawCenteredString(
            this.font, I18n.translate("deathScreen.score") + ": " + Formatting.YELLOW + this.minecraft.field_3805.getScore(), this.width / 2, 100, 16777215
        );
        super.render(var1, var2, var3);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticksSinceDeath++;
        if (this.ticksSinceDeath == 20) {
            for (ButtonWidget var2 : this.buttons) {
                var2.active = true;
            }
        }
    }
}

