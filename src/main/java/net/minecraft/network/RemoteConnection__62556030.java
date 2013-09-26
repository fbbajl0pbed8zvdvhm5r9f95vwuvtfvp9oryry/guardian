package net.minecraft.network;

import java.io.IOException;

class RemoteConnection__62556030 extends Thread {
    RemoteConnection__62556030(RemoteConnection var1, String var2) {
        super(var2);
        this.f_07639014 = var1;
    }

    @Override
    public void run() {
        RemoteConnection.WRITE_THREAD_COUNTER.getAndIncrement();

        try {
            while (RemoteConnection.m_39452111(this.f_07639014)) {
                boolean var1 = false;

                while (RemoteConnection.m_58966385(this.f_07639014)) {
                    var1 = true;
                }

                try {
                    if (var1 && RemoteConnection.m_12717116(this.f_07639014) != null) {
                        RemoteConnection.m_12717116(this.f_07639014).flush();
                    }
                } catch (IOException var8) {
                    if (!RemoteConnection.m_84265978(this.f_07639014)) {
                        RemoteConnection.m_94747949(this.f_07639014, var8);
                    }

                    RemoteConnection.m_46837834().error("Couldn't send packet", var8);
                }

                try {
                    sleep(2L);
                } catch (InterruptedException var7) {
                }
            }
        } finally {
            RemoteConnection.WRITE_THREAD_COUNTER.getAndDecrement();
        }
    }
}

