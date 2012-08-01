package net.minecraft.network;

class RemoteConnection__52522387 extends Thread {
    RemoteConnection__52522387(RemoteConnection var1) {
        this.f_05565496 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000L);
            if (RemoteConnection.m_39452111(this.f_05565496)) {
                RemoteConnection.m_27421435(this.f_05565496).interrupt();
                this.f_05565496.disconnect("disconnect.closed");
            }
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }
}

