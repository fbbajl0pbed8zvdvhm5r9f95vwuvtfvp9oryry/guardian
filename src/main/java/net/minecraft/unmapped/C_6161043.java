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
public class C_6161043 extends RealmsScreen {
    private static final Logger f_6410535 = LogManager.getLogger();
    private static boolean f_1949166;
    private final RateLimiter f_1053896;
    private boolean f_8386912;
    private static final String[] f_0957980 = new String[]{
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
    private static final C_1023020 f_6720801 = new C_1023020();
    private static int f_1836683 = -1;
    private final RealmsScreen f_7701888;
    private volatile C_6161043.C_6255483 f_8665283;
    private long f_6623474 = -1L;
    private RealmsButton f_7717598;
    private RealmsButton f_6721820;
    private RealmsButton f_5889751;
    private RealmsButton f_5788092;
    private RealmsButton f_5113919;
    private String f_3749577;
    private List<RealmsServer> f_5550547 = Lists.newArrayList();
    private volatile int f_9559654;
    private int f_4439939;
    private static volatile boolean f_1872559;
    private static volatile boolean f_5261759;
    private static volatile boolean f_9999310;
    private boolean f_9311644;
    private boolean f_3296505;
    private boolean f_2532778;
    private volatile boolean f_5562413;
    private volatile boolean f_9195839;
    private volatile boolean f_4364600;
    private volatile boolean f_3806171;
    private volatile String f_6783155;
    private int f_3192414;
    private int f_8909965;
    private boolean f_3184071;
    private static RealmsScreen f_3734222;
    private static boolean f_9821045;
    private List<C_1030476> f_6596214;
    private int f_2478250;
    private ReentrantLock f_7591812 = new ReentrantLock();
    private boolean f_0855495;
    private C_6161043.C_9111588 f_9017754;
    private C_6161043.C_8465343 f_9192379;
    private C_6161043.C_1159492 f_7736366;
    private RealmsButton f_9932153;
    private RealmsButton f_0528018;
    private RealmsButton f_2565880;

    public C_6161043(RealmsScreen realmsScreen) {
        this.f_7701888 = realmsScreen;
        this.f_1053896 = RateLimiter.create(0.016666668F);
    }

    public boolean m_7310098() {
        if (this.m_5929742() && this.f_9311644) {
            if (this.f_5562413 && !this.f_9195839) {
                return true;
            }

            for (RealmsServer realmsServer : this.f_5550547) {
                if (realmsServer.ownerUUID.equals(Realms.getUUID())) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean m_5268456() {
        if (!this.m_5929742() || !this.f_9311644) {
            return false;
        } else if (this.f_3296505) {
            return true;
        } else {
            return this.f_5562413 && !this.f_9195839 && this.f_5550547.isEmpty() ? true : this.f_5550547.isEmpty();
        }
    }

    @Override
    public void init() {
        this.f_6596214 = Lists.newArrayList(
            new C_1030476(new char[]{'3', '2', '1', '4', '5', '6'}, () -> f_1949166 = !f_1949166),
            new C_1030476(new char[]{'9', '8', '7', '1', '2', '3'}, () -> {
                if (C_5868496.f_2369322.equals(C_5868496.C_2153002.f_0635174)) {
                    this.m_0162605();
                } else {
                    this.m_1418944();
                }
            }),
            new C_1030476(new char[]{'9', '8', '7', '4', '5', '6'}, () -> {
                if (C_5868496.f_2369322.equals(C_5868496.C_2153002.f_1676347)) {
                    this.m_0162605();
                } else {
                    this.m_2061912();
                }
            })
        );
        if (f_3734222 != null) {
            Realms.setScreen(f_3734222);
        } else {
            this.f_7591812 = new ReentrantLock();
            if (f_9999310 && !this.m_5929742()) {
                this.m_5467477();
            }

            this.m_9972356();
            this.m_6585406();
            if (!this.f_8386912) {
                Realms.setConnectedToRealms(false);
            }

            this.setKeyboardHandlerSendRepeatsToGui(true);
            if (this.m_5929742()) {
                f_6720801.m_0932414();
            }

            this.f_4364600 = false;
            this.m_1375441();
        }
    }

    private boolean m_5929742() {
        return f_5261759 && f_1872559;
    }

    public void m_6016029() {
        this.buttonsAdd(
            this.f_5788092 = new RealmsButton(1, this.width() / 2 - 190, this.height() - 32, 90, 20, getLocalizedString("mco.selectServer.configure")) {
                @Override
                public void onPress() {
                    C_6161043.this.m_6549142(C_6161043.this.m_7283546(C_6161043.this.f_6623474));
                }
            }
        );
        this.buttonsAdd(this.f_7717598 = new RealmsButton(3, this.width() / 2 - 93, this.height() - 32, 90, 20, getLocalizedString("mco.selectServer.play")) {
            @Override
            public void onPress() {
                C_6161043.this.m_0927281();
            }
        });
        this.buttonsAdd(this.f_6721820 = new RealmsButton(2, this.width() / 2 + 4, this.height() - 32, 90, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                if (!C_6161043.this.f_2532778) {
                    Realms.setScreen(C_6161043.this.f_7701888);
                }
            }
        });
        this.buttonsAdd(
            this.f_5889751 = new RealmsButton(0, this.width() / 2 + 100, this.height() - 32, 90, 20, getLocalizedString("mco.selectServer.expiredRenew")) {
                @Override
                public void onPress() {
                    C_6161043.this.m_2772272();
                }
            }
        );
        this.buttonsAdd(
            this.f_5113919 = new RealmsButton(7, this.width() / 2 - 202, this.height() - 32, 90, 20, getLocalizedString("mco.selectServer.leave")) {
                @Override
                public void onPress() {
                    C_6161043.this.m_9211459(C_6161043.this.m_7283546(C_6161043.this.f_6623474));
                }
            }
        );
        this.buttonsAdd(this.f_9192379 = new C_6161043.C_8465343());
        this.buttonsAdd(this.f_7736366 = new C_6161043.C_1159492());
        this.buttonsAdd(this.f_9017754 = new C_6161043.C_9111588());
        this.buttonsAdd(this.f_2565880 = new C_6161043.C_4330742());
        this.buttonsAdd(
            this.f_9932153 = new RealmsButton(6, this.width() / 2 + 52, this.m_5861323() + 137 - 20, 98, 20, getLocalizedString("mco.selectServer.trial")) {
                @Override
                public void onPress() {
                    C_6161043.this.m_5194966();
                }
            }
        );
        this.buttonsAdd(
            this.f_0528018 = new RealmsButton(5, this.width() / 2 + 52, this.m_5861323() + 160 - 20, 98, 20, getLocalizedString("mco.selectServer.buy")) {
                @Override
                public void onPress() {
                    C_1506493.m_6906201("https://minecraft.net/realms");
                }
            }
        );
        RealmsServer realmsServer = this.m_7283546(this.f_6623474);
        this.m_1198094(realmsServer);
    }

    private void m_1198094(RealmsServer realmsServer) {
        this.f_7717598.active(this.m_8927398(realmsServer) && !this.m_5268456());
        this.f_5889751.setVisible(this.m_9418832(realmsServer));
        this.f_5788092.setVisible(this.m_8571696(realmsServer));
        this.f_5113919.setVisible(this.m_4797307(realmsServer));
        boolean bl = this.m_5268456() && this.f_5562413 && !this.f_9195839;
        this.f_9932153.setVisible(bl);
        this.f_9932153.active(bl);
        this.f_0528018.setVisible(this.m_5268456());
        this.f_2565880.setVisible(this.m_5268456() && this.f_3296505);
        this.f_5889751.active(!this.m_5268456());
        this.f_5788092.active(!this.m_5268456());
        this.f_5113919.active(!this.m_5268456());
        this.f_7736366.active(true);
        this.f_9192379.active(true);
        this.f_6721820.active(true);
        this.f_9017754.active(!this.m_5268456());
    }

    private boolean m_4311854() {
        return (!this.m_5268456() || this.f_3296505) && this.m_5929742() && this.f_9311644;
    }

    private boolean m_8927398(RealmsServer realmsServer) {
        return realmsServer != null && !realmsServer.expired && realmsServer.state == RealmsServer.b.f_1078129;
    }

    private boolean m_9418832(RealmsServer realmsServer) {
        return realmsServer != null && realmsServer.expired && this.m_4240405(realmsServer);
    }

    private boolean m_8571696(RealmsServer realmsServer) {
        return realmsServer != null && this.m_4240405(realmsServer);
    }

    private boolean m_4797307(RealmsServer realmsServer) {
        return realmsServer != null && !this.m_4240405(realmsServer);
    }

    public void m_1375441() {
        if (this.m_5929742() && this.f_9311644) {
            this.m_6016029();
        }

        this.f_8665283 = new C_6161043.C_6255483();
        if (f_1836683 != -1) {
            this.f_8665283.scroll(f_1836683);
        }

        this.addWidget(this.f_8665283);
        this.focusOn(this.f_8665283);
    }

    @Override
    public void tick() {
        this.tickButtons();
        this.f_2532778 = false;
        this.f_4439939++;
        this.f_2478250--;
        if (this.f_2478250 < 0) {
            this.f_2478250 = 0;
        }

        if (this.m_5929742()) {
            f_6720801.m_3551912();
            if (f_6720801.m_2047935(C_1023020.C_9092118.f_6416895)) {
                List<RealmsServer> list = f_6720801.m_7320283();
                this.f_8665283.clear();
                boolean bl = !this.f_9311644;
                if (bl) {
                    this.f_9311644 = true;
                }

                if (list != null) {
                    boolean bl2 = false;

                    for (RealmsServer realmsServer : list) {
                        if (this.m_5812922(realmsServer)) {
                            bl2 = true;
                        }
                    }

                    this.f_5550547 = list;
                    if (this.m_7310098()) {
                        this.f_8665283.addEntry(new C_6161043.C_6345156());
                    }

                    for (RealmsServer realmsServer2 : this.f_5550547) {
                        this.f_8665283.addEntry(new C_6161043.C_2794032(realmsServer2));
                    }

                    if (!f_9821045 && bl2) {
                        f_9821045 = true;
                        this.m_4278443();
                    }
                }

                if (bl) {
                    this.m_6016029();
                }
            }

            if (f_6720801.m_2047935(C_1023020.C_9092118.f_7221767)) {
                this.f_9559654 = f_6720801.m_9088665();
                if (this.f_9559654 > 0 && this.f_1053896.tryAcquire(1)) {
                    Realms.narrateNow(getLocalizedString("mco.configure.world.invite.narration", this.f_9559654));
                }
            }

            if (f_6720801.m_2047935(C_1023020.C_9092118.f_2288756) && !this.f_9195839) {
                boolean bl3 = f_6720801.m_3091265();
                if (bl3 != this.f_5562413 && this.m_5268456()) {
                    this.f_5562413 = bl3;
                    this.f_4364600 = false;
                } else {
                    this.f_5562413 = bl3;
                }
            }

            if (f_6720801.m_2047935(C_1023020.C_9092118.f_2099978)) {
                RealmsServerPlayerLists realmsServerPlayerLists = f_6720801.m_7610070();

                for (RealmsServerPlayerList realmsServerPlayerList : realmsServerPlayerLists.servers) {
                    for (RealmsServer realmsServer3 : this.f_5550547) {
                        if (realmsServer3.f_4106262 == realmsServerPlayerList.serverId) {
                            realmsServer3.updateServerPing(realmsServerPlayerList);
                            break;
                        }
                    }
                }
            }

            if (f_6720801.m_2047935(C_1023020.C_9092118.f_4427137)) {
                this.f_3806171 = f_6720801.m_6000913();
                this.f_6783155 = f_6720801.m_3914584();
            }

            f_6720801.m_9677566();
            if (this.m_5268456()) {
                this.f_8909965++;
            }

            if (this.f_9017754 != null) {
                this.f_9017754.setVisible(this.m_4311854());
            }
        }
    }

    private void m_2448229(String string) {
        Realms.setClipboard(string);
        C_1506493.m_6906201(string);
    }

    private void m_4278443() {
        (new Thread() {
            @Override
            public void run() {
                List<RegionPingResult> list = C_2507640.m_4655317();
                C_5868496 c_5868496 = C_5868496.m_9436733();
                PingResult pingResult = new PingResult();
                pingResult.pingResults = list;
                pingResult.worldIds = C_6161043.this.m_7990923();

                try {
                    c_5868496.m_0668243(pingResult);
                } catch (Throwable throwable) {
                    C_6161043.f_6410535.warn("Could not send ping result to Realms: ", throwable);
                }
            }
        }).start();
    }

    private List<Long> m_7990923() {
        List<Long> list = new ArrayList<>();

        for (RealmsServer realmsServer : this.f_5550547) {
            if (this.m_5812922(realmsServer)) {
                list.add(realmsServer.f_4106262);
            }
        }

        return list;
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
        this.m_4150719();
    }

    public void m_0531731(boolean bl) {
        this.f_9195839 = bl;
    }

    private void m_0927281() {
        RealmsServer realmsServer = this.m_7283546(this.f_6623474);
        if (realmsServer != null) {
            this.m_2946318(realmsServer, this);
        }
    }

    private void m_2772272() {
        RealmsServer realmsServer = this.m_7283546(this.f_6623474);
        if (realmsServer != null) {
            String string = "https://account.mojang.com/buy/realms?sid="
                + realmsServer.remoteSubscriptionId
                + "&pid="
                + Realms.getUUID()
                + "&ref="
                + (realmsServer.expiredTrial ? "expiredTrial" : "expiredRealm");
            this.m_2448229(string);
        }
    }

    private void m_5194966() {
        if (this.f_5562413 && !this.f_9195839) {
            Realms.setScreen(new C_5180506(this));
        }
    }

    private void m_9972356() {
        if (!f_9999310) {
            f_9999310 = true;
            (new Thread("MCO Compatability Checker #1") {
                    @Override
                    public void run() {
                        C_5868496 c_5868496 = C_5868496.m_9436733();

                        try {
                            C_5868496.C_8923252 c_8923252 = c_5868496.m_7665043();
                            if (c_8923252.equals(C_5868496.C_8923252.f_2837587)) {
                                C_6161043.f_3734222 = new C_6774092(C_6161043.this.f_7701888, true);
                                Realms.setScreen(C_6161043.f_3734222);
                            } else if (c_8923252.equals(C_5868496.C_8923252.f_2094176)) {
                                C_6161043.f_3734222 = new C_6774092(C_6161043.this.f_7701888, false);
                                Realms.setScreen(C_6161043.f_3734222);
                            } else {
                                C_6161043.this.m_5467477();
                            }
                        } catch (C_7267878 c_7267878) {
                            C_6161043.f_9999310 = false;
                            C_6161043.f_6410535.error("Couldn't connect to realms: ", c_7267878.toString());
                            if (c_7267878.f_9810545 == 401) {
                                C_6161043.f_3734222 = new C_2567058(
                                    RealmsScreen.getLocalizedString("mco.error.invalid.session.title"),
                                    RealmsScreen.getLocalizedString("mco.error.invalid.session.message"),
                                    C_6161043.this.f_7701888
                                );
                                Realms.setScreen(C_6161043.f_3734222);
                            } else {
                                Realms.setScreen(new C_2567058(c_7267878, C_6161043.this.f_7701888));
                            }
                        } catch (IOException iOException) {
                            C_6161043.f_9999310 = false;
                            C_6161043.f_6410535.error("Couldn't connect to realms: ", iOException.getMessage());
                            Realms.setScreen(new C_2567058(iOException.getMessage(), C_6161043.this.f_7701888));
                        }
                    }
                })
                .start();
        }
    }

    private void m_6585406() {
    }

    private void m_5467477() {
        (new Thread("MCO Compatability Checker #1") {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    Boolean boolean_ = c_5868496.m_3704969();
                    if (boolean_) {
                        C_6161043.f_6410535.info("Realms is available for this user");
                        C_6161043.f_1872559 = true;
                    } else {
                        C_6161043.f_6410535.info("Realms is not available for this user");
                        C_6161043.f_1872559 = false;
                        Realms.setScreen(new C_5544960(C_6161043.this.f_7701888));
                    }

                    C_6161043.f_5261759 = true;
                } catch (C_7267878 c_7267878) {
                    C_6161043.f_6410535.error("Couldn't connect to realms: ", c_7267878.toString());
                    Realms.setScreen(new C_2567058(c_7267878, C_6161043.this.f_7701888));
                } catch (IOException iOException) {
                    C_6161043.f_6410535.error("Couldn't connect to realms: ", iOException.getMessage());
                    Realms.setScreen(new C_2567058(iOException.getMessage(), C_6161043.this.f_7701888));
                }
            }
        }).start();
    }

    private void m_1418944() {
        if (!C_5868496.f_2369322.equals(C_5868496.C_2153002.f_0635174)) {
            (new Thread("MCO Stage Availability Checker #1") {
                @Override
                public void run() {
                    C_5868496 c_5868496 = C_5868496.m_9436733();

                    try {
                        Boolean boolean_ = c_5868496.m_7992346();
                        if (boolean_) {
                            C_5868496.m_4634751();
                            C_6161043.f_6410535.info("Switched to stage");
                            C_6161043.f_6720801.m_0932414();
                        }
                    } catch (C_7267878 c_7267878) {
                        C_6161043.f_6410535.error("Couldn't connect to Realms: " + c_7267878);
                    } catch (IOException iOException) {
                        C_6161043.f_6410535.error("Couldn't parse response connecting to Realms: " + iOException.getMessage());
                    }
                }
            }).start();
        }
    }

    private void m_2061912() {
        if (!C_5868496.f_2369322.equals(C_5868496.C_2153002.f_1676347)) {
            (new Thread("MCO Local Availability Checker #1") {
                @Override
                public void run() {
                    C_5868496 c_5868496 = C_5868496.m_9436733();

                    try {
                        Boolean boolean_ = c_5868496.m_7992346();
                        if (boolean_) {
                            C_5868496.m_8012386();
                            C_6161043.f_6410535.info("Switched to local");
                            C_6161043.f_6720801.m_0932414();
                        }
                    } catch (C_7267878 c_7267878) {
                        C_6161043.f_6410535.error("Couldn't connect to Realms: " + c_7267878);
                    } catch (IOException iOException) {
                        C_6161043.f_6410535.error("Couldn't parse response connecting to Realms: " + iOException.getMessage());
                    }
                }
            }).start();
        }
    }

    private void m_0162605() {
        C_5868496.m_8495509();
        f_6720801.m_0932414();
    }

    private void m_4150719() {
        f_6720801.m_9333557();
    }

    private void m_6549142(RealmsServer realmsServer) {
        if (Realms.getUUID().equals(realmsServer.ownerUUID) || f_1949166) {
            this.m_0271933();
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.openScreen(new C_0177623(this, realmsServer.f_4106262).getProxy()));
        }
    }

    private void m_9211459(RealmsServer realmsServer) {
        if (!Realms.getUUID().equals(realmsServer.ownerUUID)) {
            this.m_0271933();
            String string = getLocalizedString("mco.configure.world.leave.question.line1");
            String string2 = getLocalizedString("mco.configure.world.leave.question.line2");
            Realms.setScreen(new C_3837996(this, C_3837996.C_5246861.f_4400093, string, string2, true, 4));
        }
    }

    private void m_0271933() {
        f_1836683 = this.f_8665283.getScroll();
    }

    private RealmsServer m_7283546(long l) {
        for (RealmsServer realmsServer : this.f_5550547) {
            if (realmsServer.f_4106262 == l) {
                return realmsServer;
            }
        }

        return null;
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 4) {
            if (bl) {
                (new Thread("Realms-leave-server") {
                    @Override
                    public void run() {
                        try {
                            RealmsServer realmsServer = C_6161043.this.m_7283546(C_6161043.this.f_6623474);
                            if (realmsServer != null) {
                                C_5868496 c_5868496 = C_5868496.m_9436733();
                                c_5868496.m_9981120(realmsServer.f_4106262);
                                C_6161043.f_6720801.m_8979837(realmsServer);
                                C_6161043.this.f_5550547.remove(realmsServer);
                                C_6161043.this.f_6623474 = -1L;
                                C_6161043.this.f_7717598.active(false);
                            }
                        } catch (C_7267878 c_7267878) {
                            C_6161043.f_6410535.error("Couldn't configure world");
                            Realms.setScreen(new C_2567058(c_7267878, C_6161043.this));
                        }
                    }
                }).start();
            }

            Realms.setScreen(this);
        }
    }

    public void m_2246118() {
        this.f_6623474 = -1L;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                this.f_6596214.forEach(C_1030476::m_6984287);
                this.m_4160125();
                return true;
            default:
                return super.keyPressed(i, j, k);
        }
    }

    private void m_4160125() {
        if (this.m_5268456() && this.f_3296505) {
            this.f_3296505 = false;
        } else {
            Realms.setScreen(this.f_7701888);
        }
    }

    @Override
    public boolean charTyped(char c, int i) {
        this.f_6596214.forEach(c_1030476 -> c_1030476.m_9794185(c));
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_0855495 = false;
        this.f_3749577 = null;
        this.renderBackground();
        this.f_8665283.render(i, j, f);
        this.m_9390079(this.width() / 2 - 50, 7);
        if (C_5868496.f_2369322.equals(C_5868496.C_2153002.f_0635174)) {
            this.m_2233773();
        }

        if (C_5868496.f_2369322.equals(C_5868496.C_2153002.f_1676347)) {
            this.m_9311256();
        }

        if (this.m_5268456()) {
            this.m_9693450(i, j);
        } else {
            if (this.f_4364600) {
                this.m_1198094(null);
                if (!this.hasWidget(this.f_8665283)) {
                    this.addWidget(this.f_8665283);
                }

                RealmsServer realmsServer = this.m_7283546(this.f_6623474);
                this.f_7717598.active(this.m_8927398(realmsServer));
            }

            this.f_4364600 = false;
        }

        super.render(i, j, f);
        if (this.f_3749577 != null) {
            this.m_3802394(this.f_3749577, i, j);
        }

        if (this.f_5562413 && !this.f_9195839 && this.m_5268456()) {
            RealmsScreen.bind("realms:textures/gui/realms/trial_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            int k = 8;
            int l = 8;
            int m = 0;
            if ((System.currentTimeMillis() / 800L & 1L) == 1L) {
                m = 8;
            }

            RealmsScreen.blit(
                this.f_9932153.m_3143610() + this.f_9932153.getWidth() - 8 - 4,
                this.f_9932153.m_7400977() + this.f_9932153.getHeight() / 2 - 4,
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

    private void m_9390079(int i, int j) {
        RealmsScreen.bind("realms:textures/gui/title/realms.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        RealmsScreen.blit(i * 2, j * 2 - 5, 0.0F, 0.0F, 200, 50, 200, 50);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.m_9022034(d, e) && this.f_3296505) {
            this.f_3296505 = false;
            this.f_2532778 = true;
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    private boolean m_9022034(double d, double e) {
        int i = this.m_6697249();
        int j = this.m_5861323();
        return d < i - 5 || d > i + 315 || e < j - 5 || e > j + 171;
    }

    private void m_9693450(int i, int j) {
        int k = this.m_6697249();
        int l = this.m_5861323();
        String string = getLocalizedString("mco.selectServer.popup");
        List<String> list = this.fontSplit(string, 100);
        if (!this.f_4364600) {
            this.f_3192414 = 0;
            this.f_8909965 = 0;
            this.f_3184071 = true;
            this.m_1198094(null);
            if (this.hasWidget(this.f_8665283)) {
                this.removeWidget(this.f_8665283);
            }

            Realms.narrateNow(string);
        }

        if (this.f_9311644) {
            this.f_4364600 = true;
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.7F);
        GlStateManager.enableBlend();
        RealmsScreen.bind("realms:textures/gui/realms/darken.png");
        GlStateManager.pushMatrix();
        int m = 0;
        int n = 32;
        RealmsScreen.blit(0, 32, 0.0F, 0.0F, this.width(), this.height() - 40 - 32, 310, 166);
        GlStateManager.popMatrix();
        GlStateManager.disableBlend();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RealmsScreen.bind("realms:textures/gui/realms/popup.png");
        GlStateManager.pushMatrix();
        RealmsScreen.blit(k, l, 0.0F, 0.0F, 310, 166, 310, 166);
        GlStateManager.popMatrix();
        RealmsScreen.bind(f_0957980[this.f_3192414]);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(k + 7, l + 7, 0.0F, 0.0F, 195, 152, 195, 152);
        GlStateManager.popMatrix();
        if (this.f_8909965 % 95 < 5) {
            if (!this.f_3184071) {
                if (this.f_3192414 == f_0957980.length - 1) {
                    this.f_3192414 = 0;
                } else {
                    this.f_3192414++;
                }

                this.f_3184071 = true;
            }
        } else {
            this.f_3184071 = false;
        }

        int o = 0;

        for (String string2 : list) {
            int var10002 = this.width() / 2 + 52;
            o++;
            this.drawString(string2, var10002, l + 10 * o - 3, 5000268, false);
        }
    }

    private int m_6697249() {
        return (this.width() - 310) / 2;
    }

    private int m_5861323() {
        return this.height() / 2 - 80;
    }

    private void m_2082235(int i, int j, int k, int l, boolean bl, boolean bl2) {
        int m = this.f_9559654;
        boolean bl3 = this.m_0356689(i, j);
        boolean bl4 = bl2 && bl;
        if (bl4) {
            float f = 0.25F + (1.0F + RealmsMth.sin(this.f_4439939 * 0.5F)) * 0.25F;
            int n = 0xFF000000 | (int)(f * 64.0F) << 16 | (int)(f * 64.0F) << 8 | (int)(f * 64.0F) << 0;
            this.fillGradient(k - 2, l - 2, k + 18, l + 18, n, n);
            n = 0xFF000000 | (int)(f * 255.0F) << 16 | (int)(f * 255.0F) << 8 | (int)(f * 255.0F) << 0;
            this.fillGradient(k - 2, l - 2, k + 18, l - 1, n, n);
            this.fillGradient(k - 2, l - 2, k - 1, l + 18, n, n);
            this.fillGradient(k + 17, l - 2, k + 18, l + 18, n, n);
            this.fillGradient(k - 2, l + 17, k + 18, l + 18, n, n);
        }

        RealmsScreen.bind("realms:textures/gui/realms/invite_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        boolean bl5 = bl2 && bl;
        RealmsScreen.blit(k, l - 6, bl5 ? 16.0F : 0.0F, 0.0F, 15, 25, 31, 25);
        GlStateManager.popMatrix();
        boolean bl6 = bl2 && m != 0;
        if (bl6) {
            int o = (Math.min(m, 6) - 1) * 8;
            int p = (int)(Math.max(0.0F, Math.max(RealmsMth.sin((10 + this.f_4439939) * 0.57F), RealmsMth.cos(this.f_4439939 * 0.35F))) * -6.0F);
            RealmsScreen.bind("realms:textures/gui/realms/invitation_icons.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.blit(k + 4, l + 4 + p, o, bl3 ? 8.0F : 0.0F, 8, 8, 48, 16);
            GlStateManager.popMatrix();
        }

        int q = i + 12;
        int r = j;
        boolean bl7 = bl2 && bl3;
        if (bl7) {
            String string = getLocalizedString(m == 0 ? "mco.invites.nopending" : "mco.invites.pending");
            int s = this.fontWidth(string);
            this.fillGradient(q - 3, r - 3, q + s + 3, r + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, q, r, -1);
        }
    }

    private boolean m_0356689(double d, double e) {
        int i = this.width() / 2 + 50;
        int j = this.width() / 2 + 66;
        int k = 11;
        int l = 23;
        if (this.f_9559654 != 0) {
            i -= 3;
            j += 3;
            k -= 5;
            l += 5;
        }

        return i <= d && d <= j && k <= e && e <= l;
    }

    public void m_2946318(RealmsServer realmsServer, RealmsScreen realmsScreen) {
        if (realmsServer != null) {
            try {
                if (!this.f_7591812.tryLock(1L, TimeUnit.SECONDS)) {
                    return;
                }

                if (this.f_7591812.getHoldCount() > 1) {
                    return;
                }
            } catch (InterruptedException interruptedException) {
                return;
            }

            this.f_8386912 = true;
            this.m_1727636(realmsServer, realmsScreen);
        }
    }

    private void m_1727636(RealmsServer realmsServer, RealmsScreen realmsScreen) {
        C_9684604 c_9684604 = new C_9684604(realmsScreen, new C_2995418.C_1980755(this, realmsScreen, realmsServer, this.f_7591812));
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    private boolean m_4240405(RealmsServer realmsServer) {
        return realmsServer.ownerUUID != null && realmsServer.ownerUUID.equals(Realms.getUUID());
    }

    private boolean m_5812922(RealmsServer realmsServer) {
        return realmsServer.ownerUUID != null && realmsServer.ownerUUID.equals(Realms.getUUID()) && !realmsServer.expired;
    }

    private void m_8893114(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/expired_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            this.f_3749577 = getLocalizedString("mco.selectServer.expired");
        }
    }

    private void m_7365330(int i, int j, int k, int l, int m) {
        RealmsScreen.bind("realms:textures/gui/realms/expires_soon_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        if (this.f_4439939 % 20 < 10) {
            RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            RealmsScreen.blit(i, j, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            if (m <= 0) {
                this.f_3749577 = getLocalizedString("mco.selectServer.expires.soon");
            } else if (m == 1) {
                this.f_3749577 = getLocalizedString("mco.selectServer.expires.day");
            } else {
                this.f_3749577 = getLocalizedString("mco.selectServer.expires.days", m);
            }
        }
    }

    private void m_2235147(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/on_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            this.f_3749577 = getLocalizedString("mco.selectServer.open");
        }
    }

    private void m_3619229(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/off_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            this.f_3749577 = getLocalizedString("mco.selectServer.closed");
        }
    }

    private void m_8593326(int i, int j, int k, int l) {
        boolean bl = false;
        if (k >= i && k <= i + 28 && l >= j && l <= j + 28 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            bl = true;
        }

        RealmsScreen.bind("realms:textures/gui/realms/leave_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, bl ? 28.0F : 0.0F, 0.0F, 28, 28, 56, 28);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_3749577 = getLocalizedString("mco.selectServer.leave");
        }
    }

    private void m_8546716(int i, int j, int k, int l) {
        boolean bl = false;
        if (k >= i && k <= i + 28 && l >= j && l <= j + 28 && l < this.height() - 40 && l > 32 && !this.m_5268456()) {
            bl = true;
        }

        RealmsScreen.bind("realms:textures/gui/realms/configure_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, bl ? 28.0F : 0.0F, 0.0F, 28, 28, 56, 28);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_3749577 = getLocalizedString("mco.selectServer.configure");
        }
    }

    protected void m_3802394(String string, int i, int j) {
        if (string != null) {
            int k = 0;
            int l = 0;

            for (String string2 : string.split("\n")) {
                int m = this.fontWidth(string2);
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
                this.fillGradient(n - 3, o - (k == 0 ? 3 : 0) + k, n + l + 3, o + 8 + 3 + k, -1073741824, -1073741824);
                this.fontDrawShadow(string3, n, o + k, 16777215);
                k += 10;
            }
        }
    }

    private void m_9406307(int i, int j, int k, int l, boolean bl) {
        boolean bl2 = false;
        if (i >= k && i <= k + 20 && j >= l && j <= l + 20) {
            bl2 = true;
        }

        RealmsScreen.bind("realms:textures/gui/realms/questionmark.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(k, l, bl ? 20.0F : 0.0F, 0.0F, 20, 20, 40, 20);
        GlStateManager.popMatrix();
        if (bl2) {
            this.f_3749577 = getLocalizedString("mco.selectServer.info");
        }
    }

    private void m_0060860(int i, int j, boolean bl, int k, int l, boolean bl2, boolean bl3) {
        boolean bl4 = false;
        if (i >= k && i <= k + 20 && j >= l && j <= l + 20) {
            bl4 = true;
        }

        RealmsScreen.bind("realms:textures/gui/realms/news_icon.png");
        if (bl3) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            GlStateManager.color4f(0.5F, 0.5F, 0.5F, 1.0F);
        }

        GlStateManager.pushMatrix();
        boolean bl5 = bl3 && bl2;
        RealmsScreen.blit(k, l, bl5 ? 20.0F : 0.0F, 0.0F, 20, 20, 40, 20);
        GlStateManager.popMatrix();
        if (bl4 && bl3) {
            this.f_3749577 = getLocalizedString("mco.news");
        }

        if (bl && bl3) {
            int m = bl4 ? 0 : (int)(Math.max(0.0F, Math.max(RealmsMth.sin((10 + this.f_4439939) * 0.57F), RealmsMth.cos(this.f_4439939 * 0.35F))) * -6.0F);
            RealmsScreen.bind("realms:textures/gui/realms/invitation_icons.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.blit(k + 10, l + 2 + m, 40.0F, 0.0F, 8, 8, 48, 16);
            GlStateManager.popMatrix();
        }
    }

    private void m_9311256() {
        String string = "LOCAL!";
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.width() / 2 - 25, 20.0F, 0.0F);
        GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scalef(1.5F, 1.5F, 1.5F);
        this.drawString("LOCAL!", 0, 0, 8388479);
        GlStateManager.popMatrix();
    }

    private void m_2233773() {
        String string = "STAGE!";
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.width() / 2 - 25, 20.0F, 0.0F);
        GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scalef(1.5F, 1.5F, 1.5F);
        this.drawString("STAGE!", 0, 0, -256);
        GlStateManager.popMatrix();
    }

    public C_6161043 m_6127474() {
        return new C_6161043(this.f_7701888);
    }

    public void m_4032650() {
        if (this.m_5268456() && this.f_3296505) {
            this.f_3296505 = false;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_1159492 extends RealmsButton {
        public C_1159492() {
            super(9, C_6161043.this.width() - 62, 6, 20, 20, "");
        }

        @Override
        public void tick() {
            this.setMessage(Realms.getLocalizedString("mco.news"));
        }

        @Override
        public void render(int i, int j, float f) {
            super.render(i, j, f);
        }

        @Override
        public void onPress() {
            if (C_6161043.this.f_6783155 != null) {
                C_1506493.m_6906201(C_6161043.this.f_6783155);
                if (C_6161043.this.f_3806171) {
                    C_3731072.C_7103068 c_7103068 = C_3731072.m_2065440();
                    c_7103068.f_7932189 = false;
                    C_6161043.this.f_3806171 = false;
                    C_3731072.m_3852648(c_7103068);
                }
            }
        }

        @Override
        public void renderButton(int i, int j, float f) {
            C_6161043.this.m_0060860(i, j, C_6161043.this.f_3806171, this.m_3143610(), this.m_7400977(), this.getProxy().isHovered(), this.active());
        }
    }

    @Environment(EnvType.CLIENT)
    class C_2794032 extends RealmListEntry {
        final RealmsServer f_0299039;

        public C_2794032(RealmsServer realmsServer) {
            this.f_0299039 = realmsServer;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_1535576(this.f_0299039, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (this.f_0299039.state == RealmsServer.b.f_2963501) {
                C_6161043.this.f_6623474 = -1L;
                Realms.setScreen(new C_9241141(this.f_0299039, C_6161043.this));
            } else {
                C_6161043.this.f_6623474 = this.f_0299039.f_4106262;
            }

            return true;
        }

        private void m_1535576(RealmsServer realmsServer, int i, int j, int k, int l) {
            this.m_8190737(realmsServer, i + 36, j, k, l);
        }

        private void m_8190737(RealmsServer realmsServer, int i, int j, int k, int l) {
            if (realmsServer.state == RealmsServer.b.f_2963501) {
                RealmsScreen.bind("realms:textures/gui/realms/world_icon.png");
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableAlphaTest();
                GlStateManager.pushMatrix();
                RealmsScreen.blit(i + 10, j + 6, 0.0F, 0.0F, 40, 20, 40, 20);
                GlStateManager.popMatrix();
                float f = 0.5F + (1.0F + RealmsMth.sin(C_6161043.this.f_4439939 * 0.25F)) * 0.25F;
                int m = 0xFF000000 | (int)(127.0F * f) << 16 | (int)(255.0F * f) << 8 | (int)(127.0F * f);
                C_6161043.this.drawCenteredString(RealmsScreen.getLocalizedString("mco.selectServer.uninitialized"), i + 10 + 40 + 75, j + 12, m);
            } else {
                int n = 225;
                int o = 2;
                if (realmsServer.expired) {
                    C_6161043.this.m_8893114(i + 225 - 14, j + 2, k, l);
                } else if (realmsServer.state == RealmsServer.b.f_0240671) {
                    C_6161043.this.m_3619229(i + 225 - 14, j + 2, k, l);
                } else if (C_6161043.this.m_4240405(realmsServer) && realmsServer.daysLeft < 7) {
                    C_6161043.this.m_7365330(i + 225 - 14, j + 2, k, l, realmsServer.daysLeft);
                } else if (realmsServer.state == RealmsServer.b.f_1078129) {
                    C_6161043.this.m_2235147(i + 225 - 14, j + 2, k, l);
                }

                if (!C_6161043.this.m_4240405(realmsServer) && !C_6161043.f_1949166) {
                    C_6161043.this.m_8593326(i + 225, j + 2, k, l);
                } else {
                    C_6161043.this.m_8546716(i + 225, j + 2, k, l);
                }

                if (!"0".equals(realmsServer.serverPing.nrOfPlayers)) {
                    String string = C_1745689.f_5919215 + "" + realmsServer.serverPing.nrOfPlayers;
                    C_6161043.this.drawString(string, i + 207 - C_6161043.this.fontWidth(string), j + 3, 8421504);
                    if (k >= i + 207 - C_6161043.this.fontWidth(string)
                        && k <= i + 207
                        && l >= j + 1
                        && l <= j + 10
                        && l < C_6161043.this.height() - 40
                        && l > 32
                        && !C_6161043.this.m_5268456()) {
                        C_6161043.this.f_3749577 = realmsServer.serverPing.playerList;
                    }
                }

                if (C_6161043.this.m_4240405(realmsServer) && realmsServer.expired) {
                    boolean bl = false;
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.enableBlend();
                    RealmsScreen.bind("minecraft:textures/gui/widgets.png");
                    GlStateManager.pushMatrix();
                    GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                    String string2 = RealmsScreen.getLocalizedString("mco.selectServer.expiredList");
                    String string3 = RealmsScreen.getLocalizedString("mco.selectServer.expiredRenew");
                    if (realmsServer.expiredTrial) {
                        string2 = RealmsScreen.getLocalizedString("mco.selectServer.expiredTrial");
                        string3 = RealmsScreen.getLocalizedString("mco.selectServer.expiredSubscribe");
                    }

                    int p = C_6161043.this.fontWidth(string3) + 17;
                    int q = 16;
                    int r = i + C_6161043.this.fontWidth(string2) + 8;
                    int s = j + 13;
                    if (k >= r && k < r + p && l > s && l <= s + 16 & l < C_6161043.this.height() - 40 && l > 32 && !C_6161043.this.m_5268456()) {
                        bl = true;
                        C_6161043.this.f_0855495 = true;
                    }

                    int t = bl ? 2 : 1;
                    RealmsScreen.blit(r, s, 0.0F, 46 + t * 20, p / 2, 8, 256, 256);
                    RealmsScreen.blit(r + p / 2, s, 200 - p / 2, 46 + t * 20, p / 2, 8, 256, 256);
                    RealmsScreen.blit(r, s + 8, 0.0F, 46 + t * 20 + 12, p / 2, 8, 256, 256);
                    RealmsScreen.blit(r + p / 2, s + 8, 200 - p / 2, 46 + t * 20 + 12, p / 2, 8, 256, 256);
                    GlStateManager.popMatrix();
                    GlStateManager.disableBlend();
                    int u = j + 11 + 5;
                    int v = bl ? 16777120 : 16777215;
                    C_6161043.this.drawString(string2, i + 2, u + 1, 15553363);
                    C_6161043.this.drawCenteredString(string3, r + p / 2, u + 1, v);
                } else {
                    if (realmsServer.worldType.equals(RealmsServer.c.f_8018306)) {
                        int w = 13413468;
                        String string4 = RealmsScreen.getLocalizedString("mco.selectServer.minigame") + " ";
                        int x = C_6161043.this.fontWidth(string4);
                        C_6161043.this.drawString(string4, i + 2, j + 12, 13413468);
                        C_6161043.this.drawString(realmsServer.getMinigameName(), i + 2 + x, j + 12, 7105644);
                    } else {
                        C_6161043.this.drawString(realmsServer.getDescription(), i + 2, j + 12, 7105644);
                    }

                    if (!C_6161043.this.m_4240405(realmsServer)) {
                        C_6161043.this.drawString(realmsServer.owner, i + 2, j + 12 + 11, 5000268);
                    }
                }

                C_6161043.this.drawString(realmsServer.getName(), i + 2, j + 1, 16777215);
                C_0637276.m_9842454(realmsServer.ownerUUID, () -> {
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    RealmsScreen.blit(i - 36, j, 8.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                    RealmsScreen.blit(i - 36, j, 40.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                });
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_4330742 extends RealmsButton {
        public C_4330742() {
            super(11, C_6161043.this.m_6697249() + 4, C_6161043.this.m_5861323() + 4, 12, 12, RealmsScreen.getLocalizedString("mco.selectServer.close"));
        }

        @Override
        public void tick() {
            super.tick();
        }

        @Override
        public void render(int i, int j, float f) {
            super.render(i, j, f);
        }

        @Override
        public void renderButton(int i, int j, float f) {
            RealmsScreen.bind("realms:textures/gui/realms/cross_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.blit(this.m_3143610(), this.m_7400977(), 0.0F, this.getProxy().isHovered() ? 12.0F : 0.0F, 12, 12, 12, 24);
            GlStateManager.popMatrix();
            if (this.getProxy().isMouseOver(i, j)) {
                C_6161043.this.f_3749577 = this.getProxy().getMessage();
            }
        }

        @Override
        public void onPress() {
            C_6161043.this.m_4160125();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6255483 extends RealmsObjectSelectionList {
        public C_6255483() {
            super(C_6161043.this.width(), C_6161043.this.height(), 32, C_6161043.this.height() - 40, 36);
        }

        @Override
        public boolean isFocused() {
            return C_6161043.this.isFocused(this);
        }

        @Override
        public boolean keyPressed(int i, int j, int k) {
            if (i != 257 && i != 32 && i != 335) {
                return false;
            }

            RealmListEntry realmListEntry = this.getSelected();
            return realmListEntry == null ? super.keyPressed(i, j, k) : realmListEntry.mouseClicked(0.0, 0.0, 0);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0 && d < this.getScrollbarPosition() && e >= this.m_8608081() && e <= this.m_0954545()) {
                int j = C_6161043.this.f_8665283.getRowLeft();
                int k = this.getScrollbarPosition();
                int l = (int)Math.floor(e - this.m_8608081()) - this.headerHeight() + this.getScroll() - 4;
                int m = l / this.itemHeight();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.getItemCount()) {
                    this.itemClicked(l, m, d, e, this.width());
                    C_6161043.this.f_2478250 = C_6161043.this.f_2478250 + 7;
                    this.selectItem(m);
                }

                return true;
            } else {
                return super.mouseClicked(d, e, i);
            }
        }

        @Override
        public void selectItem(int i) {
            this.setSelected(i);
            if (i != -1) {
                RealmsServer realmsServer;
                if (C_6161043.this.m_7310098()) {
                    if (i == 0) {
                        Realms.narrateNow(
                            RealmsScreen.getLocalizedString("mco.trial.message.line1"), RealmsScreen.getLocalizedString("mco.trial.message.line2")
                        );
                        realmsServer = null;
                    } else {
                        realmsServer = C_6161043.this.f_5550547.get(i - 1);
                    }
                } else {
                    realmsServer = C_6161043.this.f_5550547.get(i);
                }

                C_6161043.this.m_1198094(realmsServer);
                if (realmsServer == null) {
                    C_6161043.this.f_6623474 = -1L;
                } else if (realmsServer.state == RealmsServer.b.f_2963501) {
                    Realms.narrateNow(RealmsScreen.getLocalizedString("mco.selectServer.uninitialized") + RealmsScreen.getLocalizedString("mco.gui.button"));
                    C_6161043.this.f_6623474 = -1L;
                } else {
                    C_6161043.this.f_6623474 = realmsServer.f_4106262;
                    if (C_6161043.this.f_2478250 >= 10 && C_6161043.this.f_7717598.active()) {
                        C_6161043.this.m_2946318(C_6161043.this.m_7283546(C_6161043.this.f_6623474), C_6161043.this);
                    }

                    Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", realmsServer.name));
                }
            }
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            if (C_6161043.this.m_7310098()) {
                if (j == 0) {
                    C_6161043.this.f_3296505 = true;
                    return;
                }

                j--;
            }

            if (j < C_6161043.this.f_5550547.size()) {
                RealmsServer realmsServer = C_6161043.this.f_5550547.get(j);
                if (realmsServer != null) {
                    if (realmsServer.state == RealmsServer.b.f_2963501) {
                        C_6161043.this.f_6623474 = -1L;
                        Realms.setScreen(new C_9241141(realmsServer, C_6161043.this));
                    } else {
                        C_6161043.this.f_6623474 = realmsServer.f_4106262;
                    }

                    if (C_6161043.this.f_3749577 != null && C_6161043.this.f_3749577.equals(RealmsScreen.getLocalizedString("mco.selectServer.configure"))) {
                        C_6161043.this.f_6623474 = realmsServer.f_4106262;
                        C_6161043.this.m_6549142(realmsServer);
                    } else if (C_6161043.this.f_3749577 != null && C_6161043.this.f_3749577.equals(RealmsScreen.getLocalizedString("mco.selectServer.leave"))) {
                        C_6161043.this.f_6623474 = realmsServer.f_4106262;
                        C_6161043.this.m_9211459(realmsServer);
                    } else if (C_6161043.this.m_4240405(realmsServer) && realmsServer.expired && C_6161043.this.f_0855495) {
                        C_6161043.this.m_2772272();
                    }
                }
            }
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public int getRowWidth() {
            return 300;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6345156 extends RealmListEntry {
        public C_6345156() {
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_3072591(i, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_6161043.this.f_3296505 = true;
            return true;
        }

        private void m_3072591(int i, int j, int k, int l, int m) {
            int n = k + 8;
            int o = 0;
            String string = RealmsScreen.getLocalizedString("mco.trial.message.line1") + "\\n" + RealmsScreen.getLocalizedString("mco.trial.message.line2");
            boolean bl = false;
            if (j <= l && l <= C_6161043.this.f_8665283.getScroll() && k <= m && m <= k + 32) {
                bl = true;
            }

            int p = 8388479;
            if (bl && !C_6161043.this.m_5268456()) {
                p = 6077788;
            }

            for (String string2 : string.split("\\\\n")) {
                C_6161043.this.drawCenteredString(string2, C_6161043.this.width() / 2, n + o, p);
                o += 10;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_8465343 extends RealmsButton {
        public C_8465343() {
            super(8, C_6161043.this.width() / 2 + 47, 6, 22, 22, "");
        }

        @Override
        public void tick() {
            this.setMessage(Realms.getLocalizedString(C_6161043.this.f_9559654 == 0 ? "mco.invites.nopending" : "mco.invites.pending"));
        }

        @Override
        public void render(int i, int j, float f) {
            super.render(i, j, f);
        }

        @Override
        public void onPress() {
            C_3819872 c_3819872 = new C_3819872(C_6161043.this.f_7701888);
            Realms.setScreen(c_3819872);
        }

        @Override
        public void renderButton(int i, int j, float f) {
            C_6161043.this.m_2082235(i, j, this.m_3143610(), this.m_7400977(), this.getProxy().isHovered(), this.active());
        }
    }

    @Environment(EnvType.CLIENT)
    class C_9111588 extends RealmsButton {
        public C_9111588() {
            super(10, C_6161043.this.width() - 37, 6, 20, 20, RealmsScreen.getLocalizedString("mco.selectServer.info"));
        }

        @Override
        public void tick() {
            super.tick();
        }

        @Override
        public void render(int i, int j, float f) {
            super.render(i, j, f);
        }

        @Override
        public void renderButton(int i, int j, float f) {
            C_6161043.this.m_9406307(i, j, this.m_3143610(), this.m_7400977(), this.getProxy().isHovered());
        }

        @Override
        public void onPress() {
            C_6161043.this.f_3296505 = !C_6161043.this.f_3296505;
        }
    }
}

