package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerAddress;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.dto.WorldTemplate;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsConfirmResultListener;
import net.minecraft.realms.RealmsConnect;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_2995418 {
    private static final Logger f_5318909 = LogManager.getLogger();

    private static void m_9511449(int i) {
        try {
            Thread.sleep(i * 1000);
        } catch (InterruptedException interruptedException) {
            f_5318909.error("", interruptedException);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_1476684 extends C_0169072 {
        private final RealmsServer f_7831202;
        private final C_0177623 f_8399160;

        public C_1476684(RealmsServer realmsServer, C_0177623 c_0177623) {
            this.f_7831202 = realmsServer;
            this.f_8399160 = c_0177623;
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.configure.world.closing"));
            C_5868496 c_5868496 = C_5868496.m_9436733();

            for (int i = 0; i < 25; i++) {
                if (this.m_4317854()) {
                    return;
                }

                try {
                    boolean bl = c_5868496.m_2760494(this.f_7831202.f_4106262);
                    if (bl) {
                        this.f_8399160.m_1248409();
                        this.f_7831202.state = RealmsServer.b.f_0240671;
                        Realms.setScreen(this.f_8399160);
                        break;
                    }
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Failed to close server", exception);
                    this.m_5055569("Failed to close the server");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_1950520 extends C_0169072 {
        private final RealmsConnect f_4794530;
        private final RealmsServerAddress f_4337308;

        public C_1950520(RealmsScreen realmsScreen, RealmsServerAddress realmsServerAddress) {
            this.f_4337308 = realmsServerAddress;
            this.f_4794530 = new RealmsConnect(realmsScreen);
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.connect.connecting"));
            net.minecraft.realms.RealmsServerAddress realmsServerAddress = net.minecraft.realms.RealmsServerAddress.parseString(this.f_4337308.address);
            this.f_4794530.connect(realmsServerAddress.getHost(), realmsServerAddress.getPort());
        }

        @Override
        public void m_8880024() {
            this.f_4794530.abort();
            Realms.clearResourcePack();
        }

        @Override
        public void m_1728608() {
            this.f_4794530.tick();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_1980755 extends C_0169072 {
        private final RealmsServer f_1324681;
        private final RealmsScreen f_0084669;
        private final C_6161043 f_6028176;
        private final ReentrantLock f_5737942;

        public C_1980755(C_6161043 c_6161043, RealmsScreen realmsScreen, RealmsServer realmsServer, ReentrantLock reentrantLock) {
            this.f_0084669 = realmsScreen;
            this.f_6028176 = c_6161043;
            this.f_1324681 = realmsServer;
            this.f_5737942 = reentrantLock;
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.connect.connecting"));
            C_5868496 c_5868496 = C_5868496.m_9436733();
            boolean bl = false;
            boolean bl2 = false;
            int i = 5;
            RealmsServerAddress realmsServerAddress = null;
            boolean bl3 = false;
            boolean bl4 = false;

            for (int j = 0; j < 40 && !this.m_4317854(); j++) {
                try {
                    realmsServerAddress = c_5868496.m_7140604(this.f_1324681.f_4106262);
                    bl = true;
                } catch (C_3507785 c_3507785) {
                    i = c_3507785.f_7971011;
                } catch (C_7267878 c_7267878) {
                    if (c_7267878.f_5778868 == 6002) {
                        bl3 = true;
                    } else if (c_7267878.f_5778868 == 6006) {
                        bl4 = true;
                    } else {
                        bl2 = true;
                        this.m_5055569(c_7267878.toString());
                        C_2995418.f_5318909.error("Couldn't connect to world", c_7267878);
                    }
                    break;
                } catch (IOException iOException) {
                    C_2995418.f_5318909.error("Couldn't parse response connecting to world", iOException);
                } catch (Exception exception) {
                    bl2 = true;
                    C_2995418.f_5318909.error("Couldn't connect to world", exception);
                    this.m_5055569(exception.getLocalizedMessage());
                    break;
                }

                if (bl) {
                    break;
                }

                this.m_8330471(i);
            }

            if (bl3) {
                Realms.setScreen(new C_2978502(this.f_0084669, this.f_6028176, this.f_1324681));
            } else if (bl4) {
                if (this.f_1324681.ownerUUID.equals(Realms.getUUID())) {
                    C_9597133 c_9597133 = new C_9597133(this.f_0084669, this.f_6028176, this.f_1324681.f_4106262);
                    if (this.f_1324681.worldType.equals(RealmsServer.c.f_8018306)) {
                        c_9597133.m_4162671(RealmsScreen.getLocalizedString("mco.brokenworld.minigame.title"));
                    }

                    Realms.setScreen(c_9597133);
                } else {
                    Realms.setScreen(
                        new C_2567058(
                            RealmsScreen.getLocalizedString("mco.brokenworld.nonowner.title"),
                            RealmsScreen.getLocalizedString("mco.brokenworld.nonowner.error"),
                            this.f_0084669
                        )
                    );
                }
            } else if (!this.m_4317854() && !bl2) {
                if (bl) {
                    if (realmsServerAddress.resourcePackUrl != null && realmsServerAddress.resourcePackHash != null) {
                        String string = RealmsScreen.getLocalizedString("mco.configure.world.resourcepack.question.line1");
                        String string2 = RealmsScreen.getLocalizedString("mco.configure.world.resourcepack.question.line2");
                        Realms.setScreen(
                            new C_3837996(
                                new C_6722656(this.f_0084669, realmsServerAddress, this.f_5737942), C_3837996.C_5246861.f_4400093, string, string2, true, 100
                            )
                        );
                    } else {
                        C_9684604 c_9684604 = new C_9684604(this.f_0084669, new C_2995418.C_1950520(this.f_0084669, realmsServerAddress));
                        c_9684604.m_6217948();
                        Realms.setScreen(c_9684604);
                    }
                } else {
                    this.m_5055569(RealmsScreen.getLocalizedString("mco.errorMessage.connectionFailure"));
                }
            }
        }

        private void m_8330471(int i) {
            try {
                Thread.sleep(i * 1000);
            } catch (InterruptedException interruptedException) {
                C_2995418.f_5318909.warn(interruptedException.getLocalizedMessage());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_2897596 extends C_0169072 {
        private final RealmsServer f_7324538;
        private final RealmsScreen f_1059827;
        private final boolean f_5622511;
        private final RealmsScreen f_5913239;

        public C_2897596(RealmsServer realmsServer, RealmsScreen realmsScreen, RealmsScreen realmsScreen2, boolean bl) {
            this.f_7324538 = realmsServer;
            this.f_1059827 = realmsScreen;
            this.f_5622511 = bl;
            this.f_5913239 = realmsScreen2;
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.configure.world.opening"));
            C_5868496 c_5868496 = C_5868496.m_9436733();

            for (int i = 0; i < 25; i++) {
                if (this.m_4317854()) {
                    return;
                }

                try {
                    boolean bl = c_5868496.m_4849798(this.f_7324538.f_4106262);
                    if (bl) {
                        if (this.f_1059827 instanceof C_0177623) {
                            ((C_0177623)this.f_1059827).m_1248409();
                        }

                        this.f_7324538.state = RealmsServer.b.f_1078129;
                        if (this.f_5622511) {
                            ((C_6161043)this.f_5913239).m_2946318(this.f_7324538, this.f_1059827);
                        } else {
                            Realms.setScreen(this.f_1059827);
                        }
                        break;
                    }
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Failed to open server", exception);
                    this.m_5055569("Failed to open the server");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_2933229 extends C_0169072 {
        private final long f_0683553;
        private final int f_7862341;
        private final RealmsScreen f_6494105;
        private final String f_0411423;

        public C_2933229(long l, int i, String string, RealmsScreen realmsScreen) {
            this.f_0683553 = l;
            this.f_7862341 = i;
            this.f_6494105 = realmsScreen;
            this.f_0411423 = string;
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.download.preparing"));
            C_5868496 c_5868496 = C_5868496.m_9436733();
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_4317854()) {
                        return;
                    }

                    WorldDownload worldDownload = c_5868496.m_6795326(this.f_0683553, this.f_7862341);
                    C_2995418.m_9511449(1);
                    if (this.m_4317854()) {
                        return;
                    }

                    Realms.setScreen(new C_3090157(this.f_6494105, worldDownload, this.f_0411423));
                    return;
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                    i++;
                } catch (C_7267878 c_7267878) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't download world data");
                    Realms.setScreen(new C_2567058(c_7267878, this.f_6494105));
                    return;
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't download world data", exception);
                    this.m_5055569(exception.getLocalizedMessage());
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_3288819 extends C_0169072 {
        private final long f_8491046;
        private final WorldTemplate f_4020616;
        private final C_0177623 f_8026554;

        public C_3288819(long l, WorldTemplate worldTemplate, C_0177623 c_0177623) {
            this.f_8491046 = l;
            this.f_4020616 = worldTemplate;
            this.f_8026554 = c_0177623;
        }

        @Override
        public void run() {
            C_5868496 c_5868496 = C_5868496.m_9436733();
            String string = RealmsScreen.getLocalizedString("mco.minigame.world.starting.screen.title");
            this.m_5873813(string);

            for (int i = 0; i < 25; i++) {
                try {
                    if (this.m_4317854()) {
                        return;
                    }

                    if (c_5868496.m_2488540(this.f_8491046, this.f_4020616.f_8570345)) {
                        Realms.setScreen(this.f_8026554);
                        break;
                    }
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't start mini game!");
                    this.m_5055569(exception.toString());
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_3984402 extends C_0169072 {
        private final String f_1482508;
        private final WorldTemplate f_6645927;
        private final int f_2355898;
        private final boolean f_6647465;
        private final long f_5968540;
        private final RealmsScreen f_1132737;
        private int f_6340173 = -1;
        private String f_8509891 = RealmsScreen.getLocalizedString("mco.reset.world.resetting.screen.title");

        public C_3984402(long l, RealmsScreen realmsScreen, WorldTemplate worldTemplate) {
            this.f_1482508 = null;
            this.f_6645927 = worldTemplate;
            this.f_2355898 = -1;
            this.f_6647465 = true;
            this.f_5968540 = l;
            this.f_1132737 = realmsScreen;
        }

        public C_3984402(long l, RealmsScreen realmsScreen, String string, int i, boolean bl) {
            this.f_1482508 = string;
            this.f_6645927 = null;
            this.f_2355898 = i;
            this.f_6647465 = bl;
            this.f_5968540 = l;
            this.f_1132737 = realmsScreen;
        }

        public void m_7032246(int i) {
            this.f_6340173 = i;
        }

        public void m_9855134(String string) {
            this.f_8509891 = string;
        }

        @Override
        public void run() {
            C_5868496 c_5868496 = C_5868496.m_9436733();
            this.m_5873813(this.f_8509891);
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_4317854()) {
                        return;
                    }

                    if (this.f_6645927 != null) {
                        c_5868496.m_4325613(this.f_5968540, this.f_6645927.f_8570345);
                    } else {
                        c_5868496.m_0305922(this.f_5968540, this.f_1482508, this.f_2355898, this.f_6647465);
                    }

                    if (this.m_4317854()) {
                        return;
                    }

                    if (this.f_6340173 == -1) {
                        Realms.setScreen(this.f_1132737);
                    } else {
                        this.f_1132737.confirmResult(true, this.f_6340173);
                    }

                    return;
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                    i++;
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't reset world");
                    this.m_5055569(exception.toString());
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_4575537 extends C_0169072 {
        private final String f_7085242;
        private final String f_0638779;
        private final C_6161043 f_1059643;

        public C_4575537(String string, String string2, C_6161043 c_6161043) {
            this.f_7085242 = string;
            this.f_0638779 = string2;
            this.f_1059643 = c_6161043;
        }

        @Override
        public void run() {
            String string = RealmsScreen.getLocalizedString("mco.create.world.wait");
            this.m_5873813(string);
            C_5868496 c_5868496 = C_5868496.m_9436733();

            try {
                RealmsServer realmsServer = c_5868496.m_3472589(this.f_7085242, this.f_0638779);
                if (realmsServer != null) {
                    this.f_1059643.m_0531731(true);
                    this.f_1059643.m_4032650();
                    C_8069826 c_8069826 = new C_8069826(
                        this.f_1059643,
                        realmsServer,
                        this.f_1059643.m_6127474(),
                        RealmsScreen.getLocalizedString("mco.selectServer.create"),
                        RealmsScreen.getLocalizedString("mco.create.world.subtitle"),
                        10526880,
                        RealmsScreen.getLocalizedString("mco.create.world.skip")
                    );
                    c_8069826.m_2821903(RealmsScreen.getLocalizedString("mco.create.world.reset.title"));
                    Realms.setScreen(c_8069826);
                } else {
                    this.m_5055569(RealmsScreen.getLocalizedString("mco.trial.unavailable"));
                }
            } catch (C_7267878 c_7267878) {
                C_2995418.f_5318909.error("Couldn't create trial");
                this.m_5055569(c_7267878.toString());
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                C_2995418.f_5318909.error("Couldn't create trial");
                this.m_5055569(unsupportedEncodingException.getLocalizedMessage());
            } catch (IOException iOException) {
                C_2995418.f_5318909.error("Could not parse response creating trial");
                this.m_5055569(iOException.getLocalizedMessage());
            } catch (Exception exception) {
                C_2995418.f_5318909.error("Could not create trial");
                this.m_5055569(exception.getLocalizedMessage());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_4949514 extends C_0169072 {
        private final long f_2646157;
        private final int f_1588584;
        private final RealmsConfirmResultListener f_4328085;
        private final int f_0642915;

        public C_4949514(long l, int i, RealmsConfirmResultListener realmsConfirmResultListener, int j) {
            this.f_2646157 = l;
            this.f_1588584 = i;
            this.f_4328085 = realmsConfirmResultListener;
            this.f_0642915 = j;
        }

        @Override
        public void run() {
            C_5868496 c_5868496 = C_5868496.m_9436733();
            String string = RealmsScreen.getLocalizedString("mco.minigame.world.slot.screen.title");
            this.m_5873813(string);

            for (int i = 0; i < 25; i++) {
                try {
                    if (this.m_4317854()) {
                        return;
                    }

                    if (c_5868496.m_7547773(this.f_2646157, this.f_1588584)) {
                        this.f_4328085.confirmResult(true, this.f_0642915);
                        break;
                    }
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't switch world!");
                    this.m_5055569(exception.toString());
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_9382110 extends C_0169072 {
        private final String f_9916755;
        private final String f_0343755;
        private final long f_2791346;
        private final RealmsScreen f_3120962;

        public C_9382110(long l, String string, String string2, RealmsScreen realmsScreen) {
            this.f_2791346 = l;
            this.f_9916755 = string;
            this.f_0343755 = string2;
            this.f_3120962 = realmsScreen;
        }

        @Override
        public void run() {
            String string = RealmsScreen.getLocalizedString("mco.create.world.wait");
            this.m_5873813(string);
            C_5868496 c_5868496 = C_5868496.m_9436733();

            try {
                c_5868496.m_7493611(this.f_2791346, this.f_9916755, this.f_0343755);
                Realms.setScreen(this.f_3120962);
            } catch (C_7267878 c_7267878) {
                C_2995418.f_5318909.error("Couldn't create world");
                this.m_5055569(c_7267878.toString());
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                C_2995418.f_5318909.error("Couldn't create world");
                this.m_5055569(unsupportedEncodingException.getLocalizedMessage());
            } catch (IOException iOException) {
                C_2995418.f_5318909.error("Could not parse response creating world");
                this.m_5055569(iOException.getLocalizedMessage());
            } catch (Exception exception) {
                C_2995418.f_5318909.error("Could not create world");
                this.m_5055569(exception.getLocalizedMessage());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_9710688 extends C_0169072 {
        private final Backup f_7827640;
        private final long f_4578509;
        private final C_0177623 f_8777787;

        public C_9710688(Backup backup, long l, C_0177623 c_0177623) {
            this.f_7827640 = backup;
            this.f_4578509 = l;
            this.f_8777787 = c_0177623;
        }

        @Override
        public void run() {
            this.m_5873813(RealmsScreen.getLocalizedString("mco.backup.restoring"));
            C_5868496 c_5868496 = C_5868496.m_9436733();
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_4317854()) {
                        return;
                    }

                    c_5868496.m_5027480(this.f_4578509, this.f_7827640.backupId);
                    C_2995418.m_9511449(1);
                    if (this.m_4317854()) {
                        return;
                    }

                    Realms.setScreen(this.f_8777787.m_9685545());
                    return;
                } catch (C_3507785 c_3507785) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.m_9511449(c_3507785.f_7971011);
                    i++;
                } catch (C_7267878 c_7267878) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't restore backup", c_7267878);
                    Realms.setScreen(new C_2567058(c_7267878, this.f_8777787));
                    return;
                } catch (Exception exception) {
                    if (this.m_4317854()) {
                        return;
                    }

                    C_2995418.f_5318909.error("Couldn't restore backup", exception);
                    this.m_5055569(exception.getLocalizedMessage());
                    return;
                }
            }
        }
    }
}

