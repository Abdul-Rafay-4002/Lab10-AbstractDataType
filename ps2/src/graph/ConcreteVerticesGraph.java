package graph;

import java.util.*;

/**
 * Graph implemented with Vertex objects, each storing outgoing edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /*
     * Abstraction Function:
     *   AF(vertices) = directed graph where:
     *       - each Vertex v in vertices corresponds to a node labeled v.name
     *       - v.targets map contains edges v.name → target with given weight
     *
     * Representation Invariant:
     *   - vertices != null
     *   - no duplicate vertex names
     *   - all target names in each Vertex.targets must refer to existing vertices
     *   - all weights > 0
     *
     * Safety from rep exposure:
     *   - vertices is private final list, returned only via unmodifiable sets
     *   - Vertex is mutable but private and not exposed outside
     */

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;

        Set<String> names = new HashSet<>();

        for (Vertex v : vertices) {
            assert !names.contains(v.getName());
            names.add(v.getName());

            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                assert names.contains(e.getKey()) || containsVertexName(e.getKey());
                assert e.getValue() > 0;
            }
        }
    }

    private boolean containsVertexName(String name) {
        return vertices.stream().anyMatch(v -> v.getName().equals(name));
    }

    private Vertex getVertex(String name) {
        for (Vertex v : vertices) {
            if (v.getName().equals(name)) return v;
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (containsVertexName(vertex)) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (!containsVertexName(source)) add(source);
        if (!containsVertexName(target)) add(target);

        Vertex src = getVertex(source);
        int oldWeight = src.setTarget(target, weight);

        checkRep();
        return oldWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (!containsVertexName(vertex)) return false;

        // remove this vertex
        vertices.removeIf(v -> v.getName().equals(vertex));

        // remove incoming edges
        for (Vertex v : vertices) {
            v.setTarget(vertex, 0);
        }

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) result.add(v.getName());
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) result.put(v.getName(), w);
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = getVertex(source);
        if (v == null) return Collections.unmodifiableMap(new HashMap<>());
        return Collections.unmodifiableMap(new HashMap<>(v.getTargets()));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Vertices and edges:\n");
        for (Vertex v : vertices) {
            sb.append("  ").append(v.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Mutable Vertex class used only inside ConcreteVerticesGraph.
 */
class Vertex {

    private final String name;
    private final Map<String, Integer> targets = new HashMap<>();

    /*
     * Abstraction Function:
     *   AF(name, targets) = a vertex named 'name' with outgoing edges
     *       name → t (targets.get(t))
     *
     * Representation Invariant:
     *   - name != null
     *   - all weights > 0
     *
     * Safety from rep exposure:
     *   - name and targets never exposed directly
     *   - targets returned only via defensive copy
     */

    public Vertex(String name) {
        if (name == null) throw new IllegalArgumentException();
        this.name = name;
        checkRep();
    }

    private void checkRep() {
        assert name != null;
        for (int w : targets.values()) assert w > 0;
    }

    public String getName() {
        return name;
    }

    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets); // defensive copy
    }

    /**
     * Add/update/remove edge:
     *   weight > 0 → set edge
     *   weight = 0 → remove edge
     */
    public int setTarget(String target, int weight) {
        int old = targets.getOrDefault(target, 0);

        if (weight == 0) {
            targets.remove(target);
        } else {
            targets.put(target, weight);
        }
        checkRep();
        return old;
    }

    @Override
    public String toString() {
        return name + " outgoing=" + targets.toString();
    }
}
