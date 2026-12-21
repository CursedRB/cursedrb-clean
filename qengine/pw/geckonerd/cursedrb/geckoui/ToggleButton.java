package pw.geckonerd.cursedrb.geckoui;

/**
 * A button bound to an external boolean state via getter/setter callbacks,
 * so the kit stays decoupled from any module/setting system.
 */
public class ToggleButton extends Button {
    public interface BoolGetter { boolean get(); }
    public interface BoolSetter { void set(boolean v); }

    public final BoolGetter getter;
    public final BoolSetter setter;

    public ToggleButton(String label, BoolGetter getter, BoolSetter setter) {
        super(label, null);
        this.getter = getter;
        this.setter = setter;
        this.onClick = () -> setter.set(!getter.get());
    }

    @Override
    protected int backgroundColor(boolean hover) {
        if (getter.get()) return hover ? theme.buttonOnHover : theme.buttonOn;
        return super.backgroundColor(hover);
    }
}
