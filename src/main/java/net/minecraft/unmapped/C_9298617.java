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
public class C_9298617 extends RealmsScreen {
    private static final Logger f_6909614 = LogManager.getLogger();
    private final RealmsScreen f_9752665;
    private final RealmsServer f_5809756;
    private final RealmsScreen f_4592113;
    private final int f_0897833 = 0;
    private final int f_0400085 = 1;
    private final int f_4485962 = 2;
    private final String f_9568731;
    private final String f_1960709;
    private final String f_6743400;
    private final String f_1879288;
    private int f_6889539;
    private String f_5850376;
    private Subscription.a f_1415296;
    private final String f_8424107 = "https://account.mojang.com/buy/realms";

    public C_9298617(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2) {
        this.f_9752665 = realmsScreen;
        this.f_5809756 = realmsServer;
        this.f_4592113 = realmsScreen2;
        this.f_9568731 = getLocalizedString("mco.configure.world.subscription.title");
        this.f_1960709 = getLocalizedString("mco.configure.world.subscription.start");
        this.f_6743400 = getLocalizedString("mco.configure.world.subscription.timeleft");
        this.f_1879288 = getLocalizedString("mco.configure.world.subscription.recurring.daysleft");
    }

    @Override
    public void init() {
        this.m_1870973(this.f_5809756.f_4106262);
        Realms.narrateNow(this.f_9568731, this.f_1960709, this.f_5850376, this.f_6743400, this.m_5983632(this.f_6889539));
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(new RealmsButton(2, this.width() / 2 - 100, C_5477698.m_8811248(6), getLocalizedString("mco.configure.world.subscription.extend")) {
            @Override
            public void onPress() {
                String string = "https://account.mojang.com/buy/realms?sid=" + C_9298617.this.f_5809756.remoteSubscriptionId + "&pid=" + Realms.getUUID();
                Realms.setClipboard(string);
                C_1506493.m_6906201(string);
            }
        });
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 100, C_5477698.m_8811248(12), getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_9298617.this.f_9752665);
            }
        });
        if (this.f_5809756.expired) {
            this.buttonsAdd(new RealmsButton(1, this.width() / 2 - 100, C_5477698.m_8811248(10), getLocalizedString("mco.configure.world.delete.button")) {
                @Override
                public void onPress() {
                    String string = RealmsScreen.getLocalizedString("mco.configure.world.delete.question.line1");
                    String string2 = RealmsScreen.getLocalizedString("mco.configure.world.delete.question.line2");
                    Realms.setScreen(new C_3837996(C_9298617.this, C_3837996.C_5246861.f_5227490, string, string2, true, 1));
                }
            });
        }
    }

    private void m_1870973(long l) {
        C_5868496 c_5868496 = C_5868496.m_9436733();

        try {
            Subscription subscription = c_5868496.m_8592367(l);
            this.f_6889539 = subscription.daysLeft;
            this.f_5850376 = this.m_9927216(subscription.startDate);
            this.f_1415296 = subscription.type;
        } catch (C_7267878 c_7267878) {
            f_6909614.error("Couldn't get subscription");
            Realms.setScreen(new C_2567058(c_7267878, this.f_9752665));
        } catch (IOException iOException) {
            f_6909614.error("Couldn't parse response subscribing");
        }
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 1 && bl) {
            (new Thread("Realms-delete-realm") {
                @Override
                public void run() {
                    try {
                        C_5868496 c_5868496 = C_5868496.m_9436733();
                        c_5868496.m_8434637(C_9298617.this.f_5809756.f_4106262);
                    } catch (C_7267878 c_7267878) {
                        C_9298617.f_6909614.error("Couldn't delete world");
                        C_9298617.f_6909614.error(c_7267878);
                    } catch (IOException iOException) {
                        C_9298617.f_6909614.error("Couldn't delete world");
                        iOException.printStackTrace();
                    }

                    Realms.setScreen(C_9298617.this.f_4592113);
                }
            }).start();
        }

        Realms.setScreen(this);
    }

    private String m_9927216(long l) {
        Calendar calendar = new GregorianCalendar(TimeZone.getDefault());
        calendar.setTimeInMillis(l);
        return DateFormat.getDateTimeInstance().format(calendar.getTime());
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_9752665);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        int k = this.width() / 2 - 100;
        this.drawCenteredString(this.f_9568731, this.width() / 2, 17, 16777215);
        this.drawString(this.f_1960709, k, C_5477698.m_8811248(0), 10526880);
        this.drawString(this.f_5850376, k, C_5477698.m_8811248(1), 16777215);
        if (this.f_1415296 == Subscription.a.f_6421159) {
            this.drawString(this.f_6743400, k, C_5477698.m_8811248(3), 10526880);
        } else if (this.f_1415296 == Subscription.a.f_5806969) {
            this.drawString(this.f_1879288, k, C_5477698.m_8811248(3), 10526880);
        }

        this.drawString(this.m_5983632(this.f_6889539), k, C_5477698.m_8811248(4), 16777215);
        super.render(i, j, f);
    }

    private String m_5983632(int i) {
        if (i == -1 && this.f_5809756.expired) {
            return getLocalizedString("mco.configure.world.subscription.expired");
        }

        if (i <= 1) {
            return getLocalizedString("mco.configure.world.subscription.less_than_a_day");
        }

        int j = i / 30;
        int k = i % 30;
        StringBuilder stringBuilder = new StringBuilder();
        if (j > 0) {
            stringBuilder.append(j).append(" ");
            if (j == 1) {
                stringBuilder.append(getLocalizedString("mco.configure.world.subscription.month").toLowerCase(Locale.ROOT));
            } else {
                stringBuilder.append(getLocalizedString("mco.configure.world.subscription.months").toLowerCase(Locale.ROOT));
            }
        }

        if (k > 0) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(", ");
            }

            stringBuilder.append(k).append(" ");
            if (k == 1) {
                stringBuilder.append(getLocalizedString("mco.configure.world.subscription.day").toLowerCase(Locale.ROOT));
            } else {
                stringBuilder.append(getLocalizedString("mco.configure.world.subscription.days").toLowerCase(Locale.ROOT));
            }
        }

        return stringBuilder.toString();
    }
}

