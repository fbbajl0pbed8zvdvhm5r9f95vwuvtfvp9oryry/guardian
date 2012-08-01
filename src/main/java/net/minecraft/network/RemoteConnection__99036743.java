package net.minecraft.network;

class RemoteConnection__99036743 extends Thread {
    RemoteConnection__99036743(RemoteConnection var1, String var2) {
        super(var2);
        this.f_60832637 = var1;
    }

    @Override
    public void run() {
        RemoteConnection.READ_THREAD_COUNTER.getAndIncrement();

        try {
            while (RemoteConnection.m_39452111(this.f_60832637) && !RemoteConnection.m_25456175(this.f_60832637)) {
                while (RemoteConnection.m_62816318(this.f_60832637)) {
                }

                try {
                    sleep(2L);
                } catch (InterruptedException var5) {
                }
            }
        } finally {
            RemoteConnection.READ_THREAD_COUNTER.getAndDecrement();
        }
    }
}

