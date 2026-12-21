package pw.geckonerd.cursedrb.launcher.util;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A Swing panel that displays stdout/stderr of a managed Process
 * in a terminal-style scrolling console. No stdin support.
 */
public class VirtTerminal extends JPanel {

    // ── Appearance ────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(0x1E, 0x1E, 0x1E);
    private static final Color FG_STDOUT   = new Color(0xD4, 0xD4, 0xD4);
    private static final Color FG_STDERR   = new Color(0xFF, 0x6B, 0x6B);
    private static final Color FG_META     = new Color(0x56, 0x9C, 0xD6);
    private static final Font  MONO        = new Font("JetBrains Mono", Font.PLAIN, 13);

    // ── State ─────────────────────────────────────────────────────────────────
    private final JTextPane        pane;
    private final StyledDocument   doc;
    private final JScrollPane      scroll;
    private final ExecutorService  readers = Executors.newFixedThreadPool(2,
            r -> { Thread t = new Thread(r, "console-reader"); t.setDaemon(true); return t; });

    private Process currentProcess;

    // ── Constructor ───────────────────────────────────────────────────────────
    public VirtTerminal() {
        super(new BorderLayout());

        pane = new JTextPane();
        pane.setEditable(false);
        pane.setBackground(BG);
        pane.setForeground(FG_STDOUT);
        pane.setFont(MONO);
        pane.setCaretColor(FG_STDOUT);
        pane.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        doc = pane.getStyledDocument();

        scroll = new JScrollPane(pane,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());

        add(scroll, BorderLayout.CENTER);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Launch a command and stream its output into this console.
     * Kills any previously running process first.
     */
    public void run(List<String> command) throws IOException {
        run(command, null);
    }

    public void run(List<String> command, File workingDir) throws IOException {
        stop();
        clear();

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(false);          // keep stdout / stderr separate
        if (workingDir != null) pb.directory(workingDir);

        currentProcess = pb.start();

        readers.submit(() -> pump(currentProcess.getInputStream(), FG_STDOUT));
        readers.submit(() -> pump(currentProcess.getErrorStream(), FG_STDERR));

        // watch for exit on a daemon thread
        Thread watcher = new Thread(() -> {
            try {
                int code = currentProcess.waitFor();
                appendMeta("\n Process exited with code " + code + "\n");
            } catch (InterruptedException ignored) {}
        }, "console-watcher");
        watcher.setDaemon(true);
        watcher.start();
    }

    /** Kill the running process (if any). */
    public void stop() {
        if (currentProcess != null && currentProcess.isAlive()) {
            currentProcess.destroyForcibly();
            currentProcess = null;
        }
    }

    /** Clear the console output. */
    public void clear() {
        SwingUtilities.invokeLater(() -> {
            try { doc.remove(0, doc.getLength()); }
            catch (BadLocationException ignored) {}
        });
    }

    // ── Internals ─────────────────────────────────────────────────────────────

    /** Read an InputStream line-by-line and append to the document. */
    private void pump(InputStream stream, Color color) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final String text = line + "\n";
                final Color  col  = color;
                SwingUtilities.invokeLater(() -> append(text, col));
            }
        } catch (IOException e) {
            appendMeta("[stream closed: " + e.getMessage() + "]\n");
        }
    }

    private void append(String text, Color color) {
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setForeground(attrs, color);
        StyleConstants.setFontFamily(attrs, MONO.getFamily());
        StyleConstants.setFontSize(attrs, MONO.getSize());
        try {
            doc.insertString(doc.getLength(), text, attrs);
            // auto-scroll to bottom
            pane.setCaretPosition(doc.getLength());
        } catch (BadLocationException ignored) {}
    }

    private void appendMeta(String text) {
        SwingUtilities.invokeLater(() -> append(text, FG_META));
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setBackground(new Color(0x2D, 0x2D, 0x2D));
        bar.setForeground(new Color(0x55, 0x55, 0x55));
    }
}