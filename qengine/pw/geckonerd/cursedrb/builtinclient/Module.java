package pw.geckonerd.cursedrb.builtinclient;

import pw.geckonerd.cursedrb.builtinclient.util.KeyboardUtil;

public abstract class Module {
    private boolean isActive = false;
    private boolean keyWasDown = false;
    private int key = -1;

    public Module() {
        this.key = getDefaultKey();
    }

    public void setActive(boolean b) {
        isActive = b;
        if(b) onEnable();
        else onDisable();
    }

    public boolean getActive() {
        return isActive;
    }

    public abstract String getName();
    public abstract int getDefaultKey();

    public boolean hasButton() {
        return getDefaultKey() > 0;
    }

    public int getKey() {
        return key;
    }

    public void onEnable() {}
    public void onDisable() {}
    public void moduleTick() {}

    public void updateModule() {
        boolean keyIsDown = KeyboardUtil.isKeyDown(this.getKey());

        if (keyIsDown && !keyWasDown) {
            setActive(!isActive);
        }
        if(isActive) moduleTick();
        keyWasDown = keyIsDown;
    }
}
