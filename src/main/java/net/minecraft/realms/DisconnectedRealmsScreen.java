package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private String title;
    private Text reason;
    private List<String> lines;
    private final RealmsScreen parent;

    public DisconnectedRealmsScreen(RealmsScreen realmsScreen, String string, Text text) {
        this.parent = realmsScreen;
        this.title = getLocalizedString(string);
        this.reason = text;
    }

    @Override
    public void init() {
        Realms.setConnectedToRealms(false);
        this.buttonsClear();
        this.buttonsAdd(newButton(0, this.width() / 2 - 100, this.height() / 4 + 120 + 12, getLocalizedString("gui.back")));
        this.lines = this.fontSplit(this.reason.asFormattedString(), this.width() - 50);
    }

    @Override
    public void keyPressed(char id, int code) {
        if (code == 1) {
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
    public void render(int mouseX, int mouseY, float tickDelta) {
        this.renderBackground();
        this.drawCenteredString(this.title, this.width() / 2, this.height() / 2 - 50, 11184810);
        int i = this.height() / 2 - 30;
        if (this.lines != null) {
            for (String string : this.lines) {
                this.drawCenteredString(string, this.width() / 2, i, 16777215);
                i += this.fontLineHeight();
            }
        }

        super.render(mouseX, mouseY, tickDelta);
    }
}

