package crowbuild;

import crownest.Crowtools;
import crownest.JarConfig;
import crownest.JarResource;
import crownest.compilers.JavaCompiler;
import crownest.libs.LibraryManager;

import java.io.File;
import java.util.jar.Attributes.Name;

public class BuildLoader {
    public static void run() {
        LibraryManager lm = new LibraryManager();
        lm.addJarLibrary(new File("image/clients/client.jar"), false);
        lm.addJarLibrary(new File("image/libraries/org/lwjgl/lwjgl/lwjgl/2.9.4-nightly-20150209/lwjgl-2.9.4-nightly-20150209.jar"), false);
        lm.requestMaven().addDependency("org.javassist:javassist:3.30.2-GA", "compile")
            .addDependency("org.luaj:luaj-jse:3.0.1", "compile").commit();

        new JavaCompiler()
            .manifest(Crowtools.manifest()
                .put(new Name("Premain-Class"), "pw.geckonerd.cursedrb.qe.QEngineMain")
                .put(new Name("Can-Redefine-Classes"), "true")
                .put(new Name("Can-Retransform-Classes"), "true").build())
            .sourceDir("qengine")
            .addLibs(lm)
            .jar(new JarConfig("image/qengine.jar").addLibs(lm)
        
                .resource(new JarResource("mclogo.png", new File("qengine/mclogo.png")))
                .resource(new JarResource("ui/kz.png", new File("qengine/ui/kz.png")))
                .resource(new JarResource("ui/besh.png", new File("qengine/ui/besh.png")))
                .resource(new JarResource("ui/openjdk.png", new File("qengine/ui/openjdk.png"))))
            .build();
    }
}