package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * PS2 Task-1:
 * This class must test ONLY the Graph<L> specification.
 * It must NOT depend on any specific implementation.
 * It must use only emptyInstance() to create new graphs.
 */
public abstract class GraphInstanceTest {

    /*
     * ============================================================
     * TESTING STRATEGY
     * ============================================================
     *
     * Partitioning the state and operations:
     *
     * vertices():
     *   - graph empty
     *   - graph after adding vertices
     *   - graph after removing vertices
     *   - returned set must be unmodifiable
     *
     * add(vertex):
     *   - vertex not present → returns true, adds vertex
     *   - vertex already present → returns false, graph unchanged
     *
     * remove(vertex):
     *   - vertex present with no edges
     *   - vertex present with edges in/out
     *   - vertex absent → returns false
     *
     * set(source, target, weight):
     *   weight > 0:
     *      - edge absent → add edge, return 0
     *      - edge present → update weight, return old weight
     *      - missing vertices must be added automatically
     *
     *   weight = 0:
     *      - edge present → remove edge, return old weight
     *      - edge absent → no change, return 0
     *
     * sources(target):
     *   - target has no incoming edges → empty map
     *   - target has multiple incoming edges
     *   - returned map must be unmodifiable
     *
     * targets(source):
     *   - source has no outgoing edges → empty map
     *   - source has multiple outgoing edges
     *   - returned map must be unmodifiable
     */
    
    /** @return a new empty graph of the implementation being tested */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // ensure assertions enabled
    }

    /* ========== vertices() tests ========== */

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testVerticesAfterAdd() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
        assertEquals(2, g.vertices().size());
    }

    @Test(expected=UnsupportedOperationException.class)
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.vertices().add("B"); // must throw
    }

    /* ========== add() tests ========== */

    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.vertices().contains("A"));
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.add("A")); // duplicate
        assertEquals(1, g.vertices().size());
    }

    /* ========== remove() tests ========== */

    @Test
    public void testRemoveExistingVertexWithoutEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
    }

    @Test
    public void testRemoveAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove("X"));
    }

    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);    // must add missing vertices
        g.set("C", "A", 3);
        assertTrue(g.remove("A"));

        // A must be gone
        assertFalse(g.vertices().contains("A"));

        // No edges must refer to A
        assertFalse(g.sources("B").containsKey("A"));
        assertFalse(g.targets("C").containsKey("A"));
    }

    /* ========== set() tests ========== */

    @Test
    public void testSetAddNewEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 10)); // new edge
        assertEquals(Integer.valueOf(10), g.targets("A").get("B"));
    }

    @Test
    public void testSetUpdateExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 8)); // update
        assertEquals(Integer.valueOf(8), g.targets("A").get("B"));
    }

    @Test
    public void testSetRemoveEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 7);
        assertEquals(7, g.set("A", "B", 0)); // removal
        assertFalse(g.targets("A").containsKey("B"));
    }

    @Test
    public void testSetRemoveNonexistentEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0)); // no edge existed
    }

    @Test
    public void testSetAddsMissingVertices() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
    }

    /* ========== sources() tests ========== */

    @Test
    public void testSourcesEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testSourcesMultiple() {
        Graph<String> g = emptyInstance();
        g.set("X", "A", 5);
        g.set("Y", "A", 7);
        Map<String, Integer> s = g.sources("A");
        assertEquals(2, s.size());
        assertEquals(Integer.valueOf(5), s.get("X"));
        assertEquals(Integer.valueOf(7), s.get("Y"));
    }

    @Test(expected=UnsupportedOperationException.class)
    public void testSourcesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.sources("B").put("X", 9); // must throw
    }

    /* ========== targets() tests ========== */

    @Test
    public void testTargetsEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testTargetsMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "X", 2);
        g.set("A", "Y", 4);
        Map<String, Integer> t = g.targets("A");
        assertEquals(2, t.size());
        assertEquals(Integer.valueOf(2), t.get("X"));
        assertEquals(Integer.valueOf(4), t.get("Y"));
    }

    @Test(expected=UnsupportedOperationException.class)
    public void testTargetsUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.targets("A").put("X", 9); // must throw
    }
}
