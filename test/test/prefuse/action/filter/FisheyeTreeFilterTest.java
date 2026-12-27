package test.prefuse.action.filter;

import java.util.Random;

import junit.framework.TestCase;
import prefuse.Visualization;
import prefuse.action.filter.FisheyeTreeFilter;
import prefuse.data.Node;
import prefuse.data.Tree;
import prefuse.data.tuple.TupleSet;
import prefuse.visual.EdgeItem;
import prefuse.visual.NodeItem;
import prefuse.visual.VisualTree;

public class FisheyeTreeFilterTest extends TestCase {

    private static final int NODES = 40;

    /** Both focus nodes share a parent, which is visited only once. */
    public void testShowsTheEdgesOfAllFocusNodes() {
        Tree tree = new Tree();
        Node root = tree.addRoot();
        Node first = tree.addChild(root);
        Node second = tree.addChild(root);
        Node other = tree.addChild(root);
        
        Visualization vis = new Visualization();
        VisualTree items = vis.addTree("tree", tree);
        focus(vis).addTuple(items.getNode(first.getRow()));
        focus(vis).addTuple(items.getNode(second.getRow()));
        filter(vis, 0);
        
        assertTrue(parentEdge(items, first.getRow()).isVisible());
        assertTrue(parentEdge(items, second.getRow()).isVisible());
        assertFalse(parentEdge(items, other.getRow()).isVisible());
    }

    public void testShowsAnEdgeExactlyWhenItsChildIsVisible() {
        Random random = new Random(7);
        for ( int distance = 0; distance < 4; distance++ ) {
            for ( int i = 0; i < 50; i++ ) {
                Visualization vis = new Visualization();
                VisualTree items = vis.addTree("tree", randomTree(random));
                // repeat, so that nodes and edges also have to disappear
                for ( int step = 0; step < 3; step++ ) {
                    focus(vis).clear();
                    for ( int f = 0; f < 3; f++ )
                        focus(vis).addTuple(items.getNode(random.nextInt(NODES)));
                    filter(vis, distance);
                    for ( int row = 1; row < NODES; row++ )
                        assertEquals("distance " + distance + ", node " + row,
                            ((NodeItem)items.getNode(row)).isVisible(),
                            parentEdge(items, row).isVisible());
                }
            }
        }
    }

    private static Tree randomTree(Random random) {
        Tree tree = new Tree();
        tree.addRoot();
        while ( tree.getNodeCount() < NODES )
            tree.addChild(tree.getNode(random.nextInt(tree.getNodeCount())));
        return tree;
    }

    private static TupleSet focus(Visualization vis) {
        return vis.getFocusGroup(Visualization.FOCUS_ITEMS);
    }

    private static void filter(Visualization vis, int distance) {
        FisheyeTreeFilter filter = new FisheyeTreeFilter("tree", distance);
        filter.setVisualization(vis);
        filter.run(0);
    }

    private static EdgeItem parentEdge(VisualTree items, int row) {
        return (EdgeItem)items.getNode(row).getParentEdge();
    }
}
