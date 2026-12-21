package pw.geckonerd.cursedrb.launcher.util.net;

import java.net.URLEncoder;

import pw.geckonerd.cursedrb.launcher.util.MiscUtil;

public class RubetaNet {
    public static String login(String nick, String pwd) throws Exception {
        String body = "l=" + URLEncoder.encode(nick, "UTF-8")
                    + "&p=" + MiscUtil.md5(pwd);
        return NetTool.doNetworking(true, NetConsts.API_RUBETA + "login", body);
    }

    public static String refresh(String nick, String token) throws Exception {
        String body = "l=" + URLEncoder.encode(nick, "UTF-8")
                    + "&t=" + URLEncoder.encode(token, "UTF-8");
        return NetTool.doNetworking(true, NetConsts.API_RUBETA + "refreshtoken", body);
    }
}
