package test.prefuse;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.ref.WeakReference;

import junit.framework.TestCase;
import prefuse.Display;
import prefuse.Visualization;
import prefuse.data.Tree;
import prefuse.render.DefaultRendererFactory;

/** A display that is no longer used should not stay in memory. */
public class DisplayMemoryTest extends TestCase {

    public void testReleasesADisplayWhileAnotherIsInUse() throws Exception {
        Display inUse = new Display(new Visualization());
        assertReleased(display(false));
        assertNotNull(inUse.getVisualization());
    }

    public void testReleasesAPaintedDisplay() throws Exception {
        assertReleased(display(true));
    }

    private static WeakReference display(boolean paint) {
        Tree tree = new Tree();
        tree.addRoot();
        // enough items to need the shared buffer for sorting
        for ( int i = 0; i < 100; i++ ) tree.addChild(tree.getRoot());
        Visualization vis = new Visualization();
        vis.setRendererFactory(new DefaultRendererFactory());
        vis.addTree("tree", tree);
        Display display = new Display(vis);
        if ( paint ) {
            Dimension size = new Dimension(100, 100);
            Graphics2D g = new BufferedImage(size.width, size.height,
                BufferedImage.TYPE_INT_RGB).createGraphics();
            display.setSize(size);
            display.paintDisplay(g, size);
            g.dispose();
        }
        return new WeakReference(vis);
    }

    private static void assertReleased(WeakReference reference) throws Exception {
        for ( int i = 0; i < 50 && reference.get() != null; i++ ) {
            System.gc();
            Thread.sleep(20);
        }
        assertNull("still in memory", reference.get());
    }
}
