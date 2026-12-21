package pw.geckonerd.cursedrb.launcher.util;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class Config {
    private static Properties props = new Properties();
    public static final String CONFIG_NAME = "config.properties";

    public static Properties getProps() {
        return props;
    }

    public static void load() {
        load(MiscUtil.getWorkDir().resolve(CONFIG_NAME).toString());
    }
    public static void load(String path) {
        try(FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
        } catch (Exception e) {
            // silent fail? idk
        }
    }

    public static void save() {
        save(MiscUtil.getWorkDir().resolve(CONFIG_NAME).toString());
    }
    public static void save(String path) {
        try(FileOutputStream fis = new FileOutputStream(path)) {
            props.store(fis, "CursedRB renewed launcher");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
