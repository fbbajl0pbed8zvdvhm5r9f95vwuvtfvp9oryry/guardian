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
public class C_18892947 extends RealmsScreen {
    private static final Logger f_66291326 = LogManager.getLogger();
    private final C_68188649 f_07665181;
    private final RealmsLevelSummary f_62824390;
    private final long f_82077774;
    private final int f_07382290;
    private final C_79205201 f_78789233;
    private final RateLimiter f_24105927;
    private volatile String f_76302150;
    private volatile String f_03492186;
    private volatile String f_99390442;
    private volatile boolean f_98901562;
    private volatile boolean f_85988001;
    private volatile boolean f_20934142 = true;
    private volatile boolean f_04870067;
    private RealmsButton f_93266529;
    private RealmsButton f_86707963;
    private int f_91362100;
    private static final String[] f_81064788 = new String[]{"", ".", ". .", ". . ."};
    private int f_74485488;
    private Long f_11672773;
    private Long f_74359640;
    private long f_42679585;
    private static final ReentrantLock f_00371025 = new ReentrantLock();

    public C_18892947(long l, int i, C_68188649 c_68188649, RealmsLevelSummary realmsLevelSummary) {
        this.f_82077774 = l;
        this.f_07382290 = i;
        this.f_07665181 = c_68188649;
        this.f_62824390 = realmsLevelSummary;
        this.f_78789233 = new C_79205201();
        this.f_24105927 = RateLimiter.create(0.1F);
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_93266529 = new RealmsButton(1, this.getWidth() / 2 - 100, this.getHeight() - 42, 200, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                C_18892947.this.m_24491040();
            }
        };
        this.addButton(this.f_86707963 = new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() - 42, 200, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                C_18892947.this.m_78777431();
            }
        });
        if (!this.f_04870067) {
            if (this.f_07665181.f_86778596 == -1) {
                this.m_02857120();
            } else {
                this.f_07665181.m_84061164(this);
            }
        }
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (bl && !this.f_04870067) {
            this.f_04870067 = true;
            Realms.setScreen(this);
            this.m_02857120();
        }
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    private void m_24491040() {
        this.f_07665181.m_81123431(true, 0);
    }

    private void m_78777431() {
        this.f_98901562 = true;
        Realms.setScreen(this.f_07665181);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            if (this.f_20934142) {
                this.m_78777431();
            } else {
                this.m_24491040();
            }

            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (!this.f_85988001 && this.f_78789233.f_10469203 != 0L && this.f_78789233.f_10469203 == this.f_78789233.f_47782706) {
            this.f_03492186 = m_05352511("mco.upload.verifying");
            this.f_86707963.m_77707615(false);
        }

        this.drawCenteredString(this.f_03492186, this.getWidth() / 2, 50, 16777215);
        if (this.f_20934142) {
            this.m_31960308();
        }

        if (this.f_78789233.f_10469203 != 0L && !this.f_98901562) {
            this.m_68796169();
            this.m_00586789();
        }

        if (this.f_76302150 != null) {
            String[] strings = this.f_76302150.split("\\\\n");

            for (int k = 0; k < strings.length; k++) {
                this.drawCenteredString(strings[k], this.getWidth() / 2, 110 + 12 * k, 16711680);
            }
        }

        super.render(i, j, f);
    }

    private void m_31960308() {
        int i = this.m_60030915(this.f_03492186);
        if (this.f_91362100 % 10 == 0) {
            this.f_74485488++;
        }

        this.m_77885516(f_81064788[this.f_74485488 % f_81064788.length], this.getWidth() / 2 + i / 2 + 5, 50, 16777215);
    }

    private void m_68796169() {
        double d = this.f_78789233.f_10469203.doubleValue() / this.f_78789233.f_47782706.doubleValue() * 100.0;
        if (d > 100.0) {
            d = 100.0;
        }

        this.f_99390442 = String.format(Locale.ROOT, "%.1f", d);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBoundTexture();
        double e = this.getWidth() / 2 - 100;
        double f = 0.5;
        Tezzelator tezzelator = Tezzelator.INSTANCE;
        tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
        tezzelator.m_74800724(e - 0.5, 95.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0 + 0.5, 95.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0 + 0.5, 79.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e - 0.5, 79.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e, 95.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0, 95.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0, 80.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e, 80.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_58652306();
        GlStateManager.enableBoundTexture();
        this.drawCenteredString(this.f_99390442 + " %", this.getWidth() / 2, 84, 16777215);
    }

    private void m_00586789() {
        if (this.f_91362100 % 20 == 0) {
            if (this.f_11672773 != null) {
                long l = System.currentTimeMillis() - this.f_74359640;
                if (l == 0L) {
                    l = 1L;
                }

                this.f_42679585 = 1000L * (this.f_78789233.f_10469203 - this.f_11672773) / l;
                this.m_13940798(this.f_42679585);
            }

            this.f_11672773 = this.f_78789233.f_10469203;
            this.f_74359640 = System.currentTimeMillis();
        } else {
            this.m_13940798(this.f_42679585);
        }
    }

    private void m_13940798(long l) {
        if (l > 0L) {
            int i = this.m_60030915(this.f_99390442);
            String string = "(" + m_22419598(l) + ")";
            this.m_77885516(string, this.getWidth() / 2 + i / 2 + 15, 84, 16777215);
        }
    }

    public static String m_22419598(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.1f %sB/s", l / Math.pow(1024.0, j), string);
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
        this.f_91362100++;
        if (this.f_03492186 != null && this.f_24105927.tryAcquire(1)) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(this.f_03492186);
            if (this.f_99390442 != null) {
                arrayList.add(this.f_99390442 + "%");
            }

            if (this.f_76302150 != null) {
                arrayList.add(this.f_76302150);
            }

            Realms.m_58352341(String.join(System.lineSeparator(), arrayList));
        }
    }

    public static C_18892947.C_77474157 m_99062512(long l) {
        if (l < 1024L) {
            return C_18892947.C_77474157.B;
        }

        int i = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(i - 1) + "";

        try {
            return C_18892947.C_77474157.valueOf(string + "B");
        } catch (Exception exception) {
            return C_18892947.C_77474157.GB;
        }
    }

    public static double m_77233722(long l, C_18892947.C_77474157 c_77474157) {
        return c_77474157.equals(C_18892947.C_77474157.B) ? l : l / Math.pow(1024.0, c_77474157.ordinal());
    }

    public static String m_39877979(long l, C_18892947.C_77474157 c_77474157) {
        return String.format("%." + (c_77474157.equals(C_18892947.C_77474157.GB) ? "1" : "0") + "f %s", m_77233722(l, c_77474157), c_77474157.name());
    }

    private void m_02857120() {
        this.f_04870067 = true;
        (new Thread() {
                @Override
                public void run() {
                    File file = null;
                    C_57614091 c_57614091 = C_57614091.m_16096503();
                    long l = C_18892947.this.f_82077774;

                    try {
                        if (C_18892947.f_00371025.tryLock(1L, TimeUnit.SECONDS)) {
                            C_18892947.this.f_03492186 = RealmsScreen.m_05352511("mco.upload.preparing");
                            UploadInfo uploadInfo = null;

                            for (int i = 0; i < 20; i++) {
                                try {
                                    if (C_18892947.this.f_98901562) {
                                        C_18892947.this.m_18432426();
                                        return;
                                    }

                                    uploadInfo = c_57614091.m_84939213(l, C_89028274.m_91941992(l));
                                    break;
                                } catch (C_60790111 c_60790111) {
                                    Thread.sleep(c_60790111.f_97913480 * 1000);
                                }
                            }

                            if (uploadInfo == null) {
                                C_18892947.this.f_03492186 = RealmsScreen.m_05352511("mco.upload.close.failure");
                            } else {
                                C_89028274.m_40668633(l, uploadInfo.m_37929641());
                                if (!uploadInfo.m_08803544()) {
                                    C_18892947.this.f_03492186 = RealmsScreen.m_05352511("mco.upload.close.failure");
                                } else if (C_18892947.this.f_98901562) {
                                    C_18892947.this.m_18432426();
                                } else {
                                    File file2 = new File(Realms.m_29950367(), "saves");
                                    file = C_18892947.this.m_25811785(new File(file2, C_18892947.this.f_62824390.getSaveName()));
                                    if (C_18892947.this.f_98901562) {
                                        C_18892947.this.m_18432426();
                                    } else if (C_18892947.this.m_29199978(file)) {
                                        C_18892947.this.f_03492186 = RealmsScreen.m_87326710("mco.upload.uploading", C_18892947.this.f_62824390.m_01641058());
                                        C_18569851 c_18569851 = new C_18569851(
                                            file,
                                            C_18892947.this.f_82077774,
                                            C_18892947.this.f_07382290,
                                            uploadInfo,
                                            Realms.m_89729042(),
                                            Realms.m_92587111(),
                                            Realms.m_15061106(),
                                            C_18892947.this.f_78789233
                                        );
                                        c_18569851.m_29558206(c_06979176 -> {
                                            if (c_06979176.f_11139338 >= 200 && c_06979176.f_11139338 < 300) {
                                                C_18892947.this.f_85988001 = true;
                                                C_18892947.this.f_03492186 = RealmsScreen.m_05352511("mco.upload.done");
                                                C_18892947.this.f_93266529.m_81866445(RealmsScreen.m_05352511("gui.done"));
                                                C_89028274.m_26905817(l);
                                            } else if (c_06979176.f_11139338 == 400 && c_06979176.f_77852315 != null) {
                                                C_18892947.this.f_76302150 = RealmsScreen.m_87326710("mco.upload.failed", c_06979176.f_77852315);
                                            } else {
                                                C_18892947.this.f_76302150 = RealmsScreen.m_87326710("mco.upload.failed", c_06979176.f_11139338);
                                            }
                                        });

                                        while (!c_18569851.m_69783216()) {
                                            if (C_18892947.this.f_98901562) {
                                                c_18569851.m_01802955();
                                                C_18892947.this.m_18432426();
                                                return;
                                            }

                                            try {
                                                Thread.sleep(500L);
                                            } catch (InterruptedException interruptedException) {
                                                C_18892947.f_66291326.error("Failed to check Realms file upload status");
                                            }
                                        }
                                    } else {
                                        long m = file.length();
                                        C_18892947.C_77474157 c_77474157 = C_18892947.m_99062512(m);
                                        C_18892947.C_77474157 c_774741572 = C_18892947.m_99062512(5368709120L);
                                        if (C_18892947.m_39877979(m, c_77474157).equals(C_18892947.m_39877979(5368709120L, c_774741572))
                                            && c_77474157 != C_18892947.C_77474157.B) {
                                            C_18892947.C_77474157 c_774741573 = C_18892947.C_77474157.values()[c_77474157.ordinal() - 1];
                                            C_18892947.this.f_76302150 = RealmsScreen.m_87326710(
                                                    "mco.upload.size.failure.line1", C_18892947.this.f_62824390.m_01641058()
                                                )
                                                + "\\n"
                                                + RealmsScreen.m_87326710(
                                                    "mco.upload.size.failure.line2",
                                                    C_18892947.m_39877979(m, c_774741573),
                                                    C_18892947.m_39877979(5368709120L, c_774741573)
                                                );
                                        } else {
                                            C_18892947.this.f_76302150 = RealmsScreen.m_87326710(
                                                    "mco.upload.size.failure.line1", C_18892947.this.f_62824390.m_01641058()
                                                )
                                                + "\\n"
                                                + RealmsScreen.m_87326710(
                                                    "mco.upload.size.failure.line2",
                                                    C_18892947.m_39877979(m, c_77474157),
                                                    C_18892947.m_39877979(5368709120L, c_774741572)
                                                );
                                        }
                                    }
                                }
                            }
                        }
                    } catch (IOException iOException) {
                        C_18892947.this.f_76302150 = RealmsScreen.m_87326710("mco.upload.failed", iOException.getMessage());
                    } catch (C_83700169 c_83700169) {
                        C_18892947.this.f_76302150 = RealmsScreen.m_87326710("mco.upload.failed", c_83700169.toString());
                    } catch (InterruptedException interruptedException2) {
                        C_18892947.f_66291326.error("Could not acquire upload lock");
                    } finally {
                        C_18892947.this.f_85988001 = true;
                        if (C_18892947.f_00371025.isHeldByCurrentThread()) {
                            C_18892947.f_00371025.unlock();
                            C_18892947.this.f_20934142 = false;
                            C_18892947.this.m_75989416();
                            C_18892947.this.addButton(C_18892947.this.f_93266529);
                            if (file != null) {
                                C_18892947.f_66291326.debug("Deleting file " + file.getAbsolutePath());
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

    private void m_18432426() {
        this.f_03492186 = m_05352511("mco.upload.cancelled");
        f_66291326.debug("Upload was cancelled");
    }

    private boolean m_29199978(File file) {
        return file.length() < 5368709120L;
    }

    private File m_25811785(File file) throws IOException {
        TarArchiveOutputStream tarArchiveOutputStream = null;

        try {
            File file2 = File.createTempFile("realms-upload-file", ".tar.gz");
            tarArchiveOutputStream = new TarArchiveOutputStream(new GZIPOutputStream(new FileOutputStream(file2)));
            tarArchiveOutputStream.setLongFileMode(3);
            this.m_72034737(tarArchiveOutputStream, file.getAbsolutePath(), "world", true);
            tarArchiveOutputStream.finish();
            return file2;
        } finally {
            if (tarArchiveOutputStream != null) {
                tarArchiveOutputStream.close();
            }
        }
    }

    private void m_72034737(TarArchiveOutputStream tarArchiveOutputStream, String string, String string2, boolean bl) throws IOException {
        if (!this.f_98901562) {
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
                        this.m_72034737(tarArchiveOutputStream, file2.getAbsolutePath(), string3 + "/", false);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    enum C_77474157 {
        B,
        KB,
        MB,
        GB;
    }
}

