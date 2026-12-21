package pw.geckonerd.cursedrb.builtinclient.util;

import java.util.HashMap;
import java.util.Map;

import pw.geckonerd.cursedrb.builtinclient.ClientMain;

public class Chat {
    public static interface CmdHandler {
        boolean handle(String line);
    }
    public static Map<String, CmdHandler> chatHandlers = new HashMap<>();

    public static void printChat(String data) {
        ClientMain.mcInstance.ingameGUI.addChatMessage("[CursedRB] " + data);
    }
    public static void printChatUnbranded(String data) {
        ClientMain.mcInstance.ingameGUI.addChatMessage(data);
    }

    public static void registerCommand(String command, CmdHandler c) {
        chatHandlers.put(command, c);
    }
}
