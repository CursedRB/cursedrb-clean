package pw.geckonerd.cursedrb.launcher;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.stream.Collectors;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import pw.geckonerd.cursedrb.launcher.util.Config;
import pw.geckonerd.cursedrb.launcher.util.MiscUtil;
import pw.geckonerd.cursedrb.launcher.util.VirtTerminal;
import pw.geckonerd.cursedrb.launcher.util.net.RubetaNet;
import pw.geckonerd.cursedrb.launcher.util.net.NetTool.NetException;

public class LauncherMain {
    public static void main(String[] args) throws Exception {
        Config.load();

        if(Boolean.getBoolean("launcher.deobfuscateonly")) {
            deobfuscate();
            System.out.println("Ok");
            return;
        }
        if(Boolean.getBoolean("launcher.wrapped")) {
            launchReal();
            return;
        }
        SwingUtilities.invokeLater(() -> launchTerminal());
    }

    private static void launchReal() throws Exception {
        System.out.println("Authenticating...");
        Path authFile = MiscUtil.getWorkDir().resolve("auth.properties");
        Properties authProps = new Properties();

        if(authFile.toFile().exists()) {
            try(FileInputStream fis = new FileInputStream(authFile.toFile())) {
                authProps.load(fis);
            } catch(Exception e) { e.printStackTrace(); }
        }

        if(authProps.containsKey("token")) {
            System.out.println("Refreshing session...");

            nick = authProps.getProperty("nick");

            try {
                String refreshResult = RubetaNet.refresh(authProps.getProperty("nick"), authProps.getProperty("token"));
                if(refreshResult.toLowerCase().startsWith("err")) {
                    JOptionPane.showMessageDialog(null, "Сессия истекла! Опц.: " + refreshResult, "CursedRB", JOptionPane.ERROR_MESSAGE);
                } else {
                    token = refreshResult;
                }
            } catch(Exception e) {
                JOptionPane.showMessageDialog(null, "Не удалось обновить сессию! Опц.: " + e, "CursedRB", JOptionPane.ERROR_MESSAGE);
            }
        }

        try {
            if(token == null) {
                while(!loginPrompt()) {
                    JOptionPane.showMessageDialog(null, "Не удалось войти в аккаунт! Опц.: " + login_errmsg, "CursedRB", JOptionPane.ERROR_MESSAGE);
                }
                authProps.put("nick", LauncherMain.nick);
                authProps.put("token", LauncherMain.token);
                try(FileOutputStream fos = new FileOutputStream(authFile.toFile())) {
                    authProps.store(fos, "Auth data for CursedRB");
                }
            }
        } catch(NetException e) {
            e.printStackTrace();
            int resp = JOptionPane.showConfirmDialog(null, "Не получилось выполнить вход (" + e.getMessage() + "), продолжить без входа? (Только одиночная игра)", "CursedRB", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.NO_OPTION) {
                System.exit(0);
            }
            if(authProps.containsKey("nick")) {
                LauncherMain.nick = authProps.getProperty("nick");
            } else {
                LauncherMain.nick = "Player" + (new Random().nextInt(1000));
            }
            LauncherMain.token = "";
        }
        
        deobfuscate();

        Path workdirPath = MiscUtil.getWorkDir().resolve("workdir");
        Files.createDirectories(workdirPath);
        Files.createDirectories(workdirPath.resolve("cursedmods"));

        List<String> cp = new ArrayList<>();
        cp.addAll(collectClasspath(MiscUtil.getWorkDir().resolve("libraries/").toString()));

        MiscUtil.runCmd(Arrays.asList(
            MiscUtil.getJava(),
            "-javaagent:" + MiscUtil.getWorkDir().resolve("qengine.jar"),
            "-Dorg.lwjgl.librarypath=" + MiscUtil.getWorkDir().resolve(detectNatives()).toAbsolutePath(),
            "-Dfile.encoding=UTF-8",
            "-Dqe.mods=" + workdirPath.resolve("cursedmods"),
            "-Dqe.mappings=" + MiscUtil.getWorkDir().resolve("mappings.tiny"),
            "-Xmx" + Config.getProps().getProperty("memory", "1G"),
            "-cp", String.join(File.pathSeparator, cp) + File.pathSeparator + MiscUtil.getWorkDir().resolve("clients/client.jar"),
            "net.minecraft.client.Minecraft",
            "--username=" + nick,
            "--session=" + token,
            "--workdir=" + workdirPath
        ));
    }

    static String detectNatives() {
        String os    = System.getProperty("os.name").toLowerCase();
        String arch  = System.getProperty("os.arch").toLowerCase();
        if (os.contains("mac")) {
            return arch.contains("aarch64") || arch.contains("arm") ? "natives-mac-arm" : "natives-mac-x86-64";
        } else if (os.contains("win")) {
            return "natives-win-x86-64";
        } else {
            return "natives-linux-x86-64";
        }
    }

    static List<String> collectClasspath(String root) throws IOException {
        try (java.util.stream.Stream<Path> stream = Files.walk(Paths.get(root))) {
            return stream.filter(Files::isRegularFile).map(Path::toString).collect(Collectors.toList());
        }
    }

    public static void deobfuscate() throws IOException {
        Path base = MiscUtil.getWorkDir();
        System.out.println("Deobfuscating RuBeta client...");
        base.resolve("workdir/").toFile().mkdirs();
        base.resolve("clients/").toFile().mkdirs();
        base.resolve("clients/client.jar").toFile().delete();

        File servers = base.resolve("workdir/servers.dat").toFile();
        if (!servers.exists()) {
            Files.copy(base.resolve("servers.dat"), base.resolve("workdir/servers.dat"), StandardCopyOption.REPLACE_EXISTING);
        }

        MiscUtil.runCmd(Arrays.asList(
            MiscUtil.getJava(),
            "-jar", base.resolve("utils/tiny-remapper-0.13.0-fat.jar").toString(),
            base.resolve("clients/obfuscated.jar").toString(),
            base.resolve("clients/client.jar").toString(),
            base.resolve("mappings.tiny").toString(), "intermediary", "named"
        ));
    }

    public static boolean loginPrompt() throws Exception {
        String nick = JOptionPane.showInputDialog(null, "Введите ваш ник на RuBeta:", "CursedRB",JOptionPane.INFORMATION_MESSAGE);
        String password = JOptionPane.showInputDialog(null, "Введите ваш пароль:", "CursedRB",JOptionPane.INFORMATION_MESSAGE);

        String token = RubetaNet.login(nick.trim(), password.trim());
        if(token.toLowerCase().startsWith("err")) {
            login_errmsg = token;
            return false;
        }

        LauncherMain.nick = nick;
        LauncherMain.token = token;
        LauncherMain.login_errmsg = "";
        return true;
    }

    private static String login_errmsg;

    private static String nick;
    private static String token;

    private static void launchTerminal() {
        JFrame frame = new JFrame("CursedRB virtual terminal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(820, 480);

        VirtTerminal term = new VirtTerminal();

        JButton stopBtn = new JButton("Stop");
        JButton clrBtn  = new JButton("Clear");

        String cp = System.getProperty("java.class.path");
        try { term.run(Arrays.asList("java", "-Dlauncher.thisbase=" + Boolean.getBoolean("launcher.thisbase"), "-Dlauncher.wrapped=true", "-cp", cp, "pw.geckonerd.cursedrb.launcher.LauncherMain")); } catch (Exception e) { e.printStackTrace(); }

        stopBtn.addActionListener(e -> term.stop());
        clrBtn.addActionListener(e -> term.clear());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.setBackground(new Color(0x25, 0x25, 0x25));
        toolbar.add(stopBtn);
        toolbar.add(clrBtn);

        frame.setLayout(new BorderLayout());
        frame.add(toolbar,  BorderLayout.NORTH);
        frame.add(term,  BorderLayout.CENTER);
        frame.setVisible(true);
    } 
}
