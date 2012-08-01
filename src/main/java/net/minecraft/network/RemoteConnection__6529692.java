package net.minecraft.network;

class RemoteConnection__6529692 extends Thread {
    RemoteConnection__6529692(RemoteConnection var1) {
        this.f_4143208 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(5000L);
            if (RemoteConnection.m_4937628(this.f_4143208).isAlive()) {
                try {
                    RemoteConnection.m_4937628(this.f_4143208).stop();
                } catch (Throwable var3) {
                }
            }

            if (RemoteConnection.m_7279388(this.f_4143208).isAlive()) {
                try {
                    RemoteConnection.m_7279388(this.f_4143208).stop();
                } catch (Throwable var2) {
                }
            }
        } catch (InterruptedException var4) {
            var4.printStackTrace();
        }
    }
}

