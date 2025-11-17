package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * Runs all GraphInstanceTest tests PLUS additional tests specific to
 * ConcreteEdgesGraph, including:
 *   - Edge class tests (immutable)
 *   - toString() formatting tests
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /* ==========================================================
     * Testing strategy for ConcreteEdgesGraph.toString():
     * ----------------------------------------------------------
     * Partition on graph state:
     *   - empty graph
     *   - graph with vertices only
     *   - graph with one edge
     *   - graph with multiple edges
     *
     * Expected format (example):
     *
     *   Vertices: [A, B]
     *   Edges:
     *     A -> B (5)
     *
     * ========================================================== */

    @Test
    public void testToStringEmptyGraph() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        String s = g.toString();
        assertTrue(s.contains("Vertices"));
        assertTrue(s.contains("Edges"));
    }

    @Test
    public void testToStringWithVertices() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.add("A");
        g.add("B");
        String s = g.toString();
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B"));
    }

    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        String s = g.toString();
        assertTrue(s.contains("A -> B (5)"));
    }

    /* ==========================================================
     * TESTING EDGE CLASS (Immutable)
     * ----------------------------------------------------------
     * Strategy:
     *   - constructor rejects negative or zero weight
     *   - constructor rejects null source/target
     *   - getters return correct values
     *   - immutability: repeated calls should return same values
     *   - toString format: "source -> target (weight)"
     * ========================================================== */

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeRejectsZeroWeight() {
        new Edge("A", "B", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeRejectsNegativeWeight() {
        new Edge("A", "B", -3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeRejectsNullSource() {
        new Edge(null, "B", 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeRejectsNullTarget() {
        new Edge("A", null, 5);
    }

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 10);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(10, e.getWeight());
    }

    @Test
    public void testEdgeToString() {
        Edge e = new Edge("X", "Y", 4);
        assertEquals("X -> Y (4)", e.toString());
    }
}
