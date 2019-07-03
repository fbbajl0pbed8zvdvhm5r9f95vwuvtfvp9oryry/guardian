package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.Subscription;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_54935293 extends RealmsScreen {
    private static final Logger f_04501602 = LogManager.getLogger();
    private final RealmsScreen f_46069620;
    private final RealmsServer f_38316707;
    private final RealmsScreen f_81654632;
    private final int f_94173305 = 0;
    private final int f_61098342 = 1;
    private final int f_65049525 = 2;
    private final String f_41934570;
    private final String f_98112056;
    private final String f_97665284;
    private final String f_32508924;
    private int f_07750664;
    private String f_11886469;
    private Subscription.C_21410484 f_17747025;
    private final String f_13848364 = "https://account.mojang.com/buy/realms";

    public C_54935293(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2) {
        this.f_46069620 = realmsScreen;
        this.f_38316707 = realmsServer;
        this.f_81654632 = realmsScreen2;
        this.f_41934570 = m_05352511("mco.configure.world.subscription.title");
        this.f_98112056 = m_05352511("mco.configure.world.subscription.start");
        this.f_97665284 = m_05352511("mco.configure.world.subscription.timeleft");
        this.f_32508924 = m_05352511("mco.configure.world.subscription.recurring.daysleft");
    }

    @Override
    public void init() {
        this.m_25531588(this.f_38316707.f_78917313);
        Realms.m_48214290(this.f_41934570, this.f_98112056, this.f_11886469, this.f_97665284, this.m_09432149(this.f_07750664));
        this.m_32307124(true);
        this.addButton(new RealmsButton(2, this.getWidth() / 2 - 100, C_98027579.m_11231687(6), m_05352511("mco.configure.world.subscription.extend")) {
            @Override
            public void mouseClicked() {
                String string = "https://account.mojang.com/buy/realms?sid=" + C_54935293.this.f_38316707.f_14556188 + "&pid=" + Realms.m_33456782();
                Realms.m_73134060(string);
                C_87704077.m_92527118(string);
            }
        });
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 100, C_98027579.m_11231687(12), m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_54935293.this.f_46069620);
            }
        });
        if (this.f_38316707.f_69160603) {
            this.addButton(new RealmsButton(1, this.getWidth() / 2 - 100, C_98027579.m_11231687(10), m_05352511("mco.configure.world.delete.button")) {
                @Override
                public void mouseClicked() {
                    String string = RealmsScreen.m_05352511("mco.configure.world.delete.question.line1");
                    String string2 = RealmsScreen.m_05352511("mco.configure.world.delete.question.line2");
                    Realms.setScreen(new C_45790653(C_54935293.this, C_45790653.C_57785477.WARNING, string, string2, true, 1));
                }
            });
        }
    }

    private void m_25531588(long l) {
        C_57614091 c_57614091 = C_57614091.m_16096503();

        try {
            Subscription subscription = c_57614091.m_47591892(l);
            this.f_07750664 = subscription.f_68152385;
            this.f_11886469 = this.m_93181053(subscription.f_07647629);
            this.f_17747025 = subscription.f_50896441;
        } catch (C_83700169 c_83700169) {
            f_04501602.error("Couldn't get subscription");
            Realms.setScreen(new C_16896441(c_83700169, this.f_46069620));
        } catch (IOException iOException) {
            f_04501602.error("Couldn't parse response subscribing");
        }
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (i == 1 && bl) {
            (new Thread("Realms-delete-realm") {
                @Override
                public void run() {
                    try {
                        C_57614091 c_57614091 = C_57614091.m_16096503();
                        c_57614091.m_67484212(C_54935293.this.f_38316707.f_78917313);
                    } catch (C_83700169 c_83700169) {
                        C_54935293.f_04501602.error("Couldn't delete world");
                        C_54935293.f_04501602.error(c_83700169);
                    } catch (IOException iOException) {
                        C_54935293.f_04501602.error("Couldn't delete world");
                        iOException.printStackTrace();
                    }

                    Realms.setScreen(C_54935293.this.f_81654632);
                }
            }).start();
        }

        Realms.setScreen(this);
    }

    private String m_93181053(long l) {
        Calendar calendar = new GregorianCalendar(TimeZone.getDefault());
        calendar.setTimeInMillis(l);
        return DateFormat.getDateTimeInstance().format(calendar.getTime());
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_46069620);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        int k = this.getWidth() / 2 - 100;
        this.drawCenteredString(this.f_41934570, this.getWidth() / 2, 17, 16777215);
        this.m_77885516(this.f_98112056, k, C_98027579.m_11231687(0), 10526880);
        this.m_77885516(this.f_11886469, k, C_98027579.m_11231687(1), 16777215);
        if (this.f_17747025 == Subscription.C_21410484.NORMAL) {
            this.m_77885516(this.f_97665284, k, C_98027579.m_11231687(3), 10526880);
        } else if (this.f_17747025 == Subscription.C_21410484.RECURRING) {
            this.m_77885516(this.f_32508924, k, C_98027579.m_11231687(3), 10526880);
        }

        this.m_77885516(this.m_09432149(this.f_07750664), k, C_98027579.m_11231687(4), 16777215);
        super.render(i, j, f);
    }

    private String m_09432149(int i) {
        if (i == -1 && this.f_38316707.f_69160603) {
            return m_05352511("mco.configure.world.subscription.expired");
        }

        if (i <= 1) {
            return m_05352511("mco.configure.world.subscription.less_than_a_day");
        }

        int j = i / 30;
        int k = i % 30;
        StringBuilder stringBuilder = new StringBuilder();
        if (j > 0) {
            stringBuilder.append(j).append(" ");
            if (j == 1) {
                stringBuilder.append(m_05352511("mco.configure.world.subscription.month").toLowerCase(Locale.ROOT));
            } else {
                stringBuilder.append(m_05352511("mco.configure.world.subscription.months").toLowerCase(Locale.ROOT));
            }
        }

        if (k > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(", ");
            }

            stringBuilder.append(k).append(" ");
            if (k == 1) {
                stringBuilder.append(m_05352511("mco.configure.world.subscription.day").toLowerCase(Locale.ROOT));
            } else {
                stringBuilder.append(m_05352511("mco.configure.world.subscription.days").toLowerCase(Locale.ROOT));
            }
        }

        return stringBuilder.toString();
    }
}

