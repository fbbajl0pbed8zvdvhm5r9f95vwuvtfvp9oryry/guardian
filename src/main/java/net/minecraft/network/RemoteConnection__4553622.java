package net.minecraft.network;

import java.io.IOException;

class RemoteConnection__4553622 extends Thread {
    RemoteConnection__4553622(RemoteConnection var1, String var2) {
        super(var2);
        this.f_8479895 = var1;
    }

    @Override
    public void run() {
        RemoteConnection.WRITE_THREAD_COUNTER.getAndIncrement();

        try {
            while (RemoteConnection.m_8667511(this.f_8479895)) {
                boolean var1 = false;

                while (RemoteConnection.m_1593844(this.f_8479895)) {
                    var1 = true;
                }

                try {
                    if (var1 && RemoteConnection.m_2359466(this.f_8479895) != null) {
                        RemoteConnection.m_2359466(this.f_8479895).flush();
                    }
                } catch (IOException var8) {
                    if (!RemoteConnection.m_4065497(this.f_8479895)) {
                        RemoteConnection.m_5363504(this.f_8479895, var8);
                    }

                    RemoteConnection.m_6346155().error("Couldn't send packet", var8);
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

