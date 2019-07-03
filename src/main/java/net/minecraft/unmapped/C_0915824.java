package net.minecraft.unmapped;

import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.UploadInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.zip.GZIPOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsDefaultVertexFormat;
import net.minecraft.realms.RealmsLevelSummary;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.Tezzelator;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_0915824 extends RealmsScreen {
    private static final Logger f_1942271 = LogManager.getLogger();
    private final C_8069826 f_1322936;
    private final RealmsLevelSummary f_5805251;
    private final long f_8014858;
    private final int f_1122259;
    private final C_1434518 f_8699913;
    private final RateLimiter f_6061954;
    private volatile String f_6662520;
    private volatile String f_8759680;
    private volatile String f_6513886;
    private volatile boolean f_1090448;
    private volatile boolean f_1541256;
    private volatile boolean f_9928602 = true;
    private volatile boolean f_3916051;
    private RealmsButton f_9890416;
    private RealmsButton f_3867647;
    private int f_7282257;
    private static final String[] f_4165108 = new String[]{"", ".", ". .", ". . ."};
    private int f_7602405;
    private Long f_1915800;
    private Long f_5352684;
    private long f_8328369;
    private static final ReentrantLock f_8876483 = new ReentrantLock();

    public C_0915824(long l, int i, C_8069826 c_8069826, RealmsLevelSummary realmsLevelSummary) {
        this.f_8014858 = l;
        this.f_1122259 = i;
        this.f_1322936 = c_8069826;
        this.f_5805251 = realmsLevelSummary;
        this.f_8699913 = new C_1434518();
        this.f_6061954 = RateLimiter.create(0.1F);
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_9890416 = new RealmsButton(1, this.width() / 2 - 100, this.height() - 42, 200, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                C_0915824.this.m_9143508();
            }
        };
        this.buttonsAdd(this.f_3867647 = new RealmsButton(0, this.width() / 2 - 100, this.height() - 42, 200, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                C_0915824.this.m_2389925();
            }
        });
        if (!this.f_3916051) {
            if (this.f_1322936.f_3161164 == -1) {
                this.m_6753129();
            } else {
                this.f_1322936.m_1642615(this);
            }
        }
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (bl && !this.f_3916051) {
            this.f_3916051 = true;
            Realms.setScreen(this);
            this.m_6753129();
        }
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    private void m_9143508() {
        this.f_1322936.confirmResult(true, 0);
    }

    private void m_2389925() {
        this.f_1090448 = true;
        Realms.setScreen(this.f_1322936);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            if (this.f_9928602) {
                this.m_2389925();
            } else {
                this.m_9143508();
            }

            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (!this.f_1541256 && this.f_8699913.f_0678195 != 0L && this.f_8699913.f_0678195 == this.f_8699913.f_7559049) {
            this.f_8759680 = getLocalizedString("mco.upload.verifying");
            this.f_3867647.active(false);
        }

        this.drawCenteredString(this.f_8759680, this.width() / 2, 50, 16777215);
        if (this.f_9928602) {
            this.m_7719740();
        }

        if (this.f_8699913.f_0678195 != 0L && !this.f_1090448) {
            this.m_1345836();
            this.m_9816376();
        }

        if (this.f_6662520 != null) {
            String[] strings = this.f_6662520.split("\\\\n");

            for (int k = 0; k < strings.length; k++) {
                this.drawCenteredString(strings[k], this.width() / 2, 110 + 12 * k, 16711680);
            }
        }

        super.render(i, j, f);
    }

    private void m_7719740() {
        int i = this.fontWidth(this.f_8759680);
        if (this.f_7282257 % 10 == 0) {
            this.f_7602405++;
        }

        this.drawString(f_4165108[this.f_7602405 % f_4165108.length], this.width() / 2 + i / 2 + 5, 50, 16777215);
    }

    private void m_1345836() {
        double d = this.f_8699913.f_0678195.doubleValue() / this.f_8699913.f_7559049.doubleValue() * 100.0;
        if (d > 100.0) {
            d = 100.0;
        }

        this.f_6513886 = String.format(Locale.ROOT, "%.1f", d);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableTexture();
        double e = this.width() / 2 - 100;
        double f = 0.5;
        Tezzelator tezzelator = Tezzelator.instance;
        tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
        tezzelator.vertex(e - 0.5, 95.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0 + 0.5, 95.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0 + 0.5, 79.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e - 0.5, 79.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e, 95.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0, 95.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0, 80.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e, 80.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.end();
        GlStateManager.enableTexture();
        this.drawCenteredString(this.f_6513886 + " %", this.width() / 2, 84, 16777215);
    }

    private void m_9816376() {
        if (this.f_7282257 % 20 == 0) {
            if (this.f_1915800 != null) {
                long l = System.currentTimeMillis() - this.f_5352684;
                if (l == 0L) {
                    l = 1L;
                }

                this.f_8328369 = 1000L * (this.f_8699913.f_0678195 - this.f_1915800) / l;
                this.m_8308001(this.f_8328369);
            }

            this.f_1915800 = this.f_8699913.f_0678195;
            this.f_5352684 = System.currentTimeMillis();
        } else {
            this.m_8308001(this.f_8328369);
        }
    }

    private void m_8308001(long l) {
        if (l > 0L) {
            int i = this.fontWidth(this.f_6513886);
            String string = "(" + m_3671996(l) + ")";
            this.drawString(string, this.width() / 2 + i / 2 + 15, 84, 16777215);
        }
    }

    public static String m_3671996(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.1f %sB/s", l / Math.pow(1024.0, j), string);
    }

    @Override
    public void tick() {
        super.tick();
        this.f_7282257++;
        if (this.f_8759680 != null && this.f_6061954.tryAcquire(1)) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(this.f_8759680);
            if (this.f_6513886 != null) {
                arrayList.add(this.f_6513886 + "%");
            }

            if (this.f_6662520 != null) {
                arrayList.add(this.f_6662520);
            }

            Realms.narrateNow(String.join(System.lineSeparator(), arrayList));
        }
    }

    public static C_0915824.C_0567542 m_0939561(long l) {
        if (l < 1024L) {
            return C_0915824.C_0567542.f_9816792;
        }

        int i = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(i - 1) + "";

        try {
            return C_0915824.C_0567542.valueOf(string + "B");
        } catch (Exception exception) {
            return C_0915824.C_0567542.f_0946203;
        }
    }

    public static double m_0149269(long l, C_0915824.C_0567542 c_0567542) {
        return c_0567542.equals(C_0915824.C_0567542.f_9816792) ? l : l / Math.pow(1024.0, c_0567542.ordinal());
    }

    public static String m_5876678(long l, C_0915824.C_0567542 c_0567542) {
        return String.format("%." + (c_0567542.equals(C_0915824.C_0567542.f_0946203) ? "1" : "0") + "f %s", m_0149269(l, c_0567542), c_0567542.name());
    }

    private void m_6753129() {
        this.f_3916051 = true;
        (new Thread() {
                @Override
                public void run() {
                    File file = null;
                    C_5868496 c_5868496 = C_5868496.m_9436733();
                    long l = C_0915824.this.f_8014858;

                    try {
                        if (C_0915824.f_8876483.tryLock(1L, TimeUnit.SECONDS)) {
                            C_0915824.this.f_8759680 = RealmsScreen.getLocalizedString("mco.upload.preparing");
                            UploadInfo uploadInfo = null;

                            for (int i = 0; i < 20; i++) {
                                try {
                                    if (C_0915824.this.f_1090448) {
                                        C_0915824.this.m_9058912();
                                        return;
                                    }

                                    uploadInfo = c_5868496.m_0734152(l, C_4008636.m_4760441(l));
                                    break;
                                } catch (C_3507785 c_3507785) {
                                    Thread.sleep(c_3507785.f_7971011 * 1000);
                                }
                            }

                            if (uploadInfo == null) {
                                C_0915824.this.f_8759680 = RealmsScreen.getLocalizedString("mco.upload.close.failure");
                            } else {
                                C_4008636.m_4120244(l, uploadInfo.getToken());
                                if (!uploadInfo.isWorldClosed()) {
                                    C_0915824.this.f_8759680 = RealmsScreen.getLocalizedString("mco.upload.close.failure");
                                } else if (C_0915824.this.f_1090448) {
                                    C_0915824.this.m_9058912();
                                } else {
                                    File file2 = new File(Realms.getGameDirectoryPath(), "saves");
                                    file = C_0915824.this.m_5247000(new File(file2, C_0915824.this.f_5805251.getLevelId()));
                                    if (C_0915824.this.f_1090448) {
                                        C_0915824.this.m_9058912();
                                    } else if (C_0915824.this.m_7545542(file)) {
                                        C_0915824.this.f_8759680 = RealmsScreen.getLocalizedString(
                                            "mco.upload.uploading", C_0915824.this.f_5805251.getLevelName()
                                        );
                                        C_0734372 c_0734372 = new C_0734372(
                                            file,
                                            C_0915824.this.f_8014858,
                                            C_0915824.this.f_1122259,
                                            uploadInfo,
                                            Realms.getSessionId(),
                                            Realms.getName(),
                                            Realms.getMinecraftVersionString(),
                                            C_0915824.this.f_8699913
                                        );
                                        c_0734372.m_6408783(c_7971178 -> {
                                            if (c_7971178.f_6082223 >= 200 && c_7971178.f_6082223 < 300) {
                                                C_0915824.this.f_1541256 = true;
                                                C_0915824.this.f_8759680 = RealmsScreen.getLocalizedString("mco.upload.done");
                                                C_0915824.this.f_9890416.setMessage(RealmsScreen.getLocalizedString("gui.done"));
                                                C_4008636.m_3666505(l);
                                            } else if (c_7971178.f_6082223 == 400 && c_7971178.f_8745245 != null) {
                                                C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString("mco.upload.failed", c_7971178.f_8745245);
                                            } else {
                                                C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString("mco.upload.failed", c_7971178.f_6082223);
                                            }
                                        });

                                        while (!c_0734372.m_3783267()) {
                                            if (C_0915824.this.f_1090448) {
                                                c_0734372.m_0077349();
                                                C_0915824.this.m_9058912();
                                                return;
                                            }

                                            try {
                                                Thread.sleep(500L);
                                            } catch (InterruptedException interruptedException) {
                                                C_0915824.f_1942271.error("Failed to check Realms file upload status");
                                            }
                                        }
                                    } else {
                                        long m = file.length();
                                        C_0915824.C_0567542 c_0567542 = C_0915824.m_0939561(m);
                                        C_0915824.C_0567542 c_05675422 = C_0915824.m_0939561(5368709120L);
                                        if (C_0915824.m_5876678(m, c_0567542).equals(C_0915824.m_5876678(5368709120L, c_05675422))
                                            && c_0567542 != C_0915824.C_0567542.f_9816792) {
                                            C_0915824.C_0567542 c_05675423 = C_0915824.C_0567542.values()[c_0567542.ordinal() - 1];
                                            C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString(
                                                    "mco.upload.size.failure.line1", C_0915824.this.f_5805251.getLevelName()
                                                )
                                                + "\\n"
                                                + RealmsScreen.getLocalizedString(
                                                    "mco.upload.size.failure.line2",
                                                    C_0915824.m_5876678(m, c_05675423),
                                                    C_0915824.m_5876678(5368709120L, c_05675423)
                                                );
                                        } else {
                                            C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString(
                                                    "mco.upload.size.failure.line1", C_0915824.this.f_5805251.getLevelName()
                                                )
                                                + "\\n"
                                                + RealmsScreen.getLocalizedString(
                                                    "mco.upload.size.failure.line2",
                                                    C_0915824.m_5876678(m, c_0567542),
                                                    C_0915824.m_5876678(5368709120L, c_05675422)
                                                );
                                        }
                                    }
                                }
                            }
                        }
                    } catch (IOException iOException) {
                        C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString("mco.upload.failed", iOException.getMessage());
                    } catch (C_7267878 c_7267878) {
                        C_0915824.this.f_6662520 = RealmsScreen.getLocalizedString("mco.upload.failed", c_7267878.toString());
                    } catch (InterruptedException interruptedException2) {
                        C_0915824.f_1942271.error("Could not acquire upload lock");
                    } finally {
                        C_0915824.this.f_1541256 = true;
                        if (C_0915824.f_8876483.isHeldByCurrentThread()) {
                            C_0915824.f_8876483.unlock();
                            C_0915824.this.f_9928602 = false;
                            C_0915824.this.childrenClear();
                            C_0915824.this.buttonsAdd(C_0915824.this.f_9890416);
                            if (file != null) {
                                C_0915824.f_1942271.debug("Deleting file " + file.getAbsolutePath());
                                file.delete();
                            }
                        } else {
                            return;
                        }
                    }
                }
            })
            .start();
    }

    private void m_9058912() {
        this.f_8759680 = getLocalizedString("mco.upload.cancelled");
        f_1942271.debug("Upload was cancelled");
    }

    private boolean m_7545542(File file) {
        return file.length() < 5368709120L;
    }

    private File m_5247000(File file) throws IOException {
        TarArchiveOutputStream tarArchiveOutputStream = null;

        try {
            File file2 = File.createTempFile("realms-upload-file", ".tar.gz");
            tarArchiveOutputStream = new TarArchiveOutputStream(new GZIPOutputStream(new FileOutputStream(file2)));
            tarArchiveOutputStream.setLongFileMode(3);
            this.m_0549024(tarArchiveOutputStream, file.getAbsolutePath(), "world", true);
            tarArchiveOutputStream.finish();
            return file2;
        } finally {
            if (tarArchiveOutputStream != null) {
                tarArchiveOutputStream.close();
            }
        }
    }

    private void m_0549024(TarArchiveOutputStream tarArchiveOutputStream, String string, String string2, boolean bl) throws IOException {
        if (!this.f_1090448) {
            File file = new File(string);
            String string3 = bl ? string2 : string2 + file.getName();
            TarArchiveEntry tarArchiveEntry = new TarArchiveEntry(file, string3);
            tarArchiveOutputStream.putArchiveEntry(tarArchiveEntry);
            if (file.isFile()) {
                IOUtils.copy(new FileInputStream(file), tarArchiveOutputStream);
                tarArchiveOutputStream.closeArchiveEntry();
            } else {
                tarArchiveOutputStream.closeArchiveEntry();
                File[] files = file.listFiles();
                if (files != null) {
                    for (File file2 : files) {
                        this.m_0549024(tarArchiveOutputStream, file2.getAbsolutePath(), string3 + "/", false);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    enum C_0567542 {
        f_9816792,
        f_2473378,
        f_4997315,
        f_0946203;
    }
}

