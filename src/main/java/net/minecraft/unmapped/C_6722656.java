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
public class C_6722656 extends RealmsScreen {
    private static final Logger f_5343572 = LogManager.getLogger();
    private final RealmsScreen f_5392524;
    private final RealmsServerAddress f_5383991;
    private final ReentrantLock f_1756316;

    public C_6722656(RealmsScreen realmsScreen, RealmsServerAddress realmsServerAddress, ReentrantLock reentrantLock) {
        this.f_5392524 = realmsScreen;
        this.f_5383991 = realmsServerAddress;
        this.f_1756316 = reentrantLock;
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        try {
            if (!bl) {
                Realms.setScreen(this.f_5392524);
            } else {
                try {
                    Realms.downloadResourcePack(this.f_5383991.resourcePackUrl, this.f_5383991.resourcePackHash).thenRun(() -> {
                        C_9684604 c_9684604 = new C_9684604(this.f_5392524, new C_2995418.C_1950520(this.f_5392524, this.f_5383991));
                        c_9684604.m_6217948();
                        Realms.setScreen(c_9684604);
                    }).exceptionally(throwable -> {
                        Realms.clearResourcePack();
                        f_5343572.error(throwable);
                        Realms.setScreen(new C_2567058("Failed to download resource pack!", this.f_5392524));
                        return null;
                    });
                } catch (Exception exception) {
                    Realms.clearResourcePack();
                    f_5343572.error(exception);
                    Realms.setScreen(new C_2567058("Failed to download resource pack!", this.f_5392524));
                }
            }
        } finally {
            if (this.f_1756316 != null && this.f_1756316.isHeldByCurrentThread()) {
                this.f_1756316.unlock();
            }
        }
    }
}

