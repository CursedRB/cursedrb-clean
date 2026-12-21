package crowbuild;

import crownest.Crowtools;
import crownest.JarConfig;
import crownest.compilers.JavaCompiler;
import crownest.libs.LibraryManager;

public class BuildBootstrap {
    public static void run() {
        LibraryManager lm = new LibraryManager();
        
        new JavaCompiler()
            .manifest(Crowtools.manifest().mainClass("pw.geckonerd.cursedrb.bootstrap.BootstrapMain").build())
            .sourceDir("bootstrap")
            .addLibs(lm)
            .jar(new JarConfig("out/bootstrap.jar").addLibs(lm))
            .build();
    }
}