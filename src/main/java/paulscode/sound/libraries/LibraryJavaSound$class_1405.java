package paulscode.sound.libraries;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.FloatControl.Type;
import javax.sound.sampled.Mixer.Info;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LibraryJavaSound$class_1405 {
    public static final int HIGH = 1;
    public static final int MEDIUM = 2;
    public static final int LOW = 3;
    public static final int NONE = 4;
    public static int MIXER_EXISTS_PRIORITY = 1;
    public static int MIN_SAMPLE_RATE_PRIORITY = 1;
    public static int MAX_SAMPLE_RATE_PRIORITY = 1;
    public static int LINE_COUNT_PRIORITY = 1;
    public static int GAIN_CONTROL_PRIORITY = 2;
    public static int PAN_CONTROL_PRIORITY = 2;
    public static int SAMPLE_RATE_CONTROL_PRIORITY = 3;
    public Info mixerInfo = null;
    public int rank = 0;
    public boolean mixerExists = false;
    public boolean minSampleRateOK = false;
    public boolean maxSampleRateOK = false;
    public boolean lineCountOK = false;
    public boolean gainControlOK = false;
    public boolean panControlOK = false;
    public boolean sampleRateControlOK = false;
    public int minSampleRatePossible = -1;
    public int maxSampleRatePossible = -1;
    public int maxLinesPossible = 0;

    public LibraryJavaSound$class_1405() {
    }

    public LibraryJavaSound$class_1405(Info var1, int var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7, boolean var8, boolean var9) {
        this.mixerInfo = var1;
        this.rank = var2;
        this.mixerExists = var3;
        this.minSampleRateOK = var4;
        this.maxSampleRateOK = var5;
        this.lineCountOK = var6;
        this.gainControlOK = var7;
        this.panControlOK = var8;
        this.sampleRateControlOK = var9;
    }

    public void rank(Info var1) {
        if (var1 == null) {
            throw new LibraryJavaSound$class_1404("No Mixer info specified in method 'MixerRanking.rank'", this);
        }

        this.mixerInfo = var1;

        Mixer var2;
        try {
            var2 = AudioSystem.getMixer(this.mixerInfo);
        } catch (Exception var17) {
            throw new LibraryJavaSound$class_1404("Unable to acquire the specified Mixer in method 'MixerRanking.rank'", this);
        }

        if (var2 == null) {
            throw new LibraryJavaSound$class_1404("Unable to acquire the specified Mixer in method 'MixerRanking.rank'", this);
        }

        this.mixerExists = true;

        javax.sound.sampled.DataLine.Info var4;
        try {
            AudioFormat var3 = new AudioFormat(LibraryJavaSound.access$000(false, 0), 16, 2, true, false);
            var4 = new javax.sound.sampled.DataLine.Info(SourceDataLine.class, var3);
        } catch (Exception var16) {
            throw new LibraryJavaSound$class_1404("Invalid minimum sample-rate specified in method 'MixerRanking.rank'", this);
        }

        if (!AudioSystem.isLineSupported(var4)) {
            if (MIN_SAMPLE_RATE_PRIORITY == 1) {
                throw new LibraryJavaSound$class_1404("Specified minimum sample-rate not possible for Mixer '" + this.mixerInfo.getName() + "'", this);
            }
        } else {
            this.minSampleRateOK = true;
        }

        try {
            AudioFormat var20 = new AudioFormat(LibraryJavaSound.access$100(false, 0), 16, 2, true, false);
            var4 = new javax.sound.sampled.DataLine.Info(SourceDataLine.class, var20);
        } catch (Exception var15) {
            throw new LibraryJavaSound$class_1404("Invalid maximum sample-rate specified in method 'MixerRanking.rank'", this);
        }

        if (!AudioSystem.isLineSupported(var4)) {
            if (MAX_SAMPLE_RATE_PRIORITY == 1) {
                throw new LibraryJavaSound$class_1404("Specified maximum sample-rate not possible for Mixer '" + this.mixerInfo.getName() + "'", this);
            }
        } else {
            this.maxSampleRateOK = true;
        }

        if (this.minSampleRateOK) {
            this.minSampleRatePossible = LibraryJavaSound.access$000(false, 0);
        } else {
            int var5 = LibraryJavaSound.access$000(false, 0);
            int var6 = LibraryJavaSound.access$100(false, 0);

            while (var6 - var5 > 1) {
                int var7 = var5 + (var6 - var5) / 2;
                AudioFormat var21 = new AudioFormat(var7, 16, 2, true, false);
                var4 = new javax.sound.sampled.DataLine.Info(SourceDataLine.class, var21);
                if (AudioSystem.isLineSupported(var4)) {
                    this.minSampleRatePossible = var7;
                    var6 = var7;
                } else {
                    var5 = var7;
                }
            }
        }

        if (this.maxSampleRateOK) {
            this.maxSampleRatePossible = LibraryJavaSound.access$100(false, 0);
        } else if (this.minSampleRatePossible != -1) {
            int var31 = LibraryJavaSound.access$100(false, 0);
            int var30 = this.minSampleRatePossible;

            while (var31 - var30 > 1) {
                int var32 = var30 + (var31 - var30) / 2;
                AudioFormat var22 = new AudioFormat(var32, 16, 2, true, false);
                var4 = new javax.sound.sampled.DataLine.Info(SourceDataLine.class, var22);
                if (AudioSystem.isLineSupported(var4)) {
                    this.maxSampleRatePossible = var32;
                    var30 = var32;
                } else {
                    var31 = var32;
                }
            }
        }

        if (this.minSampleRatePossible != -1 && this.maxSampleRatePossible != -1) {
            AudioFormat var23 = new AudioFormat(this.minSampleRatePossible, 16, 2, true, false);
            Clip var8 = null;

            try {
                javax.sound.sampled.DataLine.Info var9 = new javax.sound.sampled.DataLine.Info(Clip.class, var23);
                var8 = (Clip)var2.getLine(var9);
                byte[] var10 = new byte[10];
                var8.open(var23, var10, 0, var10.length);
            } catch (Exception var14) {
                throw new LibraryJavaSound$class_1404(
                    "Unable to attach an actual audio buffer to an actual Clip... Mixer '" + this.mixerInfo.getName() + "' is unuseable.", this
                );
            }

            this.maxLinesPossible = 1;
            var4 = new javax.sound.sampled.DataLine.Info(SourceDataLine.class, var23);
            SourceDataLine[] var35 = new SourceDataLine[LibraryJavaSound.access$200(false, 0) - 1];
            boolean var37 = false;

            for (int var11 = 1; var11 < var35.length + 1; var11++) {
                try {
                    var35[var11 - 1] = (SourceDataLine)var2.getLine(var4);
                } catch (Exception var18) {
                    if (var11 == 0) {
                        throw new LibraryJavaSound$class_1404("No output lines possible for Mixer '" + this.mixerInfo.getName() + "'", this);
                    }

                    if (LINE_COUNT_PRIORITY == 1) {
                        throw new LibraryJavaSound$class_1404(
                            "Specified maximum number of lines not possible for Mixer '" + this.mixerInfo.getName() + "'", this
                        );
                    }
                    break;
                }

                this.maxLinesPossible = var11 + 1;
            }

            try {
                var8.close();
            } catch (Exception var13) {
            }

            var8 = null;
            if (this.maxLinesPossible == LibraryJavaSound.access$200(false, 0)) {
                this.lineCountOK = true;
            }

            if (!LibraryJavaSound.access$300(false, false)) {
                GAIN_CONTROL_PRIORITY = 4;
            } else if (!var35[0].isControlSupported(Type.MASTER_GAIN)) {
                if (GAIN_CONTROL_PRIORITY == 1) {
                    throw new LibraryJavaSound$class_1404("Gain control not available for Mixer '" + this.mixerInfo.getName() + "'", this);
                }
            } else {
                this.gainControlOK = true;
            }

            if (!LibraryJavaSound.access$400(false, false)) {
                PAN_CONTROL_PRIORITY = 4;
            } else if (!var35[0].isControlSupported(Type.PAN)) {
                if (PAN_CONTROL_PRIORITY == 1) {
                    throw new LibraryJavaSound$class_1404("Pan control not available for Mixer '" + this.mixerInfo.getName() + "'", this);
                }
            } else {
                this.panControlOK = true;
            }

            if (!LibraryJavaSound.access$500(false, false)) {
                SAMPLE_RATE_CONTROL_PRIORITY = 4;
            } else if (!var35[0].isControlSupported(Type.SAMPLE_RATE)) {
                if (SAMPLE_RATE_CONTROL_PRIORITY == 1) {
                    throw new LibraryJavaSound$class_1404("Sample-rate control not available for Mixer '" + this.mixerInfo.getName() + "'", this);
                }
            } else {
                this.sampleRateControlOK = true;
            }

            this.rank = this.rank + this.getRankValue(this.mixerExists, MIXER_EXISTS_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.minSampleRateOK, MIN_SAMPLE_RATE_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.maxSampleRateOK, MAX_SAMPLE_RATE_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.lineCountOK, LINE_COUNT_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.gainControlOK, GAIN_CONTROL_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.panControlOK, PAN_CONTROL_PRIORITY);
            this.rank = this.rank + this.getRankValue(this.sampleRateControlOK, SAMPLE_RATE_CONTROL_PRIORITY);
            Object var19 = null;
            Object var24 = null;
            Object var29 = null;
            var35 = null;
        } else {
            throw new LibraryJavaSound$class_1404("No possible sample-rate found for Mixer '" + this.mixerInfo.getName() + "'", this);
        }
    }

    private int getRankValue(boolean var1, int var2) {
        if (var1) {
            return 2;
        } else if (var2 == 4) {
            return 2;
        } else {
            return var2 == 3 ? 1 : 0;
        }
    }
}

