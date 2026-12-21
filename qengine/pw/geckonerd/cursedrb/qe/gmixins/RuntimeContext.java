package pw.geckonerd.cursedrb.qe.gmixins;

public class RuntimeContext {
    public Object instance;
    public Object[] args;

    public RuntimeContext(Object instance, Object[] args) {
        this.instance = instance;
        this.args = args;
    }

    public boolean earlyReturn = false;
    public Object earlyReturnObject = null;
    public void setEarlyReturn(boolean v) {
        earlyReturn = v;
    }
    public void setEarlyReturnObject(Object v) {
        earlyReturnObject = v;
    }
}
