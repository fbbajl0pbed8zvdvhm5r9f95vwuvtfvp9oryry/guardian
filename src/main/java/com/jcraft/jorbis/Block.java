package com.jcraft.jorbis;

import com.jcraft.jogg.Buffer;
import com.jcraft.jogg.Packet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Block {
    float[][] pcm = new float[0][];
    Buffer opb = new Buffer();
    int field_2492;
    int field_2491;
    int field_2493;
    int pcmend;
    int mode;
    int eofflag;
    long granulepos;
    long sequence;
    DspState field_2494;
    int glue_bits;
    int time_bits;
    int floor_bits;
    int res_bits;

    public Block(DspState var1) {
        this.field_2494 = var1;
        if (var1.analysisp != 0) {
            this.opb.writeinit();
        }
    }

    public void init(DspState var1) {
        this.field_2494 = var1;
    }

    public int clear() {
        if (this.field_2494 != null && this.field_2494.analysisp != 0) {
            this.opb.writeclear();
        }

        return 0;
    }

    public int synthesis(Packet var1) {
        Info var2 = this.field_2494.field_2501;
        this.opb.readinit(var1.packet_base, var1.packet, var1.bytes);
        if (this.opb.read(1) != 0) {
            return -1;
        }

        int var3 = this.opb.read(this.field_2494.modebits);
        if (var3 == -1) {
            return -1;
        }

        this.mode = var3;
        this.field_2491 = var2.mode_param[this.mode].blockflag;
        if (this.field_2491 != 0) {
            this.field_2492 = this.opb.read(1);
            this.field_2493 = this.opb.read(1);
            if (this.field_2493 == -1) {
                return -1;
            }
        } else {
            this.field_2492 = 0;
            this.field_2493 = 0;
        }

        this.granulepos = var1.granulepos;
        this.sequence = var1.packetno - 3L;
        this.eofflag = var1.e_o_s;
        this.pcmend = var2.blocksizes[this.field_2491];
        if (this.pcm.length < var2.channels) {
            this.pcm = new float[var2.channels][];
        }

        for (int var4 = 0; var4 < var2.channels; var4++) {
            if (this.pcm[var4] != null && this.pcm[var4].length >= this.pcmend) {
                for (int var5 = 0; var5 < this.pcmend; var5++) {
                    this.pcm[var4][var5] = 0.0F;
                }
            } else {
                this.pcm[var4] = new float[this.pcmend];
            }
        }

        int var6 = var2.map_type[var2.mode_param[this.mode].mapping];
        return FuncMapping.mapping_P[var6].inverse(this, this.field_2494.mode[this.mode]);
    }
}

