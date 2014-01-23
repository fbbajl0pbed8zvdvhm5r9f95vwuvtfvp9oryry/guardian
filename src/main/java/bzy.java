import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

@Environment(EnvType.CLIENT)
public class bzy implements IStatCallbacks, IStreamCallbacks {
    protected final boolean a = true;
    protected caa b = null;
    protected Stream c = null;
    protected IngestList d = null;
    protected cab e = cab.a;
    protected long f = 8000L;
    protected long g = 1000L;
    protected long h = 0L;
    protected RTMPState i = RTMPState.Invalid;
    protected VideoParams j = null;
    protected AudioParams k = null;
    protected long l = 0L;
    protected List m = null;
    protected boolean n = false;
    protected IStreamCallbacks o = null;
    protected IStatCallbacks p = null;
    protected IngestServer q = null;
    protected boolean r = false;
    protected boolean s = false;
    protected int t = -1;
    protected int u = 0;
    protected long v = 0L;
    protected float w = 0.0F;
    protected float x = 0.0F;
    protected boolean y = false;

    public void a(caa var1) {
        this.b = var1;
    }

    public IngestServer c() {
        return this.q;
    }

    public boolean e() {
        return this.e == cab.f || this.e == cab.g || this.e == cab.h;
    }

    public float h() {
        return this.x;
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
    }

    @Override
    public void bufferUnlockCallback(long var1) {
    }

    @Override
    public void startCallback(ErrorCode var1) {
        this.y = false;
        if (ErrorCode.succeeded(var1)) {
            this.a(cab.c);
            this.l = System.currentTimeMillis();
        } else {
            this.n = false;
            this.a(cab.e);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        this.y = false;
        this.a(cab.e);
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
    }

    @Override
    public void statCallback(StatType var1, long var2) {
        switch (var1) {
            case TTV_ST_RTMPSTATE:
                this.i = RTMPState.lookupValue((int)var2);
                break;
            case TTV_ST_RTMPDATASENT:
                this.h = var2;
        }
    }

    public bzy(Stream var1, IngestList var2) {
        this.c = var1;
        this.d = var2;
    }

    @Override
    protected void finalize() {
        if (this.q != null) {
            this.b(this.q);
        }

        this.o();
        super.finalize();
    }

    public void i() {
        if (this.e == cab.a) {
            this.t = 0;
            this.r = false;
            this.s = false;
            this.p = this.c.getStatCallbacks();
            this.c.setStatCallbacks(this);
            this.o = this.c.getStreamCallbacks();
            this.c.setStreamCallbacks(this);
            this.j = new VideoParams();
            this.j.targetFps = 60;
            this.j.maxKbps = 3500;
            this.j.outputWidth = 1280;
            this.j.outputHeight = 720;
            this.j.pixelFormat = PixelFormat.TTV_PF_BGRA;
            this.j.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
            this.j.disableAdaptiveBitrate = true;
            this.j.verticalFlip = false;
            this.c.getDefaultParams(this.j);
            this.k = new AudioParams();
            this.k.audioEnabled = false;
            this.m = Lists.newArrayList();
            byte var1 = 3;

            for (int var2 = 0; var2 < var1; var2++) {
                FrameBuffer var3 = this.c.allocateFrameBuffer(this.j.outputWidth * this.j.outputHeight * 4);
                if (!var3.getIsValid()) {
                    this.o();
                    this.a(cab.h);
                    return;
                }

                this.m.add(var3);
                this.c.randomizeFrameBuffer(var3);
            }

            this.a(cab.b);
            this.l = System.currentTimeMillis();
        }
    }

    public void j() {
        if (!this.e() && this.e != cab.a) {
            if (!this.y) {
                if (this.r) {
                    this.a(cab.g);
                }

                switch (this.e) {
                    case b:
                    case e:
                        if (this.q != null) {
                            if (!this.s && this.n) {
                                this.b(this.q);
                            } else {
                                this.q.bitrateKbps = 0.0F;
                                this.l = 0L;
                                this.y = false;
                            }

                            this.q = null;
                        } else if (!this.y && this.m() >= this.g) {
                            this.l = 0L;
                            this.s = false;
                            this.n = true;
                            if (this.e != cab.b) {
                                this.t++;
                            }

                            if (this.t < this.d.getServers().length) {
                                this.q = this.d.getServers()[this.t];
                                this.a(this.q);
                            } else {
                                this.a(cab.f);
                            }
                        }
                        break;
                    case c:
                    case d:
                        this.c(this.q);
                }

                this.n();
                if (this.e == cab.g || this.e == cab.f) {
                    if (this.q != null) {
                        if (this.e == cab.g) {
                            this.q.bitrateKbps = 0.0F;
                        }

                        this.b(this.q);
                        this.q = null;
                    }

                    if (this.m != null) {
                        this.o();
                    }
                }
            }
        }
    }

    public void l() {
        if (!this.e()) {
            this.r = true;
        }
    }

    protected boolean a(IngestServer var1) {
        this.n = true;
        this.h = 0L;
        this.i = RTMPState.Idle;
        this.q = var1;
        this.a(cab.c);
        this.y = true;
        ErrorCode var2 = this.c.start(this.j, this.k, var1, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(var2)) {
            this.n = false;
            this.a(cab.e);
            return false;
        } else {
            this.v = this.h;
            var1.bitrateKbps = 0.0F;
            this.u = 0;
            return true;
        }
    }

    protected void b(IngestServer var1) {
        this.y = true;
        this.c.stop(true);
        this.c.pollStats();
    }

    protected long m() {
        return System.currentTimeMillis() - this.l;
    }

    protected void n() {
        float var1 = (float)this.m();
        switch (this.e) {
            case b:
            case c:
            case a:
            case f:
            case g:
            case h:
                this.x = 0.0F;
                break;
            case e:
                this.x = 1.0F;
                break;
            case d:
            default:
                this.x = var1 / (float)this.f;
        }

        switch (this.e) {
            case f:
            case g:
            case h:
                this.w = 1.0F;
                break;
            default:
                this.w = (float)this.t / this.d.getServers().length;
                this.w = this.w + this.x / this.d.getServers().length;
        }
    }

    protected boolean c(IngestServer var1) {
        if (this.s || this.m() >= this.f) {
            this.a(cab.e);
            return true;
        }

        if (this.y) {
            return true;
        }

        ErrorCode var2 = this.c.submitVideoFrame((FrameBuffer)this.m.get(this.u));
        if (ErrorCode.failed(var2)) {
            this.n = false;
            this.a(cab.e);
            return false;
        }

        this.u = (this.u + 1) % this.m.size();
        this.c.pollStats();
        if (this.i == RTMPState.SendVideo) {
            this.a(cab.d);
            long var3 = this.m();
            if (var3 > 0L && this.h > this.v) {
                var1.bitrateKbps = (float)(this.h * 8L) / (float)this.m();
                this.v = this.h;
            }
        }

        return true;
    }

    protected void o() {
        this.q = null;
        if (this.m != null) {
            for (int var1 = 0; var1 < this.m.size(); var1++) {
                ((FrameBuffer)this.m.get(var1)).free();
            }

            this.m = null;
        }

        if (this.c.getStatCallbacks() == this) {
            this.c.setStatCallbacks(this.p);
            this.p = null;
        }

        if (this.c.getStreamCallbacks() == this) {
            this.c.setStreamCallbacks(this.o);
            this.o = null;
        }
    }

    protected void a(cab var1) {
        if (var1 != this.e) {
            this.e = var1;
            if (this.b != null) {
                this.b.a(this, var1);
            }
        }
    }

    public int p() {
        return this.t;
    }
}

