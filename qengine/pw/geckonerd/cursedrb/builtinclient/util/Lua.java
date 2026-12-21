package pw.geckonerd.cursedrb.builtinclient.util;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Optional;

import org.luaj.vm2.Globals;
import org.luaj.vm2.lib.jse.JsePlatform;

public class Lua {
    public static Globals globals;
    static {
        globals = JsePlatform.standardGlobals();
        globals.STDOUT = new PrintStream(new OutputStream() {
            private final StringBuilder line = new StringBuilder();

            @Override
            public void write(int b) {
                char c = (char) b;
                if (c == '\n') {
                    System.out.println("[lua] " + line);
                    Chat.printChatUnbranded("[lua] " + line);
                    line.setLength(0);
                } else {
                    line.append(c);
                }
            }
        }, true);
    }

    public static enum LuaResult {
        OK, ERR;
    }

    public static Pair<LuaResult, Optional<Exception>> doLua(String lua) {
        try {
            globals.load(lua).call();
            return new Pair<>(LuaResult.OK, Optional.empty());
        } catch(Exception e) {
            return new Pair<>(LuaResult.ERR, Optional.of(e));
        }
    }
}
