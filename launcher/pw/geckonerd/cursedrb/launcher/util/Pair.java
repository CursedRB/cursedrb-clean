package pw.geckonerd.cursedrb.launcher.util;

public class Pair<U, V> {
    private U first;
    private V last;

    public Pair(U first, V last) {
        this.first = first;
        this.last = last;
    }

    public U getFirst() { return first; }
    public V getLast() { return last; }
}
