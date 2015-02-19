package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private String title;
    private Text rawMessage;
    private List<String> message;
    private final RealmsScreen parent;

    public DisconnectedRealmsScreen(RealmsScreen realmsScreen, String string, Text text) {
        this.parent = realmsScreen;
        this.title = translate(string);
        this.rawMessage = text;
    }

    @Override
    public void init() {
        Realms.setConnectedToRealms(false);
        this.clear();
        this.addButton(newButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 12, translate("gui.back")));
        this.message = this.wrapLines(this.rawMessage.getFormattedString(), this.getWidth() - 50);
    }

    @Override
    public void keyPressed(char c, int i) {
        if (i == 1) {
            Realms.setScreen(this.parent);
        }
    }

    @Override
    public void buttonClicked(RealmsButton realmsButton) {
        if (realmsButton.getId() == 0) {
            Realms.setScreen(this.parent);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.title, this.getWidth() / 2, this.getHeight() / 2 - 50, 11184810);
        int k = this.getHeight() / 2 - 30;
        if (this.message != null) {
            for (String string : this.message) {
                this.drawCenteredString(string, this.getWidth() / 2, k, 16777215);
                k += this.getFontHeight();
            }
        }

        super.render(i, j, f);
    }
}

