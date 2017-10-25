package paulscode.sound.libraries;

import com.google.common.collect.Maps;
import java.net.URL;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCCapabilities;
import paulscode.sound.Channel;
import paulscode.sound.FilenameURL;
import paulscode.sound.ICodec;
import paulscode.sound.Library;
import paulscode.sound.ListenerData;
import paulscode.sound.SoundBuffer;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.Source;

@Environment(EnvType.CLIENT)
public class LibraryLWJGL3 extends Library {
    private FloatBuffer listenerPositionAL;
    private FloatBuffer listenerOrientation;
    private FloatBuffer listenerVelocity;
    private Map<String, IntBuffer> ALBufferMap;
    private static boolean alPitchSupported = true;
    private String stage = "PreInit";
    private long deviceHandle;
    private long context;

    public LibraryLWJGL3() throws SoundSystemException {
        this.ALBufferMap = Maps.newHashMap();
        this.reverseByteOrder = true;
    }

    @Override
    public void init() throws SoundSystemException {
        boolean bl = false;
        long l = ALC10.alcOpenDevice((ByteBuffer)null);
        if (l == 0L) {
            throw new LibraryLWJGL3.Exception("Failed to open default device", 101);
        }

        ALCCapabilities aLCCapabilities = ALC.createCapabilities(l);
        if (!aLCCapabilities.OpenALC10) {
            throw new LibraryLWJGL3.Exception("OpenAL 1.0 not supported", 101);
        }

        this.context = ALC10.alcCreateContext(l, (IntBuffer)null);
        ALC10.alcMakeContextCurrent(this.context);
        AL.createCapabilities(aLCCapabilities);
        this.message("OpenAL initialized.");
        this.listenerPositionAL = BufferUtils.createFloatBuffer(3)
            .put(new float[]{this.listener.position.x, this.listener.position.y, this.listener.position.z});
        this.listenerOrientation = BufferUtils.createFloatBuffer(6)
            .put(
                new float[]{this.listener.lookAt.x, this.listener.lookAt.y, this.listener.lookAt.z, this.listener.up.x, this.listener.up.y, this.listener.up.z}
            );
        this.listenerVelocity = BufferUtils.createFloatBuffer(3).put(new float[]{0.0F, 0.0F, 0.0F});
        ((Buffer)this.listenerPositionAL).flip();
        ((Buffer)this.listenerOrientation).flip();
        ((Buffer)this.listenerVelocity).flip();
        this.stage = "Post Init";
        AL10.alListenerfv(4100, this.listenerPositionAL);
        bl = this.checkALError() || bl;
        AL10.alListenerfv(4111, this.listenerOrientation);
        bl = this.checkALError() || bl;
        AL10.alListenerfv(4102, this.listenerVelocity);
        bl = this.checkALError() || bl;
        AL10.alDopplerFactor(SoundSystemConfig.getDopplerFactor());
        bl = this.checkALError() || bl;
        AL10.alDopplerVelocity(SoundSystemConfig.getDopplerVelocity());
        bl = this.checkALError() || bl;
        if (bl) {
            this.importantMessage("OpenAL did not initialize properly!");
            throw new LibraryLWJGL3.Exception("Problem encountered while loading OpenAL or creating the listener. Probable cause: OpenAL not supported", 101);
        }

        super.init();
        ChannelLWJGL3OpenAL channelLWJGL3OpenAL = (ChannelLWJGL3OpenAL)this.normalChannels.get(1);

        try {
            AL10.alSourcef(channelLWJGL3OpenAL.ALSource.get(0), 4099, 1.0F);
            if (this.checkALError()) {
                alPitchSupported(true, false);
                throw new LibraryLWJGL3.Exception("OpenAL: AL_PITCH not supported.", 108);
            }

            alPitchSupported(true, true);
        } catch (java.lang.Exception exception) {
            alPitchSupported(true, false);
            throw new LibraryLWJGL3.Exception("OpenAL: AL_PITCH not supported.", 108);
        }

        this.stage = "Running";
    }

    @Override
    protected Channel createChannel(int i) {
        IntBuffer intBuffer = BufferUtils.createIntBuffer(1);

        try {
            AL10.alGenSources(intBuffer);
        } catch (java.lang.Exception exception) {
            AL10.alGetError();
            return null;
        }

        return AL10.alGetError() != 0 ? null : new ChannelLWJGL3OpenAL(i, intBuffer);
    }

    @Override
    public void cleanup() {
        super.cleanup();

        for (String string : this.bufferMap.keySet()) {
            IntBuffer intBuffer = this.ALBufferMap.get(string);
            if (intBuffer != null) {
                AL10.alDeleteBuffers(intBuffer);
                this.checkALError();
                ((Buffer)intBuffer).clear();
            }
        }

        this.bufferMap.clear();
        ALC10.alcDestroyContext(this.context);
        if (this.deviceHandle != 0L) {
            ALC10.alcCloseDevice(this.deviceHandle);
        }

        this.bufferMap = null;
        this.listenerPositionAL = null;
        this.listenerOrientation = null;
        this.listenerVelocity = null;
    }

    @Override
    public boolean loadSound(FilenameURL filenameURL) {
        if (this.bufferMap == null) {
            this.bufferMap = Maps.newHashMap();
            this.importantMessage("Buffer Map was null in method 'loadSound'");
        }

        if (this.ALBufferMap == null) {
            this.ALBufferMap = Maps.newHashMap();
            this.importantMessage("Open AL Buffer Map was null in method 'loadSound'");
        }

        if (this.errorCheck(filenameURL == null, "Filename/URL not specified in method 'loadSound'")) {
            return false;
        }

        if (this.bufferMap.get(filenameURL.getFilename()) != null) {
            return true;
        }

        ICodec iCodec = SoundSystemConfig.getCodec(filenameURL.getFilename());
        if (this.errorCheck(iCodec == null, "No codec found for file '" + filenameURL.getFilename() + "' in method 'loadSound'")) {
            return false;
        }

        iCodec.reverseByteOrder(true);
        URL uRL = filenameURL.getURL();
        if (this.errorCheck(uRL == null, "Unable to open file '" + filenameURL.getFilename() + "' in method 'loadSound'")) {
            return false;
        }

        iCodec.initialize(uRL);
        SoundBuffer soundBuffer = iCodec.readAll();
        iCodec.cleanup();
        ICodec var8 = null;
        if (this.errorCheck(soundBuffer == null, "Sound buffer null in method 'loadSound'")) {
            return false;
        }

        this.bufferMap.put(filenameURL.getFilename(), soundBuffer);
        AudioFormat audioFormat = soundBuffer.audioFormat;
        int i;
        if (audioFormat.getChannels() == 1) {
            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4352;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'loadSound'");
                    return false;
                }

                i = 4353;
            }
        } else {
            if (audioFormat.getChannels() != 2) {
                this.errorMessage("File neither mono nor stereo in method 'loadSound'");
                return false;
            }

            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4354;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'loadSound'");
                    return false;
                }

                i = 4355;
            }
        }

        IntBuffer intBuffer = BufferUtils.createIntBuffer(1);
        AL10.alGenBuffers(intBuffer);
        if (this.errorCheck(AL10.alGetError() != 0, "alGenBuffers error when loading " + filenameURL.getFilename())) {
            return false;
        }

        AL10.alBufferData(
            intBuffer.get(0),
            i,
            (ByteBuffer)((Buffer)BufferUtils.createByteBuffer(soundBuffer.audioData.length).put(soundBuffer.audioData)).flip(),
            (int)audioFormat.getSampleRate()
        );
        if (this.errorCheck(AL10.alGetError() != 0, "alBufferData error when loading " + filenameURL.getFilename())
            && this.errorCheck(intBuffer == null, "Sound buffer was not created for " + filenameURL.getFilename())) {
            return false;
        }

        this.ALBufferMap.put(filenameURL.getFilename(), intBuffer);
        return true;
    }

    @Override
    public boolean loadSound(SoundBuffer soundBuffer, String string) {
        if (this.bufferMap == null) {
            this.bufferMap = Maps.newHashMap();
            this.importantMessage("Buffer Map was null in method 'loadSound'");
        }

        if (this.ALBufferMap == null) {
            this.ALBufferMap = Maps.newHashMap();
            this.importantMessage("Open AL Buffer Map was null in method 'loadSound'");
        }

        if (this.errorCheck(string == null, "Identifier not specified in method 'loadSound'")) {
            return false;
        }

        if (this.bufferMap.get(string) != null) {
            return true;
        }

        if (this.errorCheck(soundBuffer == null, "Sound buffer null in method 'loadSound'")) {
            return false;
        }

        this.bufferMap.put(string, soundBuffer);
        AudioFormat audioFormat = soundBuffer.audioFormat;
        int i;
        if (audioFormat.getChannels() == 1) {
            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4352;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'loadSound'");
                    return false;
                }

                i = 4353;
            }
        } else {
            if (audioFormat.getChannels() != 2) {
                this.errorMessage("File neither mono nor stereo in method 'loadSound'");
                return false;
            }

            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4354;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'loadSound'");
                    return false;
                }

                i = 4355;
            }
        }

        IntBuffer intBuffer = BufferUtils.createIntBuffer(1);
        AL10.alGenBuffers(intBuffer);
        if (this.errorCheck(AL10.alGetError() != 0, "alGenBuffers error when saving " + string)) {
            return false;
        }

        AL10.alBufferData(
            intBuffer.get(0),
            i,
            (ByteBuffer)((Buffer)BufferUtils.createByteBuffer(soundBuffer.audioData.length).put(soundBuffer.audioData)).flip(),
            (int)audioFormat.getSampleRate()
        );
        if (this.errorCheck(AL10.alGetError() != 0, "alBufferData error when saving " + string)
            && this.errorCheck(intBuffer == null, "Sound buffer was not created for " + string)) {
            return false;
        }

        this.ALBufferMap.put(string, intBuffer);
        return true;
    }

    @Override
    public void unloadSound(String string) {
        this.ALBufferMap.remove(string);
        super.unloadSound(string);
    }

    @Override
    public void setMasterVolume(float f) {
        super.setMasterVolume(f);
        AL10.alListenerf(4106, f);
        this.checkALError();
    }

    @Override
    public void newSource(boolean bl, boolean bl2, boolean bl3, String string, FilenameURL filenameURL, float f, float g, float h, int i, float j) {
        IntBuffer intBuffer = null;
        if (!bl2) {
            intBuffer = this.ALBufferMap.get(filenameURL.getFilename());
            if (intBuffer == null && !this.loadSound(filenameURL)) {
                this.errorMessage(String.format("Source '%s' was not created because an error occurred while loading %s", string, filenameURL.getFilename()));
                return;
            }

            intBuffer = this.ALBufferMap.get(filenameURL.getFilename());
            if (intBuffer == null) {
                this.errorMessage(String.format("Source '%s' was not created because a sound buffer was not found for %s", string, filenameURL.getFilename()));
                return;
            }
        }

        SoundBuffer soundBuffer = null;
        if (!bl2) {
            soundBuffer = this.bufferMap.get(filenameURL.getFilename());
            if (soundBuffer == null && !this.loadSound(filenameURL)) {
                this.errorMessage(String.format("Source '%s' was not created because an error occurred while loading %s", string, filenameURL.getFilename()));
                return;
            }

            soundBuffer = this.bufferMap.get(filenameURL.getFilename());
            if (soundBuffer == null) {
                this.errorMessage(String.format("Source '%s' was not created because audio data was not found for %s", string, filenameURL.getFilename()));
                return;
            }
        }

        this.sourceMap
            .put(string, new SourceLWJGL3OpenAL(this.listenerPositionAL, intBuffer, bl, bl2, bl3, string, filenameURL, soundBuffer, f, g, h, i, j, false));
    }

    @Override
    public void rawDataStream(AudioFormat audioFormat, boolean bl, String string, float f, float g, float h, int i, float j) {
        this.sourceMap.put(string, new SourceLWJGL3OpenAL(this.listenerPositionAL, audioFormat, bl, string, f, g, h, i, j));
    }

    @Override
    public void quickPlay(boolean bl, boolean bl2, boolean bl3, String string, FilenameURL filenameURL, float f, float g, float h, int i, float j, boolean bl4) {
        IntBuffer intBuffer = null;
        if (!bl2) {
            intBuffer = this.ALBufferMap.get(filenameURL.getFilename());
            if (intBuffer == null) {
                this.loadSound(filenameURL);
            }

            intBuffer = this.ALBufferMap.get(filenameURL.getFilename());
            if (intBuffer == null) {
                this.errorMessage("Sound buffer was not created for " + filenameURL.getFilename());
                return;
            }
        }

        SoundBuffer soundBuffer = null;
        if (!bl2) {
            soundBuffer = this.bufferMap.get(filenameURL.getFilename());
            if (soundBuffer == null && !this.loadSound(filenameURL)) {
                this.errorMessage(String.format("Source '%s' was not created because an error occurred while loading %s", string, filenameURL.getFilename()));
                return;
            }

            soundBuffer = this.bufferMap.get(filenameURL.getFilename());
            if (soundBuffer == null) {
                this.errorMessage(String.format("Source '%s' was not created because audio data was not found for %s", string, filenameURL.getFilename()));
                return;
            }
        }

        SourceLWJGL3OpenAL sourceLWJGL3OpenAL = new SourceLWJGL3OpenAL(
            this.listenerPositionAL, intBuffer, bl, bl2, bl3, string, filenameURL, soundBuffer, f, g, h, i, j, false
        );
        this.sourceMap.put(string, sourceLWJGL3OpenAL);
        this.play(sourceLWJGL3OpenAL);
        if (bl4) {
            sourceLWJGL3OpenAL.setTemporary(true);
        }
    }

    @Override
    public void copySources(HashMap<String, Source> hashMap) {
        if (hashMap != null) {
            Set<String> set = hashMap.keySet();
            Iterator<String> iterator = set.iterator();
            if (this.bufferMap == null) {
                this.bufferMap = Maps.newHashMap();
                this.importantMessage("Buffer Map was null in method 'copySources'");
            }

            if (this.ALBufferMap == null) {
                this.ALBufferMap = Maps.newHashMap();
                this.importantMessage("Open AL Buffer Map was null in method 'copySources'");
            }

            this.sourceMap.clear();

            while (iterator.hasNext()) {
                String string = iterator.next();
                Source source = hashMap.get(string);
                if (source != null) {
                    SoundBuffer soundBuffer = null;
                    if (!source.toStream) {
                        this.loadSound(source.filenameURL);
                        soundBuffer = this.bufferMap.get(source.filenameURL.getFilename());
                    }

                    if (source.toStream || soundBuffer != null) {
                        this.sourceMap
                            .put(
                                string,
                                new SourceLWJGL3OpenAL(this.listenerPositionAL, this.ALBufferMap.get(source.filenameURL.getFilename()), source, soundBuffer)
                            );
                    }
                }
            }
        }
    }

    @Override
    public void setListenerPosition(float f, float g, float h) {
        super.setListenerPosition(f, g, h);
        this.listenerPositionAL.put(0, f);
        this.listenerPositionAL.put(1, g);
        this.listenerPositionAL.put(2, h);
        AL10.alListenerfv(4100, this.listenerPositionAL);
        this.checkALError();
    }

    @Override
    public void setListenerAngle(float f) {
        super.setListenerAngle(f);
        this.listenerOrientation.put(0, this.listener.lookAt.x);
        this.listenerOrientation.put(2, this.listener.lookAt.z);
        AL10.alListenerfv(4111, this.listenerOrientation);
        this.checkALError();
    }

    @Override
    public void setListenerOrientation(float f, float g, float h, float i, float j, float k) {
        super.setListenerOrientation(f, g, h, i, j, k);
        this.listenerOrientation.put(0, f);
        this.listenerOrientation.put(1, g);
        this.listenerOrientation.put(2, h);
        this.listenerOrientation.put(3, i);
        this.listenerOrientation.put(4, j);
        this.listenerOrientation.put(5, k);
        AL10.alListenerfv(4111, this.listenerOrientation);
        this.checkALError();
    }

    @Override
    public void setListenerData(ListenerData listenerData) {
        super.setListenerData(listenerData);
        this.listenerPositionAL.put(0, listenerData.position.x);
        this.listenerPositionAL.put(1, listenerData.position.y);
        this.listenerPositionAL.put(2, listenerData.position.z);
        AL10.alListenerfv(4100, this.listenerPositionAL);
        this.checkALError();
        this.listenerOrientation.put(0, listenerData.lookAt.x);
        this.listenerOrientation.put(1, listenerData.lookAt.y);
        this.listenerOrientation.put(2, listenerData.lookAt.z);
        this.listenerOrientation.put(3, listenerData.up.x);
        this.listenerOrientation.put(4, listenerData.up.y);
        this.listenerOrientation.put(5, listenerData.up.z);
        AL10.alListenerfv(4111, this.listenerOrientation);
        this.checkALError();
        this.listenerVelocity.put(0, listenerData.velocity.x);
        this.listenerVelocity.put(1, listenerData.velocity.y);
        this.listenerVelocity.put(2, listenerData.velocity.z);
        AL10.alListenerfv(4102, this.listenerVelocity);
        this.checkALError();
    }

    @Override
    public void setListenerVelocity(float f, float g, float h) {
        super.setListenerVelocity(f, g, h);
        this.listenerVelocity.put(0, this.listener.velocity.x);
        this.listenerVelocity.put(1, this.listener.velocity.y);
        this.listenerVelocity.put(2, this.listener.velocity.z);
        AL10.alListenerfv(4102, this.listenerVelocity);
    }

    @Override
    public void dopplerChanged() {
        super.dopplerChanged();
        AL10.alDopplerFactor(SoundSystemConfig.getDopplerFactor());
        this.checkALError();
        AL10.alDopplerVelocity(SoundSystemConfig.getDopplerVelocity());
        this.checkALError();
    }

    private boolean checkALError() {
        switch (AL10.alGetError()) {
            case 0:
                return false;
            case 40961:
                this.errorMessage("Invalid name parameter: " + this.stage);
                return true;
            case 40962:
                this.errorMessage("Invalid parameter: " + this.stage);
                return true;
            case 40963:
                this.errorMessage("Invalid enumerated parameter value: " + this.stage);
                return true;
            case 40964:
                this.errorMessage("Illegal call: " + this.stage);
                return true;
            case 40965:
                this.errorMessage("Unable to allocate memory: " + this.stage);
                return true;
            default:
                this.errorMessage("An unrecognized error occurred: " + this.stage);
                return true;
        }
    }

    public static boolean alPitchSupported() {
        return alPitchSupported(false, false);
    }

    private static synchronized boolean alPitchSupported(boolean bl, boolean bl2) {
        if (bl) {
            alPitchSupported = bl2;
        }

        return alPitchSupported;
    }

    @Override
    public String getClassName() {
        return "LibraryLWJGL3";
    }

    @Environment(EnvType.CLIENT)
    public static class Exception extends SoundSystemException {
        public Exception(String string) {
            super(string);
        }

        public Exception(String string, int i) {
            super(string, i);
        }
    }
}

