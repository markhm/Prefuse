package test.prefuse.controls;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import junit.framework.TestCase;
import prefuse.Display;
import prefuse.Visualization;
import prefuse.controls.FocusControl;
import prefuse.data.Table;
import prefuse.data.tuple.TupleSet;
import prefuse.render.DefaultRendererFactory;
import prefuse.visual.VisualItem;

public class FocusControlTest extends TestCase {

    private static final int FIRST = 50;
    private static final int SECOND = 150;
    private static final int EMPTY = 100;

    private Visualization m_vis;
    private Display m_display;

    protected void setUp() {
        Table table = new Table();
        table.addRows(2);
        m_vis = new Visualization();
        m_vis.setRendererFactory(new DefaultRendererFactory());
        m_vis.addTable("items", table);
        place(0, FIRST);
        place(1, SECOND);
        
        m_display = new Display(m_vis);
        m_display.addControlListener(new FocusControl(1));
        Dimension size = new Dimension(200, 100);
        m_display.setSize(size);
        // items can only be found once they have been painted
        Graphics2D g = new BufferedImage(size.width, size.height,
            BufferedImage.TYPE_INT_RGB).createGraphics();
        m_display.paintDisplay(g, size);
        g.dispose();
    }

    public void testLeftClickMovesTheFocus() {
        click(FIRST, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, 0);
        assertFocus(true, false);
        click(SECOND, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, 0);
        assertFocus(false, true);
    }

    public void testControlClickAddsAndRemovesAFocus() {
        int control = InputEvent.CTRL_DOWN_MASK;
        click(FIRST, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, 0);
        click(SECOND, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, control);
        assertFocus(true, true);
        click(FIRST, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, control);
        assertFocus(false, true);
    }

    public void testRightClickKeepsTheFocus() {
        click(FIRST, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK, 0);
        click(SECOND, MouseEvent.BUTTON3, InputEvent.BUTTON3_DOWN_MASK, 0);
        assertFocus(true, false);
    }

    private void place(int row, int x) {
        VisualItem item = item(row);
        item.setX(x);
        item.setY(50);
        item.setSize(2);
        item.setFillColor(0xFF000000);
    }

    private VisualItem item(int row) {
        return (VisualItem)((Table)m_vis.getGroup("items")).getTuple(row);
    }

    /** The button is only among the modifiers while it is held down. */
    private void click(int x, int button, int held, int keys) {
        send(MouseEvent.MOUSE_MOVED, EMPTY, MouseEvent.NOBUTTON, keys, 0);
        send(MouseEvent.MOUSE_MOVED, x, MouseEvent.NOBUTTON, keys, 0);
        send(MouseEvent.MOUSE_PRESSED, x, button, keys | held, 1);
        send(MouseEvent.MOUSE_RELEASED, x, button, keys, 1);
        send(MouseEvent.MOUSE_CLICKED, x, button, keys, 1);
    }

    private void send(int type, int x, int button, int modifiers, int clicks) {
        m_display.dispatchEvent(new MouseEvent(m_display, type, 0, modifiers,
            x, 50, clicks, false, button));
    }

    private void assertFocus(boolean first, boolean second) {
        TupleSet focus = m_vis.getFocusGroup(Visualization.FOCUS_ITEMS);
        assertEquals("first", first, focus.containsTuple(item(0)));
        assertEquals("second", second, focus.containsTuple(item(1)));
    }
}
