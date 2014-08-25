package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private String title;
    private Text rawMessage;
    private List message;
    private final RealmsScreen parent;

    public DisconnectedRealmsScreen(RealmsScreen var1, String var2, Text var3) {
        this.parent = var1;
        this.title = translate(var2);
        this.rawMessage = var3;
    }

    @Override
    public void init() {
        this.clear();
        this.addButton(newButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 12, translate("gui.back")));
        this.message = this.wrapLines(this.rawMessage.getFormattedString(), this.getWidth() - 50);
    }

    @Override
    public void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            Realms.setScreen(this.parent);
        }
    }

    @Override
    public void buttonClicked(RealmsButton var1) {
        if (var1.getId() == 0) {
            Realms.setScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.title, this.getWidth() / 2, this.getHeight() / 2 - 50, 11184810);
        int var4 = this.getHeight() / 2 - 30;
        if (this.message != null) {
            for (String var6 : this.message) {
                this.drawCenteredString(var6, this.getWidth() / 2, var4, 16777215);
                var4 += this.getFontHeight();
            }
        }

        super.render(var1, var2, var3);
    }
}

