package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsWorldLocationsValueObject;

@Environment(EnvType.CLIENT)
class CreateRealmsServerScreen__44200288 extends Thread {
    CreateRealmsServerScreen__44200288(CreateRealmsServerScreen var1) {
        this.f_83778618 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsClient var1 = new RealmsClient(CreateRealmsServerScreen.m_40933068(this.f_83778618).session.id);
            RealmsWorldLocationsValueObject var2 = var1.getWorldsLocation();
            if (var2.locations != null) {
                CreateRealmsServerScreen.m_89269042(this.f_83778618, var2.locations);
                CreateRealmsServerScreen.m_66870506(this.f_83778618, var2.suggestion);
                CreateRealmsServerScreen.m_23511821(this.f_83778618)
                    .add(
                        new ButtonWidget(
                            CreateRealmsServerScreen.m_17967668(),
                            this.f_83778618.width / 2 - 100,
                            135,
                            CreateRealmsServerScreen.m_36068802(this.f_83778618).name
                        )
                    );
            }
        } catch (RealmsException var3) {
        } catch (IOException var4) {
        }
    }
}

