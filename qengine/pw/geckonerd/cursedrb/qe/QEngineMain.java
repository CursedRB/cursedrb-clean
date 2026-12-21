package pw.geckonerd.cursedrb.qe;

import java.io.File;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javassist.ByteArrayClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtConstructor;
import javassist.CtField;
import javassist.CtMethod;
import javassist.Modifier;
import javassist.expr.ExprEditor;
import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.ConstructorInjection;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.ExprEditorInjection;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

public class QEngineMain {
    private static Map<Integer, Class<?>> mixinMap = new HashMap<>();
    private static int lastMixinId = 0;
    public static int getNewMixinId() {
        lastMixinId += 1;
        return lastMixinId;
    }
    public static Class<?> getMixinById(int id) {
        return mixinMap.get(id);
    }
    public static int getMixinId(Class<?> mixin) {
        for(int id : mixinMap.keySet()) {
            Class<?> foundMixin = mixinMap.get(id);
            if(foundMixin.getName().equals(mixin.getName())) {
                return id;
            }
        }
        throw new RuntimeException("Mixin " + mixin + " is not registered");
    }
    public static void invokeMixin(int id, String name, RuntimeContext ctx) throws Exception {
        for(Method m : getMixinById(id).getMethods()) {
            if(m.getName().equals(name)) {
                m.invoke(null, new Object[]{ctx, ctx.instance});
                return;
            }
        }
        throw new Exception("Did not find a mixin");
    }
    public static final int VERSION = 1;
    private static URLClassLoader loader;
    private static class ModPair {
        File f;
        String mainClass;
        ModPair(File f, String mainClass) {
            this.f = f;
            this.mainClass = mainClass;
        }
    }
    public static void premain(String arg, Instrumentation inst) throws Exception {
        log("QEngine v" + VERSION + " 🏳️‍🌈🏳️‍⚧️ - dsc.gg/cursedrb");
        if(!Boolean.getBoolean("cursed.disableclient")) {
            log("Initializing builtin client...");
            ClientMain.init();
        } else {
            log("Builtin client disabled, skipping init!");
        }

        ClassFileTransformer transformer = new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                    ProtectionDomain domain, byte[] classfileBuffer) throws IllegalClassFormatException {
                if (className == null) return classfileBuffer;
                if (loader == QEngineMain.loader) return classfileBuffer;
                if (className.startsWith("java/") || className.startsWith("sun/") || className.startsWith("jdk/") || className.startsWith("com/apple/"))
                    return classfileBuffer;
                try {
                    String dotName = className.replace('/', '.');
                    ClassPool localPool = new ClassPool(true);
                    localPool.insertClassPath(new ByteArrayClassPath(dotName, classfileBuffer));
                    CtClass cc = localPool.get(dotName);

                    cc.setModifiers(Modifier.setPublic(cc.getModifiers()));
                    for (CtField f : cc.getDeclaredFields())
                        f.setModifiers(Modifier.setPublic(f.getModifiers()));
                    for (CtMethod m : cc.getDeclaredMethods())
                        m.setModifiers(Modifier.setPublic(m.getModifiers()));
                    for (CtConstructor c : cc.getDeclaredConstructors())
                        c.setModifiers(Modifier.setPublic(c.getModifiers()));

                    Map<String, List<Object>> localTransformers = transformers.get(dotName);
                    if (localTransformers != null) {
                        for (String method : localTransformers.keySet()) {
                            if(method.startsWith("<init>")) {
                                CtConstructor ctor = cc.getConstructor("(" + method.split("\\(")[1]);
                                for (Object qt : localTransformers.get(method)) {
                                    ((QCtorTransformer)qt).instrument(cc, localPool, ctor);
                                }
                                continue;
                            }
                            CtMethod m = cc.getMethod(method.split("\\(")[0], "(" + method.split("\\(")[1]);
                            for (Object qt : localTransformers.get(method)) {
                                ((QTransformer)qt).instrument(cc, localPool, m);
                            }
                        }
                    }

                    return cc.toBytecode();
                } catch (Exception e) {
                    System.err.println("[transform] failed on " + className + ": " + e);
                    e.printStackTrace();
                    return classfileBuffer;
                }
            }
        };
        inst.addTransformer(transformer, true);

        log("Loading mods...");
        File modsFile = new File(System.getProperty("qe.mods"));
        File[] modJars = modsFile.listFiles((dir, name) -> name.endsWith(".jar"));
        List<ModPair> modPairs = new ArrayList<>();
        for (int i = 0; i < modJars.length; i++) {
            File modJar = modJars[i];
            log("[" + (i + 1) + "/" + modJars.length + "] Loading " + modJar.getName());
            try (JarFile jar = new JarFile(modJar)) {
                Manifest manifest = jar.getManifest();
                Attributes attrs = manifest.getMainAttributes();

                // specific attribute
                String mainClass = attrs.getValue("QEngine-Mod-Main");
                modPairs.add(new ModPair(modJar, mainClass));
            }
        }
        loader = new URLClassLoader(modPairs.stream().map(x -> {
            try {
                return x.f.toURI().toURL();
            } catch (MalformedURLException e) {
                e.printStackTrace();
                System.exit(1);
                return null;
            }
        }).toArray(URL[]::new), ClassLoader.getSystemClassLoader());
        modPairs.forEach(x -> {
            Class<?> c;
            try {
                c = loader.loadClass(x.mainClass);
                c.getDeclaredMethod("onEarlyStart", new Class<?>[]{}).invoke(null, new Object[]{});
            } catch (ClassNotFoundException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
                e.printStackTrace();
                System.exit(1);
            }
        });

        log("Preparing injections...");

        mixins.forEach(mixin -> {
            try{
                GMixin x = mixin.getAnnotation(GMixin.class);
                int mixinId = getNewMixinId();

                mixinMap.put(mixinId, mixin);

                for(Field f : mixin.getFields()) {
                    ExprEditorInjection injection = f.getAnnotation(ExprEditorInjection.class);
                    if(injection == null) continue;
                    ExprEditor editor = (ExprEditor) f.get(null);

                    addTransformer(x.of(), injection.descriptor(), (cls, pool2, method) -> {
                        pool2.importPackage("pw.geckonerd.cursedrb.qe");
                        pool2.importPackage("pw.geckonerd.cursedrb.qe.gmixins");
                        method.instrument(editor);
                    });
                }
                
                for(Method m : mixin.getMethods()) {
                    MethodInjection injection = m.getAnnotation(MethodInjection.class);
                    ConstructorInjection ctorInjection = m.getAnnotation(ConstructorInjection.class);
                    if(injection != null) {
                        addTransformer(x.of(), injection.descriptor(), (cls, pool2, method) -> {
                            pool2.importPackage("pw.geckonerd.cursedrb.qe");
                            pool2.importPackage("pw.geckonerd.cursedrb.qe.gmixins");
                            String injectString = 
                            "{" +
                            "RuntimeContext ctx = new RuntimeContext(" + (Modifier.isStatic(method.getModifiers()) ? "null" : "$0") + ", $args);" +
                            "QEngineMain.invokeMixin(" + mixinId + ", \"" + m.getName() + "\", ctx);" +
                            "if(ctx.earlyReturn) {" +
                            "  return ($r)ctx.earlyReturnObject;" +
                            "}" + 
                            "}";
                            
                            if(injection.at() == InjectSpot.Before) {
                                method.insertBefore(injectString);
                            } else if (injection.at() == InjectSpot.After) {
                                method.insertAfter(injectString);
                            } else if (injection.at() == InjectSpot.Manual) {
                                // mixin just needs to be registered, injection will be done by expr editor or smth
                            } else {
                                throw new Exception("unknown injection spot " + injection.at());
                            }
                        });
                    }
                    if(ctorInjection != null) {
                        addCtorTransformer(x.of(), "<init>" + ctorInjection.descriptor(), (cls, pool2, ctor) -> {
                            pool2.importPackage("pw.geckonerd.cursedrb.qe");
                            pool2.importPackage("pw.geckonerd.cursedrb.qe.gmixins");
                            String injectString = 
                            "{" +
                            "RuntimeContext ctx = new RuntimeContext($0, $args);" +
                            "QEngineMain.invokeMixin(" + mixinId + ", \"" + m.getName() + "\", ctx);" +
                            "if(ctx.earlyReturn) {" +
                            "  return;" +
                            "}" + 
                            "}";
                            
                            if(ctorInjection.at() == InjectSpot.Before) {
                                ctor.insertBefore(injectString);
                            } else if (ctorInjection.at() == InjectSpot.After) {
                                ctor.insertAfter(injectString);
                            } else if (ctorInjection.at() == InjectSpot.Manual) {
                                // mixin just needs to be registered, injection will be done by expr editor or smth
                            } else {
                                throw new Exception("unknown injection spot " + ctorInjection.at());
                            }
                        });
                    }
                }
            } catch(Exception e) {e.printStackTrace();}
        });

        // Retransform any classes that were loaded before transformers were registered
        // (e.g. game classes pulled in early by mixin bytecode verification)
        for (Class<?> loaded : inst.getAllLoadedClasses()) {
            if (loaded.getName() == null) continue;
            if (transformers.containsKey(loaded.getName())) {
                try {
                    inst.retransformClasses(loaded);
                } catch (Exception e) {
                    System.err.println("[retransform] failed on " + loaded.getName() + ": " + e);
                }
            }
        }

        List<String> missing = new ArrayList<>();
        for (String cls : transformers.keySet()) {
            String resourcePath = cls.replace('.', '/') + ".class";
            if (ClassLoader.getSystemResource(resourcePath) == null) {
                missing.add(cls);
            }
        }
        if (!missing.isEmpty()) {
            for (String cls : missing) {
                System.err.println("[CursedRB QEngine] ERROR: Mixin target class not found on classpath: " + cls);
            }
            throw new RuntimeException("QEngine: " + missing.size() + " mixin target class(es) not found. See above for details.");
        }

        log("Done! Have fun~");
    }

    public static void log(String... text) {
        System.out.println("[CursedRB QEngine] " + Stream.of(text).collect(Collectors.joining(" ")));
    }

    private static Map<String, Map<String, List<Object>>> transformers = new HashMap<>();
    public static void addTransformer(String ontoClass, String ontoMethod, QTransformer qt) {
        transformers.computeIfAbsent(ontoClass, n -> new HashMap<>()).computeIfAbsent(ontoMethod, n -> new ArrayList<>()).add(qt);
    }
    public static void addCtorTransformer(String ontoClass, String ontoMethod, QCtorTransformer qt) {
        transformers.computeIfAbsent(ontoClass, n -> new HashMap<>()).computeIfAbsent(ontoMethod, n -> new ArrayList<>()).add(qt);
    }

    private static List<Class<?>> mixins = new ArrayList<>();
    public static void addMixin(Class<?> mixinClass) {
        mixins.add(mixinClass);
    }
}
