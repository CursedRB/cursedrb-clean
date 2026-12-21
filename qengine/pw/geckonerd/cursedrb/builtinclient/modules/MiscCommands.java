package pw.geckonerd.cursedrb.builtinclient.modules;

import java.util.Optional;

import pw.geckonerd.cursedrb.builtinclient.util.Chat;
import pw.geckonerd.cursedrb.builtinclient.util.Lua;
import pw.geckonerd.cursedrb.builtinclient.util.Pair;
import pw.geckonerd.cursedrb.builtinclient.util.Lua.LuaResult;

public class MiscCommands {
    public static void init() {
        Chat.registerCommand("lua", x -> {
            Pair<LuaResult, Optional<Exception>> res = Lua.doLua(x);
            if(res.getFirst() == LuaResult.ERR) {
                Chat.printChatUnbranded("[lua] ERROR: " + res.getLast().get().getMessage());
            }
            return true;
        });
    }
}
