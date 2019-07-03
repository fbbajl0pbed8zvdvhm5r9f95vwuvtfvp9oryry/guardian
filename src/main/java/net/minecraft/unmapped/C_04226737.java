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
public class C_04226737 {
    private static final Logger f_58785516 = LogManager.getLogger();

    private static void m_12741461(int i) {
        try {
            Thread.sleep(i * 1000);
        } catch (InterruptedException interruptedException) {
            f_58785516.error("", interruptedException);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_02399476 extends C_41374165 {
        private final RealmsConnect f_84250021;
        private final RealmsServerAddress f_85496698;

        public C_02399476(RealmsScreen realmsScreen, RealmsServerAddress realmsServerAddress) {
            this.f_85496698 = realmsServerAddress;
            this.f_84250021 = new RealmsConnect(realmsScreen);
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.connect.connecting"));
            net.minecraft.realms.RealmsServerAddress realmsServerAddress = net.minecraft.realms.RealmsServerAddress.m_37671789(this.f_85496698.f_75632438);
            this.f_84250021.m_77061342(realmsServerAddress.m_05333426(), realmsServerAddress.m_60302640());
        }

        @Override
        public void m_57646434() {
            this.f_84250021.m_36474219();
            Realms.removeServerPack();
        }

        @Override
        public void m_29478033() {
            this.f_84250021.m_10117575();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_33016499 extends C_41374165 {
        private final Backup f_27717625;
        private final long f_26235562;
        private final C_39102669 f_33476953;

        public C_33016499(Backup backup, long l, C_39102669 c_39102669) {
            this.f_27717625 = backup;
            this.f_26235562 = l;
            this.f_33476953 = c_39102669;
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.backup.restoring"));
            C_57614091 c_57614091 = C_57614091.m_16096503();
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_98273011()) {
                        return;
                    }

                    c_57614091.m_56046589(this.f_26235562, this.f_27717625.f_81624909);
                    C_04226737.m_12741461(1);
                    if (this.m_98273011()) {
                        return;
                    }

                    Realms.setScreen(this.f_33476953.m_48297607());
                    return;
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                    i++;
                } catch (C_83700169 c_83700169) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't restore backup", c_83700169);
                    Realms.setScreen(new C_16896441(c_83700169, this.f_33476953));
                    return;
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't restore backup", exception);
                    this.m_97077230(exception.getLocalizedMessage());
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_35280324 extends C_41374165 {
        private final long f_26797081;
        private final int f_42453894;
        private final RealmsConfirmResultListener f_54148221;
        private final int f_31193037;

        public C_35280324(long l, int i, RealmsConfirmResultListener realmsConfirmResultListener, int j) {
            this.f_26797081 = l;
            this.f_42453894 = i;
            this.f_54148221 = realmsConfirmResultListener;
            this.f_31193037 = j;
        }

        @Override
        public void run() {
            C_57614091 c_57614091 = C_57614091.m_16096503();
            String string = RealmsScreen.m_05352511("mco.minigame.world.slot.screen.title");
            this.m_89745804(string);

            for (int i = 0; i < 25; i++) {
                try {
                    if (this.m_98273011()) {
                        return;
                    }

                    if (c_57614091.m_76875164(this.f_26797081, this.f_42453894)) {
                        this.f_54148221.m_81123431(true, this.f_31193037);
                        break;
                    }
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't switch world!");
                    this.m_97077230(exception.toString());
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_41129648 extends C_41374165 {
        private final RealmsServer f_44425261;
        private final C_39102669 f_88643625;

        public C_41129648(RealmsServer realmsServer, C_39102669 c_39102669) {
            this.f_44425261 = realmsServer;
            this.f_88643625 = c_39102669;
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.configure.world.closing"));
            C_57614091 c_57614091 = C_57614091.m_16096503();

            for (int i = 0; i < 25; i++) {
                if (this.m_98273011()) {
                    return;
                }

                try {
                    boolean bl = c_57614091.m_91564527(this.f_44425261.f_78917313);
                    if (bl) {
                        this.f_88643625.m_67404743();
                        this.f_44425261.f_79840634 = RealmsServer.C_72251616.CLOSED;
                        Realms.setScreen(this.f_88643625);
                        break;
                    }
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Failed to close server", exception);
                    this.m_97077230("Failed to close the server");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_41385595 extends C_41374165 {
        private final String f_96204092;
        private final WorldTemplate f_13034393;
        private final int f_82785323;
        private final boolean f_65600960;
        private final long f_41497188;
        private final RealmsScreen f_75611670;
        private int f_97136799 = -1;
        private String f_22356785 = RealmsScreen.m_05352511("mco.reset.world.resetting.screen.title");

        public C_41385595(long l, RealmsScreen realmsScreen, WorldTemplate worldTemplate) {
            this.f_96204092 = null;
            this.f_13034393 = worldTemplate;
            this.f_82785323 = -1;
            this.f_65600960 = true;
            this.f_41497188 = l;
            this.f_75611670 = realmsScreen;
        }

        public C_41385595(long l, RealmsScreen realmsScreen, String string, int i, boolean bl) {
            this.f_96204092 = string;
            this.f_13034393 = null;
            this.f_82785323 = i;
            this.f_65600960 = bl;
            this.f_41497188 = l;
            this.f_75611670 = realmsScreen;
        }

        public void m_53614948(int i) {
            this.f_97136799 = i;
        }

        public void m_60544671(String string) {
            this.f_22356785 = string;
        }

        @Override
        public void run() {
            C_57614091 c_57614091 = C_57614091.m_16096503();
            this.m_89745804(this.f_22356785);
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_98273011()) {
                        return;
                    }

                    if (this.f_13034393 != null) {
                        c_57614091.m_57501364(this.f_41497188, this.f_13034393.f_09087826);
                    } else {
                        c_57614091.m_03194871(this.f_41497188, this.f_96204092, this.f_82785323, this.f_65600960);
                    }

                    if (this.m_98273011()) {
                        return;
                    }

                    if (this.f_97136799 == -1) {
                        Realms.setScreen(this.f_75611670);
                    } else {
                        this.f_75611670.m_81123431(true, this.f_97136799);
                    }

                    return;
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                    i++;
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't reset world");
                    this.m_97077230(exception.toString());
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_43879109 extends C_41374165 {
        private final String f_35103619;
        private final String f_53981597;
        private final C_09149518 f_84554583;

        public C_43879109(String string, String string2, C_09149518 c_09149518) {
            this.f_35103619 = string;
            this.f_53981597 = string2;
            this.f_84554583 = c_09149518;
        }

        @Override
        public void run() {
            String string = RealmsScreen.m_05352511("mco.create.world.wait");
            this.m_89745804(string);
            C_57614091 c_57614091 = C_57614091.m_16096503();

            try {
                RealmsServer realmsServer = c_57614091.m_58652090(this.f_35103619, this.f_53981597);
                if (realmsServer != null) {
                    this.f_84554583.m_51676708(true);
                    this.f_84554583.m_89709455();
                    C_68188649 c_68188649 = new C_68188649(
                        this.f_84554583,
                        realmsServer,
                        this.f_84554583.m_77815676(),
                        RealmsScreen.m_05352511("mco.selectServer.create"),
                        RealmsScreen.m_05352511("mco.create.world.subtitle"),
                        10526880,
                        RealmsScreen.m_05352511("mco.create.world.skip")
                    );
                    c_68188649.m_01911347(RealmsScreen.m_05352511("mco.create.world.reset.title"));
                    Realms.setScreen(c_68188649);
                } else {
                    this.m_97077230(RealmsScreen.m_05352511("mco.trial.unavailable"));
                }
            } catch (C_83700169 c_83700169) {
                C_04226737.f_58785516.error("Couldn't create trial");
                this.m_97077230(c_83700169.toString());
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                C_04226737.f_58785516.error("Couldn't create trial");
                this.m_97077230(unsupportedEncodingException.getLocalizedMessage());
            } catch (IOException iOException) {
                C_04226737.f_58785516.error("Could not parse response creating trial");
                this.m_97077230(iOException.getLocalizedMessage());
            } catch (Exception exception) {
                C_04226737.f_58785516.error("Could not create trial");
                this.m_97077230(exception.getLocalizedMessage());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_49231795 extends C_41374165 {
        private final long f_27310588;
        private final WorldTemplate f_49729213;
        private final C_39102669 f_61143956;

        public C_49231795(long l, WorldTemplate worldTemplate, C_39102669 c_39102669) {
            this.f_27310588 = l;
            this.f_49729213 = worldTemplate;
            this.f_61143956 = c_39102669;
        }

        @Override
        public void run() {
            C_57614091 c_57614091 = C_57614091.m_16096503();
            String string = RealmsScreen.m_05352511("mco.minigame.world.starting.screen.title");
            this.m_89745804(string);

            for (int i = 0; i < 25; i++) {
                try {
                    if (this.m_98273011()) {
                        return;
                    }

                    if (c_57614091.m_77270222(this.f_27310588, this.f_49729213.f_09087826)) {
                        Realms.setScreen(this.f_61143956);
                        break;
                    }
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't start mini game!");
                    this.m_97077230(exception.toString());
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_52360999 extends C_41374165 {
        private final RealmsServer f_86406140;
        private final RealmsScreen f_96560230;
        private final boolean f_39631033;
        private final RealmsScreen f_07503155;

        public C_52360999(RealmsServer realmsServer, RealmsScreen realmsScreen, RealmsScreen realmsScreen2, boolean bl) {
            this.f_86406140 = realmsServer;
            this.f_96560230 = realmsScreen;
            this.f_39631033 = bl;
            this.f_07503155 = realmsScreen2;
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.configure.world.opening"));
            C_57614091 c_57614091 = C_57614091.m_16096503();

            for (int i = 0; i < 25; i++) {
                if (this.m_98273011()) {
                    return;
                }

                try {
                    boolean bl = c_57614091.m_76615172(this.f_86406140.f_78917313);
                    if (bl) {
                        if (this.f_96560230 instanceof C_39102669) {
                            ((C_39102669)this.f_96560230).m_67404743();
                        }

                        this.f_86406140.f_79840634 = RealmsServer.C_72251616.OPEN;
                        if (this.f_39631033) {
                            ((C_09149518)this.f_07503155).m_65231339(this.f_86406140, this.f_96560230);
                        } else {
                            Realms.setScreen(this.f_96560230);
                        }
                        break;
                    }
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Failed to open server", exception);
                    this.m_97077230("Failed to open the server");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_61568377 extends C_41374165 {
        private final String f_94937116;
        private final String f_54693221;
        private final long f_31902014;
        private final RealmsScreen f_23256775;

        public C_61568377(long l, String string, String string2, RealmsScreen realmsScreen) {
            this.f_31902014 = l;
            this.f_94937116 = string;
            this.f_54693221 = string2;
            this.f_23256775 = realmsScreen;
        }

        @Override
        public void run() {
            String string = RealmsScreen.m_05352511("mco.create.world.wait");
            this.m_89745804(string);
            C_57614091 c_57614091 = C_57614091.m_16096503();

            try {
                c_57614091.m_75444156(this.f_31902014, this.f_94937116, this.f_54693221);
                Realms.setScreen(this.f_23256775);
            } catch (C_83700169 c_83700169) {
                C_04226737.f_58785516.error("Couldn't create world");
                this.m_97077230(c_83700169.toString());
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                C_04226737.f_58785516.error("Couldn't create world");
                this.m_97077230(unsupportedEncodingException.getLocalizedMessage());
            } catch (IOException iOException) {
                C_04226737.f_58785516.error("Could not parse response creating world");
                this.m_97077230(iOException.getLocalizedMessage());
            } catch (Exception exception) {
                C_04226737.f_58785516.error("Could not create world");
                this.m_97077230(exception.getLocalizedMessage());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_76428306 extends C_41374165 {
        private final long f_05242759;
        private final int f_64253531;
        private final RealmsScreen f_76398628;
        private final String f_88826785;

        public C_76428306(long l, int i, String string, RealmsScreen realmsScreen) {
            this.f_05242759 = l;
            this.f_64253531 = i;
            this.f_76398628 = realmsScreen;
            this.f_88826785 = string;
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.download.preparing"));
            C_57614091 c_57614091 = C_57614091.m_16096503();
            int i = 0;

            while (i < 25) {
                try {
                    if (this.m_98273011()) {
                        return;
                    }

                    WorldDownload worldDownload = c_57614091.m_82583010(this.f_05242759, this.f_64253531);
                    C_04226737.m_12741461(1);
                    if (this.m_98273011()) {
                        return;
                    }

                    Realms.setScreen(new C_66271541(this.f_76398628, worldDownload, this.f_88826785));
                    return;
                } catch (C_60790111 c_60790111) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.m_12741461(c_60790111.f_97913480);
                    i++;
                } catch (C_83700169 c_83700169) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't download world data");
                    Realms.setScreen(new C_16896441(c_83700169, this.f_76398628));
                    return;
                } catch (Exception exception) {
                    if (this.m_98273011()) {
                        return;
                    }

                    C_04226737.f_58785516.error("Couldn't download world data", exception);
                    this.m_97077230(exception.getLocalizedMessage());
                    return;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_87250214 extends C_41374165 {
        private final RealmsServer f_64006138;
        private final RealmsScreen f_10880552;
        private final C_09149518 f_32243212;
        private final ReentrantLock f_28060148;

        public C_87250214(C_09149518 c_09149518, RealmsScreen realmsScreen, RealmsServer realmsServer, ReentrantLock reentrantLock) {
            this.f_10880552 = realmsScreen;
            this.f_32243212 = c_09149518;
            this.f_64006138 = realmsServer;
            this.f_28060148 = reentrantLock;
        }

        @Override
        public void run() {
            this.m_89745804(RealmsScreen.m_05352511("mco.connect.connecting"));
            C_57614091 c_57614091 = C_57614091.m_16096503();
            boolean bl = false;
            boolean bl2 = false;
            int i = 5;
            RealmsServerAddress realmsServerAddress = null;
            boolean bl3 = false;
            boolean bl4 = false;

            for (int j = 0; j < 40 && !this.m_98273011(); j++) {
                try {
                    realmsServerAddress = c_57614091.m_34293558(this.f_64006138.f_78917313);
                    bl = true;
                } catch (C_60790111 c_60790111) {
                    i = c_60790111.f_97913480;
                } catch (C_83700169 c_83700169) {
                    if (c_83700169.f_70979527 == 6002) {
                        bl3 = true;
                    } else if (c_83700169.f_70979527 == 6006) {
                        bl4 = true;
                    } else {
                        bl2 = true;
                        this.m_97077230(c_83700169.toString());
                        C_04226737.f_58785516.error("Couldn't connect to world", c_83700169);
                    }
                    break;
                } catch (IOException iOException) {
                    C_04226737.f_58785516.error("Couldn't parse response connecting to world", iOException);
                } catch (Exception exception) {
                    bl2 = true;
                    C_04226737.f_58785516.error("Couldn't connect to world", exception);
                    this.m_97077230(exception.getLocalizedMessage());
                    break;
                }

                if (bl) {
                    break;
                }

                this.m_69828248(i);
            }

            if (bl3) {
                Realms.setScreen(new C_01159437(this.f_10880552, this.f_32243212, this.f_64006138));
            } else if (bl4) {
                if (this.f_64006138.f_07898594.equals(Realms.m_33456782())) {
                    C_16357732 c_16357732 = new C_16357732(this.f_10880552, this.f_32243212, this.f_64006138.f_78917313);
                    if (this.f_64006138.f_06215524.equals(RealmsServer.C_50513764.MINIGAME)) {
                        c_16357732.m_01033431(RealmsScreen.m_05352511("mco.brokenworld.minigame.title"));
                    }

                    Realms.setScreen(c_16357732);
                } else {
                    Realms.setScreen(
                        new C_16896441(
                            RealmsScreen.m_05352511("mco.brokenworld.nonowner.title"),
                            RealmsScreen.m_05352511("mco.brokenworld.nonowner.error"),
                            this.f_10880552
                        )
                    );
                }
            } else if (!this.m_98273011() && !bl2) {
                if (bl) {
                    if (realmsServerAddress.f_78514123 != null && realmsServerAddress.f_78890612 != null) {
                        String string = RealmsScreen.m_05352511("mco.configure.world.resourcepack.question.line1");
                        String string2 = RealmsScreen.m_05352511("mco.configure.world.resourcepack.question.line2");
                        Realms.setScreen(
                            new C_45790653(
                                new C_67805678(this.f_10880552, realmsServerAddress, this.f_28060148), C_45790653.C_57785477.INFO, string, string2, true, 100
                            )
                        );
                    } else {
                        C_27571446 c_27571446 = new C_27571446(this.f_10880552, new C_04226737.C_02399476(this.f_10880552, realmsServerAddress));
                        c_27571446.m_62318470();
                        Realms.setScreen(c_27571446);
                    }
                } else {
                    this.m_97077230(RealmsScreen.m_05352511("mco.errorMessage.connectionFailure"));
                }
            }
        }

        private void m_69828248(int i) {
            try {
                Thread.sleep(i * 1000);
            } catch (InterruptedException interruptedException) {
                C_04226737.f_58785516.warn(interruptedException.getLocalizedMessage());
            }
        }
    }
}

