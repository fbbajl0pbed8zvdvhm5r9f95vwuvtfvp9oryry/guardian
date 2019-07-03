package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerList;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RegionPingResult;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsMth;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_09149518 extends RealmsScreen {
    private static final Logger f_74657668 = LogManager.getLogger();
    private static boolean f_17536901;
    private final RateLimiter f_60445276;
    private boolean f_11220499;
    private static final String[] f_36516612 = new String[]{
        "realms:textures/gui/realms/images/sand_castle.png",
        "realms:textures/gui/realms/images/factory_floor.png",
        "realms:textures/gui/realms/images/escher_tunnel.png",
        "realms:textures/gui/realms/images/tree_houses.png",
        "realms:textures/gui/realms/images/balloon_trip.png",
        "realms:textures/gui/realms/images/halloween_woods.png",
        "realms:textures/gui/realms/images/flower_mountain.png",
        "realms:textures/gui/realms/images/dornenstein_estate.png",
        "realms:textures/gui/realms/images/desert.png",
        "realms:textures/gui/realms/images/gray.png",
        "realms:textures/gui/realms/images/imperium.png",
        "realms:textures/gui/realms/images/ludo.png",
        "realms:textures/gui/realms/images/makersspleef.png",
        "realms:textures/gui/realms/images/negentropy.png",
        "realms:textures/gui/realms/images/pumpkin_party.png",
        "realms:textures/gui/realms/images/sparrenhout.png",
        "realms:textures/gui/realms/images/spindlewood.png"
    };
    private static final C_89927324 f_97541176 = new C_89927324();
    private static int f_65747545 = -1;
    private final RealmsScreen f_49373186;
    private volatile C_09149518.C_01242417 f_81619138;
    private long f_04061919 = -1L;
    private RealmsButton f_90688621;
    private RealmsButton f_26896209;
    private RealmsButton f_01444055;
    private RealmsButton f_56168503;
    private RealmsButton f_03674870;
    private String f_53981863;
    private List<RealmsServer> f_62469738 = Lists.newArrayList();
    private volatile int f_14792467;
    private int f_25671602;
    private static volatile boolean f_46746514;
    private static volatile boolean f_13407043;
    private static volatile boolean f_87146774;
    private boolean f_55764740;
    private boolean f_11231897;
    private boolean f_62200791;
    private volatile boolean f_01116067;
    private volatile boolean f_22524995;
    private volatile boolean f_20346994;
    private volatile boolean f_30426993;
    private volatile String f_56940266;
    private int f_69060358;
    private int f_77654735;
    private boolean f_05540440;
    private static RealmsScreen f_44497644;
    private static boolean f_54233156;
    private List<C_74763410> f_56616448;
    private int f_40533727;
    private ReentrantLock f_32604653 = new ReentrantLock();
    private boolean f_52809090;
    private C_09149518.C_12004935 f_58297105;
    private C_09149518.C_36795249 f_23663904;
    private C_09149518.C_87512872 f_95253634;
    private RealmsButton f_17064924;
    private RealmsButton f_79663269;
    private RealmsButton f_08497488;

    public C_09149518(RealmsScreen realmsScreen) {
        this.f_49373186 = realmsScreen;
        this.f_60445276 = RateLimiter.create(0.016666668F);
    }

    public boolean m_74131887() {
        if (this.m_76134194() && this.f_55764740) {
            if (this.f_01116067 && !this.f_22524995) {
                return true;
            }

            for (RealmsServer realmsServer : this.f_62469738) {
                if (realmsServer.f_07898594.equals(Realms.m_33456782())) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean m_09378180() {
        if (!this.m_76134194() || !this.f_55764740) {
            return false;
        } else if (this.f_11231897) {
            return true;
        } else {
            return this.f_01116067 && !this.f_22524995 && this.f_62469738.isEmpty() ? true : this.f_62469738.isEmpty();
        }
    }

    @Override
    public void init() {
        this.f_56616448 = Lists.newArrayList(
            new C_74763410(new char[]{'3', '2', '1', '4', '5', '6'}, () -> f_17536901 = !f_17536901),
            new C_74763410(new char[]{'9', '8', '7', '1', '2', '3'}, () -> {
                if (C_57614091.f_68300313.equals(C_57614091.C_24882064.STAGE)) {
                    this.m_02595840();
                } else {
                    this.m_66422513();
                }
            }),
            new C_74763410(new char[]{'9', '8', '7', '4', '5', '6'}, () -> {
                if (C_57614091.f_68300313.equals(C_57614091.C_24882064.LOCAL)) {
                    this.m_02595840();
                } else {
                    this.m_61234228();
                }
            })
        );
        if (f_44497644 != null) {
            Realms.setScreen(f_44497644);
        } else {
            this.f_32604653 = new ReentrantLock();
            if (f_87146774 && !this.m_76134194()) {
                this.m_53560765();
            }

            this.m_31271968();
            this.m_26514632();
            if (!this.f_11220499) {
                Realms.setConnectedToRealms(false);
            }

            this.m_32307124(true);
            if (this.m_76134194()) {
                f_97541176.m_83393873();
            }

            this.f_20346994 = false;
            this.m_59738738();
        }
    }

    private boolean m_76134194() {
        return f_13407043 && f_46746514;
    }

    public void m_66684442() {
        this.addButton(
            this.f_56168503 = new RealmsButton(1, this.getWidth() / 2 - 190, this.getHeight() - 32, 90, 20, m_05352511("mco.selectServer.configure")) {
                @Override
                public void mouseClicked() {
                    C_09149518.this.m_56747295(C_09149518.this.m_66905500(C_09149518.this.f_04061919));
                }
            }
        );
        this.addButton(this.f_90688621 = new RealmsButton(3, this.getWidth() / 2 - 93, this.getHeight() - 32, 90, 20, m_05352511("mco.selectServer.play")) {
            @Override
            public void mouseClicked() {
                C_09149518.this.m_17044850();
            }
        });
        this.addButton(this.f_26896209 = new RealmsButton(2, this.getWidth() / 2 + 4, this.getHeight() - 32, 90, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                if (!C_09149518.this.f_62200791) {
                    Realms.setScreen(C_09149518.this.f_49373186);
                }
            }
        });
        this.addButton(
            this.f_01444055 = new RealmsButton(0, this.getWidth() / 2 + 100, this.getHeight() - 32, 90, 20, m_05352511("mco.selectServer.expiredRenew")) {
                @Override
                public void mouseClicked() {
                    C_09149518.this.m_78756572();
                }
            }
        );
        this.addButton(this.f_03674870 = new RealmsButton(7, this.getWidth() / 2 - 202, this.getHeight() - 32, 90, 20, m_05352511("mco.selectServer.leave")) {
            @Override
            public void mouseClicked() {
                C_09149518.this.m_41522869(C_09149518.this.m_66905500(C_09149518.this.f_04061919));
            }
        });
        this.addButton(this.f_23663904 = new C_09149518.C_36795249());
        this.addButton(this.f_95253634 = new C_09149518.C_87512872());
        this.addButton(this.f_58297105 = new C_09149518.C_12004935());
        this.addButton(this.f_08497488 = new C_09149518.C_67851829());
        this.addButton(
            this.f_17064924 = new RealmsButton(6, this.getWidth() / 2 + 52, this.m_31149252() + 137 - 20, 98, 20, m_05352511("mco.selectServer.trial")) {
                @Override
                public void mouseClicked() {
                    C_09149518.this.m_11462124();
                }
            }
        );
        this.addButton(
            this.f_79663269 = new RealmsButton(5, this.getWidth() / 2 + 52, this.m_31149252() + 160 - 20, 98, 20, m_05352511("mco.selectServer.buy")) {
                @Override
                public void mouseClicked() {
                    C_87704077.m_92527118("https://minecraft.net/realms");
                }
            }
        );
        RealmsServer realmsServer = this.m_66905500(this.f_04061919);
        this.m_59649337(realmsServer);
    }

    private void m_59649337(RealmsServer realmsServer) {
        this.f_90688621.m_77707615(this.m_88836597(realmsServer) && !this.m_09378180());
        this.f_01444055.m_55092175(this.m_71043758(realmsServer));
        this.f_56168503.m_55092175(this.m_47756827(realmsServer));
        this.f_03674870.m_55092175(this.m_50793196(realmsServer));
        boolean bl = this.m_09378180() && this.f_01116067 && !this.f_22524995;
        this.f_17064924.m_55092175(bl);
        this.f_17064924.m_77707615(bl);
        this.f_79663269.m_55092175(this.m_09378180());
        this.f_08497488.m_55092175(this.m_09378180() && this.f_11231897);
        this.f_01444055.m_77707615(!this.m_09378180());
        this.f_56168503.m_77707615(!this.m_09378180());
        this.f_03674870.m_77707615(!this.m_09378180());
        this.f_95253634.m_77707615(true);
        this.f_23663904.m_77707615(true);
        this.f_26896209.m_77707615(true);
        this.f_58297105.m_77707615(!this.m_09378180());
    }

    private boolean m_54759012() {
        return (!this.m_09378180() || this.f_11231897) && this.m_76134194() && this.f_55764740;
    }

    private boolean m_88836597(RealmsServer realmsServer) {
        return realmsServer != null && !realmsServer.f_69160603 && realmsServer.f_79840634 == RealmsServer.C_72251616.OPEN;
    }

    private boolean m_71043758(RealmsServer realmsServer) {
        return realmsServer != null && realmsServer.f_69160603 && this.m_48245734(realmsServer);
    }

    private boolean m_47756827(RealmsServer realmsServer) {
        return realmsServer != null && this.m_48245734(realmsServer);
    }

    private boolean m_50793196(RealmsServer realmsServer) {
        return realmsServer != null && !this.m_48245734(realmsServer);
    }

    public void m_59738738() {
        if (this.m_76134194() && this.f_55764740) {
            this.m_66684442();
        }

        this.f_81619138 = new C_09149518.C_01242417();
        if (f_65747545 != -1) {
            this.f_81619138.m_93996641(f_65747545);
        }

        this.m_74837724(this.f_81619138);
        this.m_00099044(this.f_81619138);
    }

    @Override
    public void m_39245299() {
        this.m_77226448();
        this.f_62200791 = false;
        this.f_25671602++;
        this.f_40533727--;
        if (this.f_40533727 < 0) {
            this.f_40533727 = 0;
        }

        if (this.m_76134194()) {
            f_97541176.m_47750639();
            if (f_97541176.m_17440044(C_89927324.C_88275477.SERVER_LIST)) {
                List<RealmsServer> list = f_97541176.m_59943448();
                this.f_81619138.m_15192806();
                boolean bl = !this.f_55764740;
                if (bl) {
                    this.f_55764740 = true;
                }

                if (list != null) {
                    boolean bl2 = false;

                    for (RealmsServer realmsServer : list) {
                        if (this.m_83058376(realmsServer)) {
                            bl2 = true;
                        }
                    }

                    this.f_62469738 = list;
                    if (this.m_74131887()) {
                        this.f_81619138.m_33958347(new C_09149518.C_83446587());
                    }

                    for (RealmsServer realmsServer2 : this.f_62469738) {
                        this.f_81619138.m_33958347(new C_09149518.C_89659265(realmsServer2));
                    }

                    if (!f_54233156 && bl2) {
                        f_54233156 = true;
                        this.m_72824661();
                    }
                }

                if (bl) {
                    this.m_66684442();
                }
            }

            if (f_97541176.m_17440044(C_89927324.C_88275477.PENDING_INVITE)) {
                this.f_14792467 = f_97541176.m_47631566();
                if (this.f_14792467 > 0 && this.f_60445276.tryAcquire(1)) {
                    Realms.m_58352341(m_87326710("mco.configure.world.invite.narration", this.f_14792467));
                }
            }

            if (f_97541176.m_17440044(C_89927324.C_88275477.TRIAL_AVAILABLE) && !this.f_22524995) {
                boolean bl3 = f_97541176.m_99119286();
                if (bl3 != this.f_01116067 && this.m_09378180()) {
                    this.f_01116067 = bl3;
                    this.f_20346994 = false;
                } else {
                    this.f_01116067 = bl3;
                }
            }

            if (f_97541176.m_17440044(C_89927324.C_88275477.LIVE_STATS)) {
                RealmsServerPlayerLists realmsServerPlayerLists = f_97541176.m_12311171();

                for (RealmsServerPlayerList realmsServerPlayerList : realmsServerPlayerLists.f_89244276) {
                    for (RealmsServer realmsServer3 : this.f_62469738) {
                        if (realmsServer3.f_78917313 == realmsServerPlayerList.f_40087985) {
                            realmsServer3.m_46978506(realmsServerPlayerList);
                            break;
                        }
                    }
                }
            }

            if (f_97541176.m_17440044(C_89927324.C_88275477.UNREAD_NEWS)) {
                this.f_30426993 = f_97541176.m_71394410();
                this.f_56940266 = f_97541176.m_40234264();
            }

            f_97541176.m_21237389();
            if (this.m_09378180()) {
                this.f_77654735++;
            }

            if (this.f_58297105 != null) {
                this.f_58297105.m_55092175(this.m_54759012());
            }
        }
    }

    private void m_27233783(String string) {
        Realms.m_73134060(string);
        C_87704077.m_92527118(string);
    }

    private void m_72824661() {
        (new Thread() {
            @Override
            public void run() {
                List<RegionPingResult> list = C_67443695.m_52966169();
                C_57614091 c_57614091 = C_57614091.m_16096503();
                PingResult pingResult = new PingResult();
                pingResult.f_83095309 = list;
                pingResult.f_39138901 = C_09149518.this.m_30722702();

                try {
                    c_57614091.m_03667302(pingResult);
                } catch (Throwable throwable) {
                    C_09149518.f_74657668.warn("Could not send ping result to Realms: ", throwable);
                }
            }
        }).start();
    }

    private List<Long> m_30722702() {
        List<Long> list = new ArrayList<>();

        for (RealmsServer realmsServer : this.f_62469738) {
            if (this.m_83058376(realmsServer)) {
                list.add(realmsServer.f_78917313);
            }
        }

        return list;
    }

    @Override
    public void removed() {
        this.m_32307124(false);
        this.m_60165712();
    }

    public void m_51676708(boolean bl) {
        this.f_22524995 = bl;
    }

    private void m_17044850() {
        RealmsServer realmsServer = this.m_66905500(this.f_04061919);
        if (realmsServer != null) {
            this.m_65231339(realmsServer, this);
        }
    }

    private void m_78756572() {
        RealmsServer realmsServer = this.m_66905500(this.f_04061919);
        if (realmsServer != null) {
            String string = "https://account.mojang.com/buy/realms?sid="
                + realmsServer.f_14556188
                + "&pid="
                + Realms.m_33456782()
                + "&ref="
                + (realmsServer.f_70718986 ? "expiredTrial" : "expiredRealm");
            this.m_27233783(string);
        }
    }

    private void m_11462124() {
        if (this.f_01116067 && !this.f_22524995) {
            Realms.setScreen(new C_59502072(this));
        }
    }

    private void m_31271968() {
        if (!f_87146774) {
            f_87146774 = true;
            (new Thread("MCO Compatability Checker #1") {
                    @Override
                    public void run() {
                        C_57614091 c_57614091 = C_57614091.m_16096503();

                        try {
                            C_57614091.C_56366272 c_56366272 = c_57614091.m_37304336();
                            if (c_56366272.equals(C_57614091.C_56366272.OUTDATED)) {
                                C_09149518.f_44497644 = new C_30988517(C_09149518.this.f_49373186, true);
                                Realms.setScreen(C_09149518.f_44497644);
                            } else if (c_56366272.equals(C_57614091.C_56366272.OTHER)) {
                                C_09149518.f_44497644 = new C_30988517(C_09149518.this.f_49373186, false);
                                Realms.setScreen(C_09149518.f_44497644);
                            } else {
                                C_09149518.this.m_53560765();
                            }
                        } catch (C_83700169 c_83700169) {
                            C_09149518.f_87146774 = false;
                            C_09149518.f_74657668.error("Couldn't connect to realms: ", c_83700169.toString());
                            if (c_83700169.f_44940031 == 401) {
                                C_09149518.f_44497644 = new C_16896441(
                                    RealmsScreen.m_05352511("mco.error.invalid.session.title"),
                                    RealmsScreen.m_05352511("mco.error.invalid.session.message"),
                                    C_09149518.this.f_49373186
                                );
                                Realms.setScreen(C_09149518.f_44497644);
                            } else {
                                Realms.setScreen(new C_16896441(c_83700169, C_09149518.this.f_49373186));
                            }
                        } catch (IOException iOException) {
                            C_09149518.f_87146774 = false;
                            C_09149518.f_74657668.error("Couldn't connect to realms: ", iOException.getMessage());
                            Realms.setScreen(new C_16896441(iOException.getMessage(), C_09149518.this.f_49373186));
                        }
                    }
                })
                .start();
        }
    }

    private void m_26514632() {
    }

    private void m_53560765() {
        (new Thread("MCO Compatability Checker #1") {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    Boolean boolean_ = c_57614091.m_00322818();
                    if (boolean_) {
                        C_09149518.f_74657668.info("Realms is available for this user");
                        C_09149518.f_46746514 = true;
                    } else {
                        C_09149518.f_74657668.info("Realms is not available for this user");
                        C_09149518.f_46746514 = false;
                        Realms.setScreen(new C_20733252(C_09149518.this.f_49373186));
                    }

                    C_09149518.f_13407043 = true;
                } catch (C_83700169 c_83700169) {
                    C_09149518.f_74657668.error("Couldn't connect to realms: ", c_83700169.toString());
                    Realms.setScreen(new C_16896441(c_83700169, C_09149518.this.f_49373186));
                } catch (IOException iOException) {
                    C_09149518.f_74657668.error("Couldn't connect to realms: ", iOException.getMessage());
                    Realms.setScreen(new C_16896441(iOException.getMessage(), C_09149518.this.f_49373186));
                }
            }
        }).start();
    }

    private void m_66422513() {
        if (!C_57614091.f_68300313.equals(C_57614091.C_24882064.STAGE)) {
            (new Thread("MCO Stage Availability Checker #1") {
                @Override
                public void run() {
                    C_57614091 c_57614091 = C_57614091.m_16096503();

                    try {
                        Boolean boolean_ = c_57614091.m_23151663();
                        if (boolean_) {
                            C_57614091.m_62199123();
                            C_09149518.f_74657668.info("Switched to stage");
                            C_09149518.f_97541176.m_83393873();
                        }
                    } catch (C_83700169 c_83700169) {
                        C_09149518.f_74657668.error("Couldn't connect to Realms: " + c_83700169);
                    } catch (IOException iOException) {
                        C_09149518.f_74657668.error("Couldn't parse response connecting to Realms: " + iOException.getMessage());
                    }
                }
            }).start();
        }
    }

    private void m_61234228() {
        if (!C_57614091.f_68300313.equals(C_57614091.C_24882064.LOCAL)) {
            (new Thread("MCO Local Availability Checker #1") {
                @Override
                public void run() {
                    C_57614091 c_57614091 = C_57614091.m_16096503();

                    try {
                        Boolean boolean_ = c_57614091.m_23151663();
                        if (boolean_) {
                            C_57614091.m_70527161();
                            C_09149518.f_74657668.info("Switched to local");
                            C_09149518.f_97541176.m_83393873();
                        }
                    } catch (C_83700169 c_83700169) {
                        C_09149518.f_74657668.error("Couldn't connect to Realms: " + c_83700169);
                    } catch (IOException iOException) {
                        C_09149518.f_74657668.error("Couldn't parse response connecting to Realms: " + iOException.getMessage());
                    }
                }
            }).start();
        }
    }

    private void m_02595840() {
        C_57614091.m_69341265();
        f_97541176.m_83393873();
    }

    private void m_60165712() {
        f_97541176.m_66654098();
    }

    private void m_56747295(RealmsServer realmsServer) {
        if (Realms.m_33456782().equals(realmsServer.f_07898594) || f_17536901) {
            this.m_66056807();
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.openScreen(new C_39102669(this, realmsServer.f_78917313).getWrapped()));
        }
    }

    private void m_41522869(RealmsServer realmsServer) {
        if (!Realms.m_33456782().equals(realmsServer.f_07898594)) {
            this.m_66056807();
            String string = m_05352511("mco.configure.world.leave.question.line1");
            String string2 = m_05352511("mco.configure.world.leave.question.line2");
            Realms.setScreen(new C_45790653(this, C_45790653.C_57785477.INFO, string, string2, true, 4));
        }
    }

    private void m_66056807() {
        f_65747545 = this.f_81619138.m_81971655();
    }

    private RealmsServer m_66905500(long l) {
        for (RealmsServer realmsServer : this.f_62469738) {
            if (realmsServer.f_78917313 == l) {
                return realmsServer;
            }
        }

        return null;
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (i == 4) {
            if (bl) {
                (new Thread("Realms-leave-server") {
                    @Override
                    public void run() {
                        try {
                            RealmsServer realmsServer = C_09149518.this.m_66905500(C_09149518.this.f_04061919);
                            if (realmsServer != null) {
                                C_57614091 c_57614091 = C_57614091.m_16096503();
                                c_57614091.m_39965513(realmsServer.f_78917313);
                                C_09149518.f_97541176.m_74374444(realmsServer);
                                C_09149518.this.f_62469738.remove(realmsServer);
                                C_09149518.this.f_04061919 = -1L;
                                C_09149518.this.f_90688621.m_77707615(false);
                            }
                        } catch (C_83700169 c_83700169) {
                            C_09149518.f_74657668.error("Couldn't configure world");
                            Realms.setScreen(new C_16896441(c_83700169, C_09149518.this));
                        }
                    }
                }).start();
            }

            Realms.setScreen(this);
        }
    }

    public void m_42721168() {
        this.f_04061919 = -1L;
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                this.f_56616448.forEach(C_74763410::m_89662259);
                this.m_14396009();
                return true;
            default:
                return super.m_56852870(i, j, k);
        }
    }

    private void m_14396009() {
        if (this.m_09378180() && this.f_11231897) {
            this.f_11231897 = false;
        } else {
            Realms.setScreen(this.f_49373186);
        }
    }

    @Override
    public boolean m_19448828(char c, int i) {
        this.f_56616448.forEach(c_74763410 -> c_74763410.m_84649705(c));
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_52809090 = false;
        this.f_53981863 = null;
        this.renderBackground();
        this.f_81619138.m_16436240(i, j, f);
        this.m_92011682(this.getWidth() / 2 - 50, 7);
        if (C_57614091.f_68300313.equals(C_57614091.C_24882064.STAGE)) {
            this.m_44251931();
        }

        if (C_57614091.f_68300313.equals(C_57614091.C_24882064.LOCAL)) {
            this.m_48867119();
        }

        if (this.m_09378180()) {
            this.m_65050137(i, j);
        } else {
            if (this.f_20346994) {
                this.m_59649337(null);
                if (!this.m_36346153(this.f_81619138)) {
                    this.m_74837724(this.f_81619138);
                }

                RealmsServer realmsServer = this.m_66905500(this.f_04061919);
                this.f_90688621.m_77707615(this.m_88836597(realmsServer));
            }

            this.f_20346994 = false;
        }

        super.render(i, j, f);
        if (this.f_53981863 != null) {
            this.m_60728696(this.f_53981863, i, j);
        }

        if (this.f_01116067 && !this.f_22524995 && this.m_09378180()) {
            RealmsScreen.m_25897787("realms:textures/gui/realms/trial_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            int k = 8;
            int l = 8;
            int m = 0;
            if ((System.currentTimeMillis() / 800L & 1L) == 1L) {
                m = 8;
            }

            RealmsScreen.m_83808953(
                this.f_17064924.m_30457048() + this.f_17064924.m_56000747() - 8 - 4,
                this.f_17064924.m_66208207() + this.f_17064924.m_34325953() / 2 - 4,
                0.0F,
                m,
                8,
                8,
                8,
                16
            );
            GlStateManager.popMatrix();
        }
    }

    private void m_92011682(int i, int j) {
        RealmsScreen.m_25897787("realms:textures/gui/title/realms.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        RealmsScreen.m_83808953(i * 2, j * 2 - 5, 0.0F, 0.0F, 200, 50, 200, 50);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        if (this.m_93920931(d, e) && this.f_11231897) {
            this.f_11231897 = false;
            this.f_62200791 = true;
            return true;
        } else {
            return super.m_10802945(d, e, i);
        }
    }

    private boolean m_93920931(double d, double e) {
        int i = this.m_11426050();
        int j = this.m_31149252();
        return d < i - 5 || d > i + 315 || e < j - 5 || e > j + 171;
    }

    private void m_65050137(int i, int j) {
        int k = this.m_11426050();
        int l = this.m_31149252();
        String string = m_05352511("mco.selectServer.popup");
        List<String> list = this.wrapLines(string, 100);
        if (!this.f_20346994) {
            this.f_69060358 = 0;
            this.f_77654735 = 0;
            this.f_05540440 = true;
            this.m_59649337(null);
            if (this.m_36346153(this.f_81619138)) {
                this.m_59023972(this.f_81619138);
            }

            Realms.m_58352341(string);
        }

        if (this.f_55764740) {
            this.f_20346994 = true;
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.7F);
        GlStateManager.enableBlend();
        RealmsScreen.m_25897787("realms:textures/gui/realms/darken.png");
        GlStateManager.pushMatrix();
        int m = 0;
        int n = 32;
        RealmsScreen.m_83808953(0, 32, 0.0F, 0.0F, this.getWidth(), this.getHeight() - 40 - 32, 310, 166);
        GlStateManager.popMatrix();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        RealmsScreen.m_25897787("realms:textures/gui/realms/popup.png");
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(k, l, 0.0F, 0.0F, 310, 166, 310, 166);
        GlStateManager.popMatrix();
        RealmsScreen.m_25897787(f_36516612[this.f_69060358]);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(k + 7, l + 7, 0.0F, 0.0F, 195, 152, 195, 152);
        GlStateManager.popMatrix();
        if (this.f_77654735 % 95 < 5) {
            if (!this.f_05540440) {
                if (this.f_69060358 == f_36516612.length - 1) {
                    this.f_69060358 = 0;
                } else {
                    this.f_69060358++;
                }

                this.f_05540440 = true;
            }
        } else {
            this.f_05540440 = false;
        }

        int o = 0;

        for (String string2 : list) {
            int var10002 = this.getWidth() / 2 + 52;
            o++;
            this.m_10057094(string2, var10002, l + 10 * o - 3, 5000268, false);
        }
    }

    private int m_11426050() {
        return (this.getWidth() - 310) / 2;
    }

    private int m_31149252() {
        return this.getHeight() / 2 - 80;
    }

    private void m_61737077(int i, int j, int k, int l, boolean bl, boolean bl2) {
        int m = this.f_14792467;
        boolean bl3 = this.m_77935925(i, j);
        boolean bl4 = bl2 && bl;
        if (bl4) {
            float f = 0.25F + (1.0F + RealmsMth.m_71564150(this.f_25671602 * 0.5F)) * 0.25F;
            int n = 0xFF000000 | (int)(f * 64.0F) << 16 | (int)(f * 64.0F) << 8 | (int)(f * 64.0F) << 0;
            this.m_00772877(k - 2, l - 2, k + 18, l + 18, n, n);
            n = 0xFF000000 | (int)(f * 255.0F) << 16 | (int)(f * 255.0F) << 8 | (int)(f * 255.0F) << 0;
            this.m_00772877(k - 2, l - 2, k + 18, l - 1, n, n);
            this.m_00772877(k - 2, l - 2, k - 1, l + 18, n, n);
            this.m_00772877(k + 17, l - 2, k + 18, l + 18, n, n);
            this.m_00772877(k - 2, l + 17, k + 18, l + 18, n, n);
        }

        RealmsScreen.m_25897787("realms:textures/gui/realms/invite_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        boolean bl5 = bl2 && bl;
        RealmsScreen.m_83808953(k, l - 6, bl5 ? 16.0F : 0.0F, 0.0F, 15, 25, 31, 25);
        GlStateManager.popMatrix();
        boolean bl6 = bl2 && m != 0;
        if (bl6) {
            int o = (Math.min(m, 6) - 1) * 8;
            int p = (int)(Math.max(0.0F, Math.max(RealmsMth.m_71564150((10 + this.f_25671602) * 0.57F), RealmsMth.m_97628228(this.f_25671602 * 0.35F))) * -6.0F);
            RealmsScreen.m_25897787("realms:textures/gui/realms/invitation_icons.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.m_83808953(k + 4, l + 4 + p, o, bl3 ? 8.0F : 0.0F, 8, 8, 48, 16);
            GlStateManager.popMatrix();
        }

        int q = i + 12;
        int r = j;
        boolean bl7 = bl2 && bl3;
        if (bl7) {
            String string = m_05352511(m == 0 ? "mco.invites.nopending" : "mco.invites.pending");
            int s = this.m_60030915(string);
            this.m_00772877(q - 3, r - 3, q + s + 3, r + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, q, r, -1);
        }
    }

    private boolean m_77935925(double d, double e) {
        int i = this.getWidth() / 2 + 50;
        int j = this.getWidth() / 2 + 66;
        int k = 11;
        int l = 23;
        if (this.f_14792467 != 0) {
            i -= 3;
            j += 3;
            k -= 5;
            l += 5;
        }

        return i <= d && d <= j && k <= e && e <= l;
    }

    public void m_65231339(RealmsServer realmsServer, RealmsScreen realmsScreen) {
        if (realmsServer != null) {
            try {
                if (!this.f_32604653.tryLock(1L, TimeUnit.SECONDS)) {
                    return;
                }

                if (this.f_32604653.getHoldCount() > 1) {
                    return;
                }
            } catch (InterruptedException interruptedException) {
                return;
            }

            this.f_11220499 = true;
            this.m_35385642(realmsServer, realmsScreen);
        }
    }

    private void m_35385642(RealmsServer realmsServer, RealmsScreen realmsScreen) {
        C_27571446 c_27571446 = new C_27571446(realmsScreen, new C_04226737.C_87250214(this, realmsScreen, realmsServer, this.f_32604653));
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    private boolean m_48245734(RealmsServer realmsServer) {
        return realmsServer.f_07898594 != null && realmsServer.f_07898594.equals(Realms.m_33456782());
    }

    private boolean m_83058376(RealmsServer realmsServer) {
        return realmsServer.f_07898594 != null && realmsServer.f_07898594.equals(Realms.m_33456782()) && !realmsServer.f_69160603;
    }

    private void m_10350014(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/expired_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            this.f_53981863 = m_05352511("mco.selectServer.expired");
        }
    }

    private void m_30371050(int i, int j, int k, int l, int m) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/expires_soon_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        if (this.f_25671602 % 20 < 10) {
            RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            RealmsScreen.m_83808953(i, j, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            if (m <= 0) {
                this.f_53981863 = m_05352511("mco.selectServer.expires.soon");
            } else if (m == 1) {
                this.f_53981863 = m_05352511("mco.selectServer.expires.day");
            } else {
                this.f_53981863 = m_87326710("mco.selectServer.expires.days", m);
            }
        }
    }

    private void m_59265602(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/on_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            this.f_53981863 = m_05352511("mco.selectServer.open");
        }
    }

    private void m_24374506(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/off_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            this.f_53981863 = m_05352511("mco.selectServer.closed");
        }
    }

    private void m_58259552(int i, int j, int k, int l) {
        boolean bl = false;
        if (k >= i && k <= i + 28 && l >= j && l <= j + 28 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            bl = true;
        }

        RealmsScreen.m_25897787("realms:textures/gui/realms/leave_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, bl ? 28.0F : 0.0F, 0.0F, 28, 28, 56, 28);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_53981863 = m_05352511("mco.selectServer.leave");
        }
    }

    private void m_89062909(int i, int j, int k, int l) {
        boolean bl = false;
        if (k >= i && k <= i + 28 && l >= j && l <= j + 28 && l < this.getHeight() - 40 && l > 32 && !this.m_09378180()) {
            bl = true;
        }

        RealmsScreen.m_25897787("realms:textures/gui/realms/configure_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, bl ? 28.0F : 0.0F, 0.0F, 28, 28, 56, 28);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_53981863 = m_05352511("mco.selectServer.configure");
        }
    }

    protected void m_60728696(String string, int i, int j) {
        if (string != null) {
            int k = 0;
            int l = 0;

            for (String string2 : string.split("\n")) {
                int m = this.m_60030915(string2);
                if (m > l) {
                    l = m;
                }
            }

            int n = i - l - 5;
            int o = j;
            if (n < 0) {
                n = i + 12;
            }

            for (String string3 : string.split("\n")) {
                this.m_00772877(n - 3, o - (k == 0 ? 3 : 0) + k, n + l + 3, o + 8 + 3 + k, -1073741824, -1073741824);
                this.m_87518961(string3, n, o + k, 16777215);
                k += 10;
            }
        }
    }

    private void m_29595320(int i, int j, int k, int l, boolean bl) {
        boolean bl2 = false;
        if (i >= k && i <= k + 20 && j >= l && j <= l + 20) {
            bl2 = true;
        }

        RealmsScreen.m_25897787("realms:textures/gui/realms/questionmark.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(k, l, bl ? 20.0F : 0.0F, 0.0F, 20, 20, 40, 20);
        GlStateManager.popMatrix();
        if (bl2) {
            this.f_53981863 = m_05352511("mco.selectServer.info");
        }
    }

    private void m_70637233(int i, int j, boolean bl, int k, int l, boolean bl2, boolean bl3) {
        boolean bl4 = false;
        if (i >= k && i <= k + 20 && j >= l && j <= l + 20) {
            bl4 = true;
        }

        RealmsScreen.m_25897787("realms:textures/gui/realms/news_icon.png");
        if (bl3) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            GlStateManager.color(0.5F, 0.5F, 0.5F, 1.0F);
        }

        GlStateManager.pushMatrix();
        boolean bl5 = bl3 && bl2;
        RealmsScreen.m_83808953(k, l, bl5 ? 20.0F : 0.0F, 0.0F, 20, 20, 40, 20);
        GlStateManager.popMatrix();
        if (bl4 && bl3) {
            this.f_53981863 = m_05352511("mco.news");
        }

        if (bl && bl3) {
            int m = bl4
                ? 0
                : (int)(Math.max(0.0F, Math.max(RealmsMth.m_71564150((10 + this.f_25671602) * 0.57F), RealmsMth.m_97628228(this.f_25671602 * 0.35F))) * -6.0F);
            RealmsScreen.m_25897787("realms:textures/gui/realms/invitation_icons.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.m_83808953(k + 10, l + 2 + m, 40.0F, 0.0F, 8, 8, 48, 16);
            GlStateManager.popMatrix();
        }
    }

    private void m_48867119() {
        String string = "LOCAL!";
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.getWidth() / 2 - 25, 20.0F, 0.0F);
        GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scale(1.5F, 1.5F, 1.5F);
        this.m_77885516("LOCAL!", 0, 0, 8388479);
        GlStateManager.popMatrix();
    }

    private void m_44251931() {
        String string = "STAGE!";
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.getWidth() / 2 - 25, 20.0F, 0.0F);
        GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scale(1.5F, 1.5F, 1.5F);
        this.m_77885516("STAGE!", 0, 0, -256);
        GlStateManager.popMatrix();
    }

    public C_09149518 m_77815676() {
        return new C_09149518(this.f_49373186);
    }

    public void m_89709455() {
        if (this.m_09378180() && this.f_11231897) {
            this.f_11231897 = false;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_01242417 extends RealmsObjectSelectionList {
        public C_01242417() {
            super(C_09149518.this.getWidth(), C_09149518.this.getHeight(), 32, C_09149518.this.getHeight() - 40, 36);
        }

        @Override
        public boolean m_41267172() {
            return C_09149518.this.m_03346955(this);
        }

        @Override
        public boolean m_56852870(int i, int j, int k) {
            if (i != 257 && i != 32 && i != 335) {
                return false;
            }

            RealmListEntry realmListEntry = this.m_00350933();
            return realmListEntry == null ? super.m_56852870(i, j, k) : realmListEntry.mouseClicked(0.0, 0.0, 0);
        }

        @Override
        public boolean m_10802945(double d, double e, int i) {
            if (i == 0 && d < this.m_58016945() && e >= this.m_42306112() && e <= this.m_62043102()) {
                int j = C_09149518.this.f_81619138.m_09140019();
                int k = this.m_58016945();
                int l = (int)Math.floor(e - this.m_42306112()) - this.m_28572404() + this.m_81971655() - 4;
                int m = l / this.m_26910585();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.m_94345432()) {
                    this.m_46177587(l, m, d, e, this.m_01007253());
                    C_09149518.this.f_40533727 = C_09149518.this.f_40533727 + 7;
                    this.m_14799550(m);
                }

                return true;
            } else {
                return super.m_10802945(d, e, i);
            }
        }

        @Override
        public void m_14799550(int i) {
            this.m_39866239(i);
            if (i != -1) {
                RealmsServer realmsServer;
                if (C_09149518.this.m_74131887()) {
                    if (i == 0) {
                        Realms.m_48214290(RealmsScreen.m_05352511("mco.trial.message.line1"), RealmsScreen.m_05352511("mco.trial.message.line2"));
                        realmsServer = null;
                    } else {
                        realmsServer = C_09149518.this.f_62469738.get(i - 1);
                    }
                } else {
                    realmsServer = C_09149518.this.f_62469738.get(i);
                }

                C_09149518.this.m_59649337(realmsServer);
                if (realmsServer == null) {
                    C_09149518.this.f_04061919 = -1L;
                } else if (realmsServer.f_79840634 == RealmsServer.C_72251616.UNINITIALIZED) {
                    Realms.m_58352341(RealmsScreen.m_05352511("mco.selectServer.uninitialized") + RealmsScreen.m_05352511("mco.gui.button"));
                    C_09149518.this.f_04061919 = -1L;
                } else {
                    C_09149518.this.f_04061919 = realmsServer.f_78917313;
                    if (C_09149518.this.f_40533727 >= 10 && C_09149518.this.f_90688621.m_65274438()) {
                        C_09149518.this.m_65231339(C_09149518.this.m_66905500(C_09149518.this.f_04061919), C_09149518.this);
                    }

                    Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", realmsServer.f_35696117));
                }
            }
        }

        @Override
        public void m_46177587(int i, int j, double d, double e, int k) {
            if (C_09149518.this.m_74131887()) {
                if (j == 0) {
                    C_09149518.this.f_11231897 = true;
                    return;
                }

                j--;
            }

            if (j < C_09149518.this.f_62469738.size()) {
                RealmsServer realmsServer = C_09149518.this.f_62469738.get(j);
                if (realmsServer != null) {
                    if (realmsServer.f_79840634 == RealmsServer.C_72251616.UNINITIALIZED) {
                        C_09149518.this.f_04061919 = -1L;
                        Realms.setScreen(new C_49173144(realmsServer, C_09149518.this));
                    } else {
                        C_09149518.this.f_04061919 = realmsServer.f_78917313;
                    }

                    if (C_09149518.this.f_53981863 != null && C_09149518.this.f_53981863.equals(RealmsScreen.m_05352511("mco.selectServer.configure"))) {
                        C_09149518.this.f_04061919 = realmsServer.f_78917313;
                        C_09149518.this.m_56747295(realmsServer);
                    } else if (C_09149518.this.f_53981863 != null && C_09149518.this.f_53981863.equals(RealmsScreen.m_05352511("mco.selectServer.leave"))) {
                        C_09149518.this.f_04061919 = realmsServer.f_78917313;
                        C_09149518.this.m_41522869(realmsServer);
                    } else if (C_09149518.this.m_48245734(realmsServer) && realmsServer.f_69160603 && C_09149518.this.f_52809090) {
                        C_09149518.this.m_78756572();
                    }
                }
            }
        }

        @Override
        public int m_73253971() {
            return this.m_94345432() * 36;
        }

        @Override
        public int m_34484173() {
            return 300;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_12004935 extends RealmsButton {
        public C_12004935() {
            super(10, C_09149518.this.getWidth() - 37, 6, 20, 20, RealmsScreen.m_05352511("mco.selectServer.info"));
        }

        @Override
        public void m_87132460() {
            super.m_87132460();
        }

        @Override
        public void m_24171260(int i, int j, float f) {
            super.m_24171260(i, j, f);
        }

        @Override
        public void m_53785999(int i, int j, float f) {
            C_09149518.this.m_29595320(i, j, this.m_30457048(), this.m_66208207(), this.getProxy().isHovered());
        }

        @Override
        public void mouseClicked() {
            C_09149518.this.f_11231897 = !C_09149518.this.f_11231897;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_36795249 extends RealmsButton {
        public C_36795249() {
            super(8, C_09149518.this.getWidth() / 2 + 47, 6, 22, 22, "");
        }

        @Override
        public void m_87132460() {
            this.m_81866445(Realms.m_59894250(C_09149518.this.f_14792467 == 0 ? "mco.invites.nopending" : "mco.invites.pending"));
        }

        @Override
        public void m_24171260(int i, int j, float f) {
            super.m_24171260(i, j, f);
        }

        @Override
        public void mouseClicked() {
            C_41995671 c_41995671 = new C_41995671(C_09149518.this.f_49373186);
            Realms.setScreen(c_41995671);
        }

        @Override
        public void m_53785999(int i, int j, float f) {
            C_09149518.this.m_61737077(i, j, this.m_30457048(), this.m_66208207(), this.getProxy().isHovered(), this.m_65274438());
        }
    }

    @Environment(EnvType.CLIENT)
    class C_67851829 extends RealmsButton {
        public C_67851829() {
            super(11, C_09149518.this.m_11426050() + 4, C_09149518.this.m_31149252() + 4, 12, 12, RealmsScreen.m_05352511("mco.selectServer.close"));
        }

        @Override
        public void m_87132460() {
            super.m_87132460();
        }

        @Override
        public void m_24171260(int i, int j, float f) {
            super.m_24171260(i, j, f);
        }

        @Override
        public void m_53785999(int i, int j, float f) {
            RealmsScreen.m_25897787("realms:textures/gui/realms/cross_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.m_83808953(this.m_30457048(), this.m_66208207(), 0.0F, this.getProxy().isHovered() ? 12.0F : 0.0F, 12, 12, 12, 24);
            GlStateManager.popMatrix();
            if (this.getProxy().m_74503738(i, j)) {
                C_09149518.this.f_53981863 = this.getProxy().getMessage();
            }
        }

        @Override
        public void mouseClicked() {
            C_09149518.this.m_14396009();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_83446587 extends RealmListEntry {
        public C_83446587() {
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_93982449(i, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_09149518.this.f_11231897 = true;
            return true;
        }

        private void m_93982449(int i, int j, int k, int l, int m) {
            int n = k + 8;
            int o = 0;
            String string = RealmsScreen.m_05352511("mco.trial.message.line1") + "\\n" + RealmsScreen.m_05352511("mco.trial.message.line2");
            boolean bl = false;
            if (j <= l && l <= C_09149518.this.f_81619138.m_81971655() && k <= m && m <= k + 32) {
                bl = true;
            }

            int p = 8388479;
            if (bl && !C_09149518.this.m_09378180()) {
                p = 6077788;
            }

            for (String string2 : string.split("\\\\n")) {
                C_09149518.this.drawCenteredString(string2, C_09149518.this.getWidth() / 2, n + o, p);
                o += 10;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_87512872 extends RealmsButton {
        public C_87512872() {
            super(9, C_09149518.this.getWidth() - 62, 6, 20, 20, "");
        }

        @Override
        public void m_87132460() {
            this.m_81866445(Realms.m_59894250("mco.news"));
        }

        @Override
        public void m_24171260(int i, int j, float f) {
            super.m_24171260(i, j, f);
        }

        @Override
        public void mouseClicked() {
            if (C_09149518.this.f_56940266 != null) {
                C_87704077.m_92527118(C_09149518.this.f_56940266);
                if (C_09149518.this.f_30426993) {
                    C_82293542.C_73170288 c_73170288 = C_82293542.m_79092010();
                    c_73170288.f_45414769 = false;
                    C_09149518.this.f_30426993 = false;
                    C_82293542.m_09349465(c_73170288);
                }
            }
        }

        @Override
        public void m_53785999(int i, int j, float f) {
            C_09149518.this.m_70637233(i, j, C_09149518.this.f_30426993, this.m_30457048(), this.m_66208207(), this.getProxy().isHovered(), this.m_65274438());
        }
    }

    @Environment(EnvType.CLIENT)
    class C_89659265 extends RealmListEntry {
        final RealmsServer f_95338710;

        public C_89659265(RealmsServer realmsServer) {
            this.f_95338710 = realmsServer;
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_15891999(this.f_95338710, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (this.f_95338710.f_79840634 == RealmsServer.C_72251616.UNINITIALIZED) {
                C_09149518.this.f_04061919 = -1L;
                Realms.setScreen(new C_49173144(this.f_95338710, C_09149518.this));
            } else {
                C_09149518.this.f_04061919 = this.f_95338710.f_78917313;
            }

            return true;
        }

        private void m_15891999(RealmsServer realmsServer, int i, int j, int k, int l) {
            this.m_77063031(realmsServer, i + 36, j, k, l);
        }

        private void m_77063031(RealmsServer realmsServer, int i, int j, int k, int l) {
            if (realmsServer.f_79840634 == RealmsServer.C_72251616.UNINITIALIZED) {
                RealmsScreen.m_25897787("realms:textures/gui/realms/world_icon.png");
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableAlphaFunc();
                GlStateManager.pushMatrix();
                RealmsScreen.m_83808953(i + 10, j + 6, 0.0F, 0.0F, 40, 20, 40, 20);
                GlStateManager.popMatrix();
                float f = 0.5F + (1.0F + RealmsMth.m_71564150(C_09149518.this.f_25671602 * 0.25F)) * 0.25F;
                int m = 0xFF000000 | (int)(127.0F * f) << 16 | (int)(255.0F * f) << 8 | (int)(127.0F * f);
                C_09149518.this.drawCenteredString(RealmsScreen.m_05352511("mco.selectServer.uninitialized"), i + 10 + 40 + 75, j + 12, m);
            } else {
                int n = 225;
                int o = 2;
                if (realmsServer.f_69160603) {
                    C_09149518.this.m_10350014(i + 225 - 14, j + 2, k, l);
                } else if (realmsServer.f_79840634 == RealmsServer.C_72251616.CLOSED) {
                    C_09149518.this.m_24374506(i + 225 - 14, j + 2, k, l);
                } else if (C_09149518.this.m_48245734(realmsServer) && realmsServer.f_38956267 < 7) {
                    C_09149518.this.m_30371050(i + 225 - 14, j + 2, k, l, realmsServer.f_38956267);
                } else if (realmsServer.f_79840634 == RealmsServer.C_72251616.OPEN) {
                    C_09149518.this.m_59265602(i + 225 - 14, j + 2, k, l);
                }

                if (!C_09149518.this.m_48245734(realmsServer) && !C_09149518.f_17536901) {
                    C_09149518.this.m_58259552(i + 225, j + 2, k, l);
                } else {
                    C_09149518.this.m_89062909(i + 225, j + 2, k, l);
                }

                if (!"0".equals(realmsServer.f_97662301.f_08977170)) {
                    String string = C_54834762.GRAY + "" + realmsServer.f_97662301.f_08977170;
                    C_09149518.this.m_77885516(string, i + 207 - C_09149518.this.m_60030915(string), j + 3, 8421504);
                    if (k >= i + 207 - C_09149518.this.m_60030915(string)
                        && k <= i + 207
                        && l >= j + 1
                        && l <= j + 10
                        && l < C_09149518.this.getHeight() - 40
                        && l > 32
                        && !C_09149518.this.m_09378180()) {
                        C_09149518.this.f_53981863 = realmsServer.f_97662301.f_35899672;
                    }
                }

                if (C_09149518.this.m_48245734(realmsServer) && realmsServer.f_69160603) {
                    boolean bl = false;
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.enableBlend();
                    RealmsScreen.m_25897787("minecraft:textures/gui/widgets.png");
                    GlStateManager.pushMatrix();
                    GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                    String string2 = RealmsScreen.m_05352511("mco.selectServer.expiredList");
                    String string3 = RealmsScreen.m_05352511("mco.selectServer.expiredRenew");
                    if (realmsServer.f_70718986) {
                        string2 = RealmsScreen.m_05352511("mco.selectServer.expiredTrial");
                        string3 = RealmsScreen.m_05352511("mco.selectServer.expiredSubscribe");
                    }

                    int p = C_09149518.this.m_60030915(string3) + 17;
                    int q = 16;
                    int r = i + C_09149518.this.m_60030915(string2) + 8;
                    int s = j + 13;
                    if (k >= r && k < r + p && l > s && l <= s + 16 & l < C_09149518.this.getHeight() - 40 && l > 32 && !C_09149518.this.m_09378180()) {
                        bl = true;
                        C_09149518.this.f_52809090 = true;
                    }

                    int t = bl ? 2 : 1;
                    RealmsScreen.m_83808953(r, s, 0.0F, 46 + t * 20, p / 2, 8, 256, 256);
                    RealmsScreen.m_83808953(r + p / 2, s, 200 - p / 2, 46 + t * 20, p / 2, 8, 256, 256);
                    RealmsScreen.m_83808953(r, s + 8, 0.0F, 46 + t * 20 + 12, p / 2, 8, 256, 256);
                    RealmsScreen.m_83808953(r + p / 2, s + 8, 200 - p / 2, 46 + t * 20 + 12, p / 2, 8, 256, 256);
                    GlStateManager.popMatrix();
                    GlStateManager.disableBlend();
                    int u = j + 11 + 5;
                    int v = bl ? 16777120 : 16777215;
                    C_09149518.this.m_77885516(string2, i + 2, u + 1, 15553363);
                    C_09149518.this.drawCenteredString(string3, r + p / 2, u + 1, v);
                } else {
                    if (realmsServer.f_06215524.equals(RealmsServer.C_50513764.MINIGAME)) {
                        int w = 13413468;
                        String string4 = RealmsScreen.m_05352511("mco.selectServer.minigame") + " ";
                        int x = C_09149518.this.m_60030915(string4);
                        C_09149518.this.m_77885516(string4, i + 2, j + 12, 13413468);
                        C_09149518.this.m_77885516(realmsServer.m_45262397(), i + 2 + x, j + 12, 7105644);
                    } else {
                        C_09149518.this.m_77885516(realmsServer.m_28769412(), i + 2, j + 12, 7105644);
                    }

                    if (!C_09149518.this.m_48245734(realmsServer)) {
                        C_09149518.this.m_77885516(realmsServer.f_29277878, i + 2, j + 12 + 11, 5000268);
                    }
                }

                C_09149518.this.m_77885516(realmsServer.m_20517215(), i + 2, j + 1, 16777215);
                C_92564577.m_79902059(realmsServer.f_07898594, () -> {
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    RealmsScreen.m_33853223(i - 36, j, 8.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                    RealmsScreen.m_33853223(i - 36, j, 40.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                });
            }
        }
    }
}

