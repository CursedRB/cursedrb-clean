package crowbuild;

import java.nio.file.Paths;

import crownest.Crowtools;

public class BuildImage {
    public static void run() throws Exception {
        Crowtools.run("git", "archive", "--format=zip", "HEAD:image/", "-o", "crbimage.zip").waitFor();
        // Update launcher.jar and qengine.jar from working tree (git archive uses committed state)
        new ProcessBuilder("zip", "-u",
                Paths.get("crbimage.zip").toAbsolutePath().toString(),
                "launcher.jar", "qengine.jar")
            .directory(Paths.get("image").toAbsolutePath().toFile())
            .inheritIO().start().waitFor();
    }
}
