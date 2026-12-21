package crowbuild;

import crownest.Crowtools;
import crownest.JarConfig;
import crownest.compilers.JavaCompiler;
import crownest.libs.LibraryManager;

public class BuildLauncher {
    public static void run() {
        LibraryManager lm = new LibraryManager();
        
        new JavaCompiler()
            .manifest(Crowtools.manifest().mainClass("pw.geckonerd.cursedrb.launcher.LauncherMain").build())
            .sourceDir("launcher")
            .addLibs(lm)
            .jar(new JarConfig("image/launcher.jar").addLibs(lm))
            .build();
    }
}