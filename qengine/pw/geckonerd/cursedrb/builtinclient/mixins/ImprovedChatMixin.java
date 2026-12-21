package pw.geckonerd.cursedrb.builtinclient.mixins;

import pw.geckonerd.cursedrb.builtinclient.util.Chat;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin;
import pw.geckonerd.cursedrb.qe.gmixins.RuntimeContext;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.InjectSpot;
import pw.geckonerd.cursedrb.qe.gmixins.GMixin.MethodInjection;

@GMixin(of = "net.minecraft.src.ImprovedChatUClass1")
public class ImprovedChatMixin {
    @MethodInjection(at = InjectSpot.Before, descriptor = "sendStringU(Ljava/lang/String;)V")
    public static void injectChatHook(RuntimeContext ctx, Object inst) {
        String data = ((String)ctx.args[0]).trim();
        if(data.startsWith(":")) {
            ctx.setEarlyReturn(true);
            data = data.substring(1);

            String cmd = data.split("\\s+")[0].toLowerCase();
            if(Chat.chatHandlers.keySet().contains(cmd)) {
                Chat.CmdHandler handler = Chat.chatHandlers.get(cmd);
                handler.handle(data.substring(cmd.length()).trim());
            } else {
                Chat.printChat("Unknown command '" + cmd + "'!");
            }
        }
    }
}