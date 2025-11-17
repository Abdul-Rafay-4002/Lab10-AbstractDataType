package graph;

import java.util.*;

/**
 * An implementation of Graph using:
 *   - Set<String> vertices
 *   - List<Edge> edges (immutable edge objects)
 *
 * This class is MUTABLE.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /*
     * Abstraction Function:
     *   AF(vertices, edges) = a directed weighted graph where:
     *       - each string in vertices is a vertex in the graph
     *       - for each Edge e in edges, there is a directed edge
     *         from e.source() to e.target() with weight e.weight()
     *
     * Representation Invariant:
     *   - vertices != null, edges != null
     *   - all edge endpoints must be in vertices
     *   - each edge must have strictly positive weight
     *   - no duplicate edges (same source, same target)
     *
     * Safety from rep exposure:
     *   - vertices is a private final mutable set, returned only via
     *     an unmodifiable copy
     *   - edges is a private final mutable list, never exposed
     *   - Edge objects are immutable
     */

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null && edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            String pair = e.getSource() + "→" + e.getTarget();
            assert !seenPairs.contains(pair);
            seenPairs.add(pair);
        }
    }

    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (!vertices.contains(source)) vertices.add(source);
        if (!vertices.contains(target)) vertices.add(target);

        // find existing edge
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                int oldWeight = e.getWeight();
                if (weight == 0) {  // remove edge
                    edges.remove(i);
                } else {            // update edge
                    edges.set(i, new Edge(source, target, weight));
                }
                checkRep();
                return oldWeight;
            }
        }

        // no existing edge
        if (weight > 0) {
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return 0;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.contains(vertex)) return false;

        vertices.remove(vertex);

        // remove edges touching vertex
        edges.removeIf(e -> e.getSource().equals(vertex)
                || e.getTarget().equals(vertex));

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Vertices: " + vertices + "\nEdges:\n");
        for (Edge e : edges) {
            sb.append("  ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Immutable class representing a directed weighted edge.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    /*
     * Abstraction Function:
     *   AF(source, target, weight) = an edge source → target with weight
     *
     * Representation Invariant:
     *   - source != null, target != null
     *   - weight > 0
     *
     * Safety from rep exposure:
     *   - all fields are private final and immutable
     */

    public Edge(String source, String target, int weight) {
        if (source == null || target == null)
            throw new IllegalArgumentException("Null vertex in edge");
        if (weight <= 0)
            throw new IllegalArgumentException("Edge weight must be positive");

        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight > 0;
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
