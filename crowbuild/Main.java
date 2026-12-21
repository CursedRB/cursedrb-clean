package crowbuild;

import crownest.Crownest;

public class Main {
    public static void run() throws Exception {
        Crownest.runTask("BuildBootstrap");
        Crownest.runTask("BuildLauncher");
        Crownest.runTask("BuildLoader");
        Crownest.runTask("BuildImage");
    }
}