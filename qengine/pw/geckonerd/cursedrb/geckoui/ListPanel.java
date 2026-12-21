package pw.geckonerd.cursedrb.geckoui;

/**
 * Vertical-stacking container. Children's x/width are clamped to the panel,
 * y is assigned sequentially based on each child's preferred height.
 */
public class ListPanel extends Container {
    public int padding = 0;
    public int spacing = 0;

    public ListPanel() {}

    public ListPanel(int x, int y, int width) {
        super(x, y, width, 0);
    }

    @Override
    public void layout() {
        int cy = y + padding;
        for (UIComponent c : children) {
            if (!c.visible) continue;
            int h = c.preferredHeight();
            c.setBounds(x + padding, cy, width - padding * 2, h);
            c.onLayout();
            cy += h + spacing;
        }
        height = (cy - y) + padding - (children.isEmpty() ? 0 : spacing);
    }
}
