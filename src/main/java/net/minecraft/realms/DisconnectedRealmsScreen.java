package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private final String title;
    private final Text rawMessage;
    private List<String> message;
    private final RealmsScreen parent;
    private int messageHeight;

    public DisconnectedRealmsScreen(RealmsScreen realmsScreen, String string, Text text) {
        this.parent = realmsScreen;
        this.title = m_05352511(string);
        this.rawMessage = text;
    }

    @Override
    public void init() {
        Realms.setConnectedToRealms(false);
        Realms.removeServerPack();
        Realms.m_58352341(this.title + ": " + this.rawMessage.getString());
        this.message = this.wrapLines(this.rawMessage.getFormattedString(), this.getWidth() - 50);
        this.messageHeight = this.message.size() * this.getFontHeight();
        this.addButton(
            new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() / 2 + this.messageHeight / 2 + this.getFontHeight(), m_05352511("gui.back")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(DisconnectedRealmsScreen.this.parent);
                }
            }
        );
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.parent);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.title, this.getWidth() / 2, this.getHeight() / 2 - this.messageHeight / 2 - this.getFontHeight() * 2, 11184810);
        int k = this.getHeight() / 2 - this.messageHeight / 2;
        if (this.message != null) {
            for (String string : this.message) {
                this.drawCenteredString(string, this.getWidth() / 2, k, 16777215);
                k += this.getFontHeight();
            }
        }

        super.render(i, j, f);
    }
}

