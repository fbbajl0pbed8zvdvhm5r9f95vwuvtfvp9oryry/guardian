package paulscode.sound.libraries;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.LinkedList;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;
import paulscode.sound.Channel;

@Environment(EnvType.CLIENT)
public class ChannelLWJGL3OpenAL extends Channel {
    public IntBuffer ALSource;
    public int ALFormat;
    public int sampleRate;
    public float millisPreviouslyPlayed;

    public ChannelLWJGL3OpenAL(int i, IntBuffer intBuffer) {
        super(i);
        this.libraryType = LibraryLWJGL3.class;
        this.ALSource = intBuffer;
    }

    @Override
    public void cleanup() {
        if (this.ALSource != null) {
            try {
                AL10.alSourceStop(this.ALSource.get(0));
                AL10.alGetError();
            } catch (Exception var3) {
            }

            try {
                AL10.alDeleteSources(this.ALSource);
                AL10.alGetError();
            } catch (Exception var2) {
            }

            ((Buffer)this.ALSource).clear();
        }

        this.ALSource = null;
        super.cleanup();
    }

    public boolean attachBuffer(IntBuffer intBuffer) {
        if (this.errorCheck(this.channelType != 0, "Sound buffers may only be attached to normal sources.")) {
            return false;
        }

        AL10.alSourcei(this.ALSource.get(0), 4105, intBuffer.get(0));
        if (this.attachedSource != null && this.attachedSource.soundBuffer != null && this.attachedSource.soundBuffer.audioFormat != null) {
            this.setAudioFormat(this.attachedSource.soundBuffer.audioFormat);
        }

        return this.checkALError();
    }

    @Override
    public void setAudioFormat(AudioFormat audioFormat) {
        int i;
        if (audioFormat.getChannels() == 1) {
            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4352;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'setAudioFormat'");
                    return;
                }

                i = 4353;
            }
        } else {
            if (audioFormat.getChannels() != 2) {
                this.errorMessage("Audio data neither mono nor stereo in method 'setAudioFormat'");
                return;
            }

            if (audioFormat.getSampleSizeInBits() == 8) {
                i = 4354;
            } else {
                if (audioFormat.getSampleSizeInBits() != 16) {
                    this.errorMessage("Illegal sample size in method 'setAudioFormat'");
                    return;
                }

                i = 4355;
            }
        }

        this.ALFormat = i;
        this.sampleRate = (int)audioFormat.getSampleRate();
    }

    public void setFormat(int i, int j) {
        this.ALFormat = i;
        this.sampleRate = j;
    }

    @Override
    public boolean preLoadBuffers(LinkedList<byte[]> linkedList) {
        if (this.errorCheck(this.channelType != 1, "Buffers may only be queued for streaming sources.")) {
            return false;
        }

        if (this.errorCheck(linkedList == null, "Buffer List null in method 'preLoadBuffers'")) {
            return false;
        }

        boolean bl = this.playing();
        if (bl) {
            AL10.alSourceStop(this.ALSource.get(0));
            this.checkALError();
        }

        int i = AL10.alGetSourcei(this.ALSource.get(0), 4118);
        if (i > 0) {
            IntBuffer intBuffer = BufferUtils.createIntBuffer(i);
            AL10.alGenBuffers(intBuffer);
            if (this.errorCheck(this.checkALError(), "Error clearing stream buffers in method 'preLoadBuffers'")) {
                return false;
            }

            AL10.alSourceUnqueueBuffers(this.ALSource.get(0), intBuffer);
            if (this.errorCheck(this.checkALError(), "Error unqueuing stream buffers in method 'preLoadBuffers'")) {
                return false;
            }
        }

        if (bl) {
            AL10.alSourcePlay(this.ALSource.get(0));
            this.checkALError();
        }

        IntBuffer intBuffer2 = BufferUtils.createIntBuffer(linkedList.size());
        AL10.alGenBuffers(intBuffer2);
        if (this.errorCheck(this.checkALError(), "Error generating stream buffers in method 'preLoadBuffers'")) {
            return false;
        }

        for (int j = 0; j < linkedList.size(); j++) {
            ByteBuffer byteBuffer = (ByteBuffer)((Buffer)BufferUtils.createByteBuffer(linkedList.get(j).length).put(linkedList.get(j))).flip();

            try {
                AL10.alBufferData(intBuffer2.get(j), this.ALFormat, byteBuffer, this.sampleRate);
            } catch (Exception exception) {
                this.errorMessage("Error creating buffers in method 'preLoadBuffers'");
                this.printStackTrace(exception);
                return false;
            }

            if (this.errorCheck(this.checkALError(), "Error creating buffers in method 'preLoadBuffers'")) {
                return false;
            }
        }

        try {
            AL10.alSourceQueueBuffers(this.ALSource.get(0), intBuffer2);
        } catch (Exception exception2) {
            this.errorMessage("Error queuing buffers in method 'preLoadBuffers'");
            this.printStackTrace(exception2);
            return false;
        }

        if (this.errorCheck(this.checkALError(), "Error queuing buffers in method 'preLoadBuffers'")) {
            return false;
        }

        AL10.alSourcePlay(this.ALSource.get(0));
        return !this.errorCheck(this.checkALError(), "Error playing source in method 'preLoadBuffers'");
    }

    @Override
    public boolean queueBuffer(byte[] bs) {
        if (this.errorCheck(this.channelType != 1, "Buffers may only be queued for streaming sources.")) {
            return false;
        }

        ByteBuffer byteBuffer = (ByteBuffer)((Buffer)BufferUtils.createByteBuffer(bs.length).put(bs)).flip();
        IntBuffer intBuffer = BufferUtils.createIntBuffer(1);
        AL10.alSourceUnqueueBuffers(this.ALSource.get(0), intBuffer);
        if (this.checkALError()) {
            return false;
        }

        if (AL10.alIsBuffer(intBuffer.get(0))) {
            this.millisPreviouslyPlayed = this.millisPreviouslyPlayed + this.millisInBuffer(intBuffer.get(0));
        }

        this.checkALError();
        AL10.alBufferData(intBuffer.get(0), this.ALFormat, byteBuffer, this.sampleRate);
        if (this.checkALError()) {
            return false;
        }

        AL10.alSourceQueueBuffers(this.ALSource.get(0), intBuffer);
        return !this.checkALError();
    }

    @Override
    public int feedRawAudioData(byte[] bs) {
        if (this.errorCheck(this.channelType != 1, "Raw audio data can only be fed to streaming sources.")) {
            return -1;
        }

        ByteBuffer byteBuffer = (ByteBuffer)((Buffer)BufferUtils.createByteBuffer(bs.length).put(bs)).flip();
        int i = AL10.alGetSourcei(this.ALSource.get(0), 4118);
        IntBuffer intBuffer;
        if (i > 0) {
            intBuffer = BufferUtils.createIntBuffer(i);
            AL10.alGenBuffers(intBuffer);
            if (this.errorCheck(this.checkALError(), "Error clearing stream buffers in method 'feedRawAudioData'")) {
                return -1;
            }

            AL10.alSourceUnqueueBuffers(this.ALSource.get(0), intBuffer);
            if (this.errorCheck(this.checkALError(), "Error unqueuing stream buffers in method 'feedRawAudioData'")) {
                return -1;
            }

            if (AL10.alIsBuffer(intBuffer.get(0))) {
                this.millisPreviouslyPlayed = this.millisPreviouslyPlayed + this.millisInBuffer(intBuffer.get(0));
            }

            this.checkALError();
        } else {
            intBuffer = BufferUtils.createIntBuffer(1);
            AL10.alGenBuffers(intBuffer);
            if (this.errorCheck(this.checkALError(), "Error generating stream buffers in method 'preLoadBuffers'")) {
                return -1;
            }
        }

        AL10.alBufferData(intBuffer.get(0), this.ALFormat, byteBuffer, this.sampleRate);
        if (this.checkALError()) {
            return -1;
        }

        AL10.alSourceQueueBuffers(this.ALSource.get(0), intBuffer);
        if (this.checkALError()) {
            return -1;
        }

        if (this.attachedSource != null && this.attachedSource.channel == this && this.attachedSource.active() && !this.playing()) {
            AL10.alSourcePlay(this.ALSource.get(0));
            this.checkALError();
        }

        return i;
    }

    public float millisInBuffer(int i) {
        return 1000 * AL10.alGetBufferi(i, 8196) / AL10.alGetBufferi(i, 8195) / (AL10.alGetBufferi(i, 8194) / 8.0F) / this.sampleRate;
    }

    @Override
    public float millisecondsPlayed() {
        float f = AL10.alGetSourcei(this.ALSource.get(0), 4134);
        float g = 1.0F;
        switch (this.ALFormat) {
            case 4352:
                g = 1.0F;
                break;
            case 4353:
                g = 2.0F;
                break;
            case 4354:
                g = 2.0F;
                break;
            case 4355:
                g = 4.0F;
        }

        f = f / g / this.sampleRate * 1000.0F;
        if (this.channelType == 1) {
            f += this.millisPreviouslyPlayed;
        }

        return f;
    }

    @Override
    public int buffersProcessed() {
        if (this.channelType != 1) {
            return 0;
        }

        int i = AL10.alGetSourcei(this.ALSource.get(0), 4118);
        return this.checkALError() ? 0 : i;
    }

    @Override
    public void flush() {
        if (this.channelType == 1) {
            int i = AL10.alGetSourcei(this.ALSource.get(0), 4117);
            if (!this.checkALError()) {
                IntBuffer intBuffer = BufferUtils.createIntBuffer(1);

                while (i > 0) {
                    try {
                        AL10.alSourceUnqueueBuffers(this.ALSource.get(0), intBuffer);
                    } catch (Exception exception) {
                        return;
                    }

                    if (this.checkALError()) {
                        return;
                    }

                    i--;
                }

                this.millisPreviouslyPlayed = 0.0F;
            }
        }
    }

    @Override
    public void close() {
        try {
            AL10.alSourceStop(this.ALSource.get(0));
            AL10.alGetError();
        } catch (Exception var2) {
        }

        if (this.channelType == 1) {
            this.flush();
        }
    }

    @Override
    public void play() {
        AL10.alSourcePlay(this.ALSource.get(0));
        this.checkALError();
    }

    @Override
    public void pause() {
        AL10.alSourcePause(this.ALSource.get(0));
        this.checkALError();
    }

    @Override
    public void stop() {
        AL10.alSourceStop(this.ALSource.get(0));
        if (!this.checkALError()) {
            this.millisPreviouslyPlayed = 0.0F;
        }
    }

    @Override
    public void rewind() {
        if (this.channelType != 1) {
            AL10.alSourceRewind(this.ALSource.get(0));
            if (!this.checkALError()) {
                this.millisPreviouslyPlayed = 0.0F;
            }
        }
    }

    @Override
    public boolean playing() {
        int i = AL10.alGetSourcei(this.ALSource.get(0), 4112);
        return this.checkALError() ? false : i == 4114;
    }

    private boolean checkALError() {
        switch (AL10.alGetError()) {
            case 0:
                return false;
            case 40961:
                this.errorMessage("Invalid name parameter.");
                return true;
            case 40962:
                this.errorMessage("Invalid parameter.");
                return true;
            case 40963:
                this.errorMessage("Invalid enumerated parameter value.");
                return true;
            case 40964:
                this.errorMessage("Illegal call.");
                return true;
            case 40965:
                this.errorMessage("Unable to allocate memory.");
                return true;
            default:
                this.errorMessage("An unrecognized error occurred.");
                return true;
        }
    }
}

