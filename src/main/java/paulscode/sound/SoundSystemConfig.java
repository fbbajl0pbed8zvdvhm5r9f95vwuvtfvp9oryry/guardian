package paulscode.sound;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.ListIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundSystemConfig {
    public static final Object THREAD_SYNC = new Object();
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_STREAMING = 1;
    public static final int ATTENUATION_NONE = 0;
    public static final int ATTENUATION_ROLLOFF = 1;
    public static final int ATTENUATION_LINEAR = 2;
    public static String EXTENSION_MIDI = ".*[mM][iI][dD][iI]?$";
    public static String PREFIX_URL = "^[hH][tT][tT][pP]://.*";
    private static SoundSystemLogger logger = null;
    private static LinkedList<Class> libraries;
    private static LinkedList<SoundSystemConfig$Codec> codecs = null;
    private static LinkedList<IStreamListener> streamListeners = null;
    private static final Object streamListenersLock = new Object();
    private static int numberNormalChannels = 28;
    private static int numberStreamingChannels = 4;
    private static float masterGain = 1.0F;
    private static int defaultAttenuationModel = 1;
    private static float defaultRolloffFactor = 0.03F;
    private static float dopplerFactor = 0.0F;
    private static float dopplerVelocity = 1.0F;
    private static float defaultFadeDistance = 1000.0F;
    private static String soundFilesPackage = "Sounds/";
    private static int streamingBufferSize = 131072;
    private static int numberStreamingBuffers = 3;
    private static boolean streamQueueFormatsMatch = false;
    private static int maxFileSize = 268435456;
    private static int fileChunkSize = 1048576;
    private static boolean midiCodec = false;
    private static String overrideMIDISynthesizer = "";

    public static void addLibrary(Class var0) {
        if (var0 == null) {
            throw new SoundSystemException("Parameter null in method 'addLibrary'", 2);
        }

        if (!Library.class.isAssignableFrom(var0)) {
            throw new SoundSystemException("The specified class does not extend class 'Library' in method 'addLibrary'");
        }

        if (libraries == null) {
            libraries = new LinkedList<>();
        }

        if (!libraries.contains(var0)) {
            libraries.add(var0);
        }
    }

    public static void removeLibrary(Class var0) {
        if (libraries != null && var0 != null) {
            libraries.remove(var0);
        }
    }

    public static LinkedList<Class> getLibraries() {
        return libraries;
    }

    public static boolean libraryCompatible(Class var0) {
        if (var0 == null) {
            errorMessage("Parameter 'libraryClass' null in method'librayCompatible'");
            return false;
        } else if (!Library.class.isAssignableFrom(var0)) {
            errorMessage("The specified class does not extend class 'Library' in method 'libraryCompatible'");
            return false;
        } else {
            Object var1 = runMethod(var0, "libraryCompatible", new Class[0], new Object[0]);
            if (var1 == null) {
                errorMessage("Method 'Library.libraryCompatible' returned 'null' in method 'libraryCompatible'");
                return false;
            } else {
                return (Boolean)var1;
            }
        }
    }

    public static String getLibraryTitle(Class var0) {
        if (var0 == null) {
            errorMessage("Parameter 'libraryClass' null in method'getLibrayTitle'");
            return null;
        } else if (!Library.class.isAssignableFrom(var0)) {
            errorMessage("The specified class does not extend class 'Library' in method 'getLibraryTitle'");
            return null;
        } else {
            Object var1 = runMethod(var0, "getTitle", new Class[0], new Object[0]);
            if (var1 == null) {
                errorMessage("Method 'Library.getTitle' returned 'null' in method 'getLibraryTitle'");
                return null;
            } else {
                return (String)var1;
            }
        }
    }

    public static String getLibraryDescription(Class var0) {
        if (var0 == null) {
            errorMessage("Parameter 'libraryClass' null in method'getLibrayDescription'");
            return null;
        } else if (!Library.class.isAssignableFrom(var0)) {
            errorMessage("The specified class does not extend class 'Library' in method 'getLibraryDescription'");
            return null;
        } else {
            Object var1 = runMethod(var0, "getDescription", new Class[0], new Object[0]);
            if (var1 == null) {
                errorMessage("Method 'Library.getDescription' returned 'null' in method 'getLibraryDescription'");
                return null;
            } else {
                return (String)var1;
            }
        }
    }

    public static boolean reverseByteOrder(Class var0) {
        if (var0 == null) {
            errorMessage("Parameter 'libraryClass' null in method'reverseByteOrder'");
            return false;
        } else if (!Library.class.isAssignableFrom(var0)) {
            errorMessage("The specified class does not extend class 'Library' in method 'reverseByteOrder'");
            return false;
        } else {
            Object var1 = runMethod(var0, "reversByteOrder", new Class[0], new Object[0]);
            if (var1 == null) {
                errorMessage("Method 'Library.reverseByteOrder' returned 'null' in method 'getLibraryDescription'");
                return false;
            } else {
                return (Boolean)var1;
            }
        }
    }

    public static void setLogger(SoundSystemLogger var0) {
        logger = var0;
    }

    public static SoundSystemLogger getLogger() {
        return logger;
    }

    public static synchronized void setNumberNormalChannels(int var0) {
        numberNormalChannels = var0;
    }

    public static synchronized int getNumberNormalChannels() {
        return numberNormalChannels;
    }

    public static synchronized void setNumberStreamingChannels(int var0) {
        numberStreamingChannels = var0;
    }

    public static synchronized int getNumberStreamingChannels() {
        return numberStreamingChannels;
    }

    public static synchronized void setMasterGain(float var0) {
        masterGain = var0;
    }

    public static synchronized float getMasterGain() {
        return masterGain;
    }

    public static synchronized void setDefaultAttenuation(int var0) {
        defaultAttenuationModel = var0;
    }

    public static synchronized int getDefaultAttenuation() {
        return defaultAttenuationModel;
    }

    public static synchronized void setDefaultRolloff(float var0) {
        defaultRolloffFactor = var0;
    }

    public static synchronized float getDopplerFactor() {
        return dopplerFactor;
    }

    public static synchronized void setDopplerFactor(float var0) {
        dopplerFactor = var0;
    }

    public static synchronized float getDopplerVelocity() {
        return dopplerVelocity;
    }

    public static synchronized void setDopplerVelocity(float var0) {
        dopplerVelocity = var0;
    }

    public static synchronized float getDefaultRolloff() {
        return defaultRolloffFactor;
    }

    public static synchronized void setDefaultFadeDistance(float var0) {
        defaultFadeDistance = var0;
    }

    public static synchronized float getDefaultFadeDistance() {
        return defaultFadeDistance;
    }

    public static synchronized void setSoundFilesPackage(String var0) {
        soundFilesPackage = var0;
    }

    public static synchronized String getSoundFilesPackage() {
        return soundFilesPackage;
    }

    public static synchronized void setStreamingBufferSize(int var0) {
        streamingBufferSize = var0;
    }

    public static synchronized int getStreamingBufferSize() {
        return streamingBufferSize;
    }

    public static synchronized void setNumberStreamingBuffers(int var0) {
        numberStreamingBuffers = var0;
    }

    public static synchronized int getNumberStreamingBuffers() {
        return numberStreamingBuffers;
    }

    public static synchronized void setStreamQueueFormatsMatch(boolean var0) {
        streamQueueFormatsMatch = var0;
    }

    public static synchronized boolean getStreamQueueFormatsMatch() {
        return streamQueueFormatsMatch;
    }

    public static synchronized void setMaxFileSize(int var0) {
        maxFileSize = var0;
    }

    public static synchronized int getMaxFileSize() {
        return maxFileSize;
    }

    public static synchronized void setFileChunkSize(int var0) {
        fileChunkSize = var0;
    }

    public static synchronized int getFileChunkSize() {
        return fileChunkSize;
    }

    public static synchronized String getOverrideMIDISynthesizer() {
        return overrideMIDISynthesizer;
    }

    public static synchronized void setOverrideMIDISynthesizer(String var0) {
        overrideMIDISynthesizer = var0;
    }

    public static synchronized void setCodec(String var0, Class var1) {
        if (var0 == null) {
            throw new SoundSystemException("Parameter 'extension' null in method 'setCodec'.", 2);
        }

        if (var1 == null) {
            throw new SoundSystemException("Parameter 'iCodecClass' null in method 'setCodec'.", 2);
        }

        if (!ICodec.class.isAssignableFrom(var1)) {
            throw new SoundSystemException("The specified class does not implement interface 'ICodec' in method 'setCodec'", 3);
        }

        if (codecs == null) {
            codecs = new LinkedList<>();
        }

        ListIterator var2 = codecs.listIterator();

        while (var2.hasNext()) {
            SoundSystemConfig$Codec var3 = (SoundSystemConfig$Codec)var2.next();
            if (var0.matches(var3.extensionRegX)) {
                var2.remove();
            }
        }

        codecs.add(new SoundSystemConfig$Codec(var0, var1));
        if (var0.matches(EXTENSION_MIDI)) {
            midiCodec = true;
        }
    }

    public static synchronized ICodec getCodec(String var0) {
        if (codecs == null) {
            return null;
        }

        for (SoundSystemConfig$Codec var2 : codecs) {
            if (var0.matches(var2.extensionRegX)) {
                return var2.getInstance();
            }
        }

        return null;
    }

    public static boolean midiCodec() {
        return midiCodec;
    }

    public static void addStreamListener(IStreamListener var0) {
        synchronized (streamListenersLock) {
            if (streamListeners == null) {
                streamListeners = new LinkedList<>();
            }

            if (!streamListeners.contains(var0)) {
                streamListeners.add(var0);
            }
        }
    }

    public static void removeStreamListener(IStreamListener var0) {
        synchronized (streamListenersLock) {
            if (streamListeners == null) {
                streamListeners = new LinkedList<>();
            }

            if (streamListeners.contains(var0)) {
                streamListeners.remove(var0);
            }
        }
    }

    public static void notifyEOS(String var0, int var1) {
        synchronized (streamListenersLock) {
            if (streamListeners == null) {
                return;
            }
        }

        String var5 = var0;
        int var3 = var1;
        new SoundSystemConfig$1(var5, var3).start();
    }

    private static void errorMessage(String var0) {
        if (logger != null) {
            logger.errorMessage("SoundSystemConfig", var0, 0);
        }
    }

    private static Object runMethod(Class var0, String var1, Class[] var2, Object[] var3) {
        Method var4 = null;

        try {
            var4 = var0.getMethod(var1, var2);
        } catch (NoSuchMethodException var12) {
            errorMessage("NoSuchMethodException thrown when attempting to call method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        } catch (SecurityException var13) {
            errorMessage("Access denied when attempting to call method '" + var1 + "' in method 'runMethod'");
            return null;
        } catch (NullPointerException var14) {
            errorMessage("NullPointerException thrown when attempting to call method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        }

        if (var4 == null) {
            errorMessage("Method '" + var1 + "' not found for the class " + "specified in method 'runMethod'");
            return null;
        }

        Object var5 = null;

        try {
            return var4.invoke(null, var3);
        } catch (IllegalAccessException var7) {
            errorMessage("IllegalAccessException thrown when attempting to invoke method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        } catch (IllegalArgumentException var8) {
            errorMessage("IllegalArgumentException thrown when attempting to invoke method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        } catch (InvocationTargetException var9) {
            errorMessage("InvocationTargetException thrown while attempting to invoke method 'Library.getTitle' in method 'getLibraryTitle'");
            return null;
        } catch (NullPointerException var10) {
            errorMessage("NullPointerException thrown when attempting to invoke method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        } catch (ExceptionInInitializerError var11) {
            errorMessage("ExceptionInInitializerError thrown when attempting to invoke method '" + var1 + "' in " + "method 'runMethod'");
            return null;
        }
    }
}

