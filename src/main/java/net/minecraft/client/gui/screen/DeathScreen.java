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
    public void method_21947() {
        this.field_22537.clear();
        if (this.field_22534.world.getLevelProperties().isHardcore()) {
            if (this.field_22534.isIntegratedServerRunning()) {
                this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96, I18n.translate("deathScreen.deleteWorld")));
            } else {
                this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96, I18n.translate("deathScreen.leaveServer")));
            }
        } else {
            this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 72, I18n.translate("deathScreen.respawn")));
            this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96, I18n.translate("deathScreen.titleScreen")));
            if (this.field_22534.getSession() == null) {
                ((ButtonWidget)this.field_22537.get(1)).field_22511 = false;
            }
        }

        for (ButtonWidget var2 : this.field_22537) {
            var2.field_22511 = false;
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        switch (var1.id) {
            case 0:
                this.field_22534.field_3805.requestRespawn();
                this.field_22534.setScreen(null);
                break;
            case 1:
                ConfirmScreen var2 = new ConfirmScreen(
                    this, I18n.translate("deathScreen.quit.confirm"), "", I18n.translate("deathScreen.titleScreen"), I18n.translate("deathScreen.respawn"), 0
                );
                this.field_22534.setScreen(var2);
                var2.disableButtons(20);
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.field_22534.world.disconnect();
            this.field_22534.connect(null);
            this.field_22534.setScreen(new TitleScreen());
        } else {
            this.field_22534.field_3805.requestRespawn();
            this.field_22534.setScreen(null);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21879(0, 0, this.field_22535, this.field_22536, 1615855616, -1602211792);
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        boolean var4 = this.field_22534.world.getLevelProperties().isHardcore();
        String var5 = var4 ? I18n.translate("deathScreen.title.hardcore") : I18n.translate("deathScreen.title");
        this.method_21881(this.field_22540, var5, this.field_22535 / 2 / 2, 30, 16777215);
        GL11.glPopMatrix();
        if (var4) {
            this.method_21881(this.field_22540, I18n.translate("deathScreen.hardcoreInfo"), this.field_22535 / 2, 144, 16777215);
        }

        this.method_21881(
            this.field_22540,
            I18n.translate("deathScreen.score") + ": " + Formatting.YELLOW + this.field_22534.field_3805.getScore(),
            this.field_22535 / 2,
            100,
            16777215
        );
        super.method_21925(var1, var2, var3);
    }

    @Override
    public boolean method_21940() {
        return false;
    }

    @Override
    public void method_21936() {
        super.method_21936();
        this.ticksSinceDeath++;
        if (this.ticksSinceDeath == 20) {
            for (ButtonWidget var2 : this.field_22537) {
                var2.field_22511 = true;
            }
        }
    }
}

