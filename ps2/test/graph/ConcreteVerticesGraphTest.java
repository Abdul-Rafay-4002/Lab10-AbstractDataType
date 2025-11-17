package graph;

import static org.junit.Assert.*;

import org.junit.Test;
import java.util.*;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * Runs all GraphInstanceTest tests PLUS additional tests specific to
 * ConcreteVerticesGraph, including:
 *   - Vertex class tests (mutable)
 *   - toString() formatting tests
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /* ==========================================================
     * Testing strategy for ConcreteVerticesGraph.toString():
     * ----------------------------------------------------------
     * Partition on graph state:
     *   - empty graph
     *   - graph with vertices only
     *   - graph with outgoing edges from vertices
     *
     * Expected format (example):
     *
     *   Vertices and edges:
     *     A outgoing={B=5}
     * ========================================================== */

    @Test
    public void testToStringEmptyGraph() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        String s = g.toString();
        assertTrue(s.contains("Vertices and edges"));
    }

    @Test
    public void testToStringWithVertices() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("A");
        g.add("B");
        String s = g.toString();
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B"));
    }

    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "B", 3);
        String s = g.toString();
        assertTrue(s.contains("A outgoing"));
        assertTrue(s.contains("B=3"));
    }

    /* ==========================================================
     * TESTING VERTEX CLASS (Mutable)
     * ----------------------------------------------------------
     * Strategy:
     *   - constructor rejects null names
     *   - initially empty outgoing edges
     *   - setTarget: add edge
     *   - setTarget: update edge
     *   - setTarget: remove edge (weight=0)
     *   - getTargets returns defensive copy
     * ========================================================== */

    @Test(expected = IllegalArgumentException.class)
    public void testVertexRejectsNullName() {
        new Vertex(null);
    }

    @Test
    public void testVertexInitialTargetsEmpty() {
        Vertex v = new Vertex("A");
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexSetTargetAdd() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 4));
        assertEquals(Integer.valueOf(4), v.getTargets().get("B"));
    }

    @Test
    public void testVertexSetTargetUpdate() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        assertEquals(4, v.setTarget("B", 7));
        assertEquals(Integer.valueOf(7), v.getTargets().get("B"));
    }

    @Test
    public void testVertexSetTargetRemove() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        assertEquals(4, v.setTarget("B", 0));
        assertFalse(v.getTargets().containsKey("B"));
    }

    @Test
    public void testVertexGetTargetsDefensiveCopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);

        Map<String, Integer> copy = v.getTargets();
        copy.remove("B");   // modify the copy

        assertTrue("internal map must not be modified", 
                   v.getTargets().containsKey("B"));
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        String s = v.toString();
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B=4"));
    }
}
