package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DeathScreen extends Screen {
    private int ticksSinceDeath;

    @Override
    public void init() {
        this.buttons.clear();
        if (this.mc.world.getLevelProperties().isHardcore()) {
            if (this.mc.isIntegratedServerRunning()) {
                this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96, CommonI18n.translate("deathScreen.deleteWorld")));
            } else {
                this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96, CommonI18n.translate("deathScreen.leaveServer")));
            }
        } else {
            this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 72, CommonI18n.translate("deathScreen.respawn")));
            this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, this.height / 4 + 96, CommonI18n.translate("deathScreen.titleScreen")));
            if (this.mc.session == null) {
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
            case 1:
                this.mc.playerEntity.requestRespawn();
                this.mc.openScreen(null);
                break;
            case 2:
                this.mc.world.disconnect();
                this.mc.connect(null);
                this.mc.openScreen(new TitleScreen());
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.fillGradient(0, 0, this.width, this.height, 1615855616, -1602211792);
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        boolean var4 = this.mc.world.getLevelProperties().isHardcore();
        String var5 = var4 ? CommonI18n.translate("deathScreen.title.hardcore") : CommonI18n.translate("deathScreen.title");
        this.drawCenteredString(this.textRenderer, var5, this.width / 2 / 2, 30, 16777215);
        GL11.glPopMatrix();
        if (var4) {
            this.drawCenteredString(this.textRenderer, CommonI18n.translate("deathScreen.hardcoreInfo"), this.width / 2, 144, 16777215);
        }

        this.drawCenteredString(
            this.textRenderer,
            CommonI18n.translate("deathScreen.score") + ": " + Formatting.YELLOW + this.mc.playerEntity.getScore(),
            this.width / 2,
            100,
            16777215
        );
        super.render(var1, var2, var3);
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
            for (ButtonWidget var2 : this.buttons) {
                var2.active = true;
            }
        }
    }
}

