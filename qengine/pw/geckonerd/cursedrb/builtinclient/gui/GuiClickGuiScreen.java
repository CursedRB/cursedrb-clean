package pw.geckonerd.cursedrb.builtinclient.gui;

import pw.geckonerd.cursedrb.builtinclient.ClientMain;
import pw.geckonerd.cursedrb.builtinclient.Module;
import pw.geckonerd.cursedrb.geckoui.Panel;
import pw.geckonerd.cursedrb.geckoui.ToggleButton;
import pw.geckonerd.cursedrb.geckoui.UIScreen;

public class GuiClickGuiScreen extends UIScreen {
    private static GuiClickGuiScreen instance;
    public static GuiClickGuiScreen getInstance() {
        if(instance == null) {
            instance = new GuiClickGuiScreen();
        }
        return instance;
    }

    protected void buildUi() {
        Panel p = addRoot(new Panel("Modules", 10, 10, 120));
        for(Module m : ClientMain.getModules()) {
            if(!m.hasButton()) continue;
            p.content.add(new ToggleButton(m.getName(), m::getActive, m::setActive));
        }
    }
}
