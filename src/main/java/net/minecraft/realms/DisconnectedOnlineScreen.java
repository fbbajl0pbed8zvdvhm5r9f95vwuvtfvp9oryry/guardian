package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedOnlineScreen extends RealmsScreen {
    private String f_63505135;
    private Text f_70135574;
    private List f_68270794;
    private final RealmsScreen f_42016232;

    public DisconnectedOnlineScreen(RealmsScreen var1, String var2, Text var3) {
        this.f_42016232 = var1;
        this.f_63505135 = translate(var2);
        this.f_70135574 = var3;
    }

    @Override
    public void init() {
        this.clear();
        this.addButton(newButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 12, translate("gui.back")));
        this.f_68270794 = this.wrapLines(this.f_70135574.getFormattedString(), this.getWidth() - 50);
    }

    @Override
    public void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            Realms.setScreen(this.f_42016232);
        }
    }

    @Override
    public void buttonClicked(RealmsButton var1) {
        if (var1.getId() == 0) {
            Realms.setScreen(this.f_42016232);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.f_63505135, this.getWidth() / 2, this.getHeight() / 2 - 50, 11184810);
        int var4 = this.getHeight() / 2 - 30;
        if (this.f_68270794 != null) {
            for (String var6 : this.f_68270794) {
                this.drawCenteredString(var6, this.getWidth() / 2, var4, 16777215);
                var4 += this.getFontHeight();
            }
        }

        super.render(var1, var2, var3);
    }
}

