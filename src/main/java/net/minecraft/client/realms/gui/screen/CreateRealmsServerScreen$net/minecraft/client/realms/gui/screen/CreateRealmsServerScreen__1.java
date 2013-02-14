package net.minecraft.client.realms.gui.screen.CreateRealmsServerScreen$net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsWorldLocationsValueObject;
import net.minecraft.client.realms.gui.screen.CreateRealmsServerScreen;

@Environment(EnvType.CLIENT)
class CreateRealmsServerScreen__1 extends Thread {
    CreateRealmsServerScreen__1(CreateRealmsServerScreen var1) {
        this.f_8612975 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsClient var1 = new RealmsClient(CreateRealmsServerScreen.m_7870104(this.f_8612975).session.id);
            RealmsWorldLocationsValueObject var2 = var1.getWorldsLocation();
            if (var2.locations != null) {
                CreateRealmsServerScreen.m_8009640(this.f_8612975, var2.locations);
                CreateRealmsServerScreen.m_7976553(this.f_8612975, var2.suggestion);
                CreateRealmsServerScreen.m_2853341(this.f_8612975)
                    .add(
                        new ButtonWidget(
                            CreateRealmsServerScreen.m_5508725(),
                            this.f_8612975.width / 2 - 100,
                            135,
                            CreateRealmsServerScreen.m_3390550(this.f_8612975).locationName
                        )
                    );
            }
        } catch (RealmsException var3) {
        } catch (IOException var4) {
        }
    }
}

