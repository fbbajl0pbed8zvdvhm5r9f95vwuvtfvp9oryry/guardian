package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServerAddress;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_67805678 extends RealmsScreen {
    private static final Logger f_67847423 = LogManager.getLogger();
    private final RealmsScreen f_35944559;
    private final RealmsServerAddress f_55723930;
    private final ReentrantLock f_56487965;

    public C_67805678(RealmsScreen realmsScreen, RealmsServerAddress realmsServerAddress, ReentrantLock reentrantLock) {
        this.f_35944559 = realmsScreen;
        this.f_55723930 = realmsServerAddress;
        this.f_56487965 = reentrantLock;
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        try {
            if (!bl) {
                Realms.setScreen(this.f_35944559);
            } else {
                try {
                    Realms.m_59345816(this.f_55723930.f_78514123, this.f_55723930.f_78890612).thenRun(() -> {
                        C_27571446 c_27571446 = new C_27571446(this.f_35944559, new C_04226737.C_02399476(this.f_35944559, this.f_55723930));
                        c_27571446.m_62318470();
                        Realms.setScreen(c_27571446);
                    }).exceptionally(throwable -> {
                        Realms.removeServerPack();
                        f_67847423.error(throwable);
                        Realms.setScreen(new C_16896441("Failed to download resource pack!", this.f_35944559));
                        return null;
                    });
                } catch (Exception exception) {
                    Realms.removeServerPack();
                    f_67847423.error(exception);
                    Realms.setScreen(new C_16896441("Failed to download resource pack!", this.f_35944559));
                }
            }
        } finally {
            if (this.f_56487965 != null && this.f_56487965.isHeldByCurrentThread()) {
                this.f_56487965.unlock();
            }
        }
    }
}

