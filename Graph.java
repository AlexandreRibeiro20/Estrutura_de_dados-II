import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Classe Graph - Representa o grafo da rede de comunicação crítica.
 *
 * Implementa um grafo não-direcionado utilizando:
 *   - HashMap para armazenar a lista de adjacência de cada vértice
 *   - ArrayList para armazenar os vizinhos de cada vértice
 *   - ArrayList para armazenar todas as arestas do grafo
 *
 * Complexidade de espaço: O(V + E), onde V = número de vértices e E = número de arestas.
 */
public class Graph {

    // Lista de adjacência: mapeamento de cada vértice para seus vizinhos
    // Chave: identificador do vértice | Valor: lista de vértices adjacentes
    private final Map<String, List<String>> adjacencyList;

    // Lista global de todas as arestas do grafo
    private final List<Edge> edges;

    /**
     * Construtor: inicializa o grafo com estruturas de dados vazias.
     */
    public Graph() {
        this.adjacencyList = new HashMap<>();
        this.edges = new ArrayList<>();
    }

    // =========================================================================
    // MÉTODOS DE MANIPULAÇÃO DE VÉRTICES
    // =========================================================================

    /**
     * Adiciona um vértice ao grafo.
     * Se o vértice já existir, a operação é ignorada (sem duplicatas).
     *
     * Complexidade: O(1) amortizado (HashMap.put)
     *
     * @param vertex Identificador único do vértice (ex: "Servidor-A")
     * @return true se o vértice foi adicionado, false se já existia
     */
    public boolean addVertex(String vertex) {
        if (vertex == null || vertex.trim().isEmpty()) {
            return false;
        }
        if (adjacencyList.containsKey(vertex)) {
            return false; // Vértice já existe
        }
        adjacencyList.put(vertex, new ArrayList<>());
        return true;
    }

    /**
     * Verifica se um vértice existe no grafo.
     *
     * Complexidade: O(1) amortizado
     *
     * @param vertex Identificador do vértice a verificar
     * @return true se o vértice existe
     */
    public boolean hasVertex(String vertex) {
        return adjacencyList.containsKey(vertex);
    }

    /**
     * Retorna o conjunto de todos os vértices do grafo.
     *
     * @return Set de identificadores de vértices
     */
    public Set<String> getVertices() {
        return adjacencyList.keySet();
    }

    /**
     * Retorna o número de vértices no grafo.
     *
     * @return Quantidade de vértices
     */
    public int getVertexCount() {
        return adjacencyList.size();
    }

    // =========================================================================
    // MÉTODOS DE MANIPULAÇÃO DE ARESTAS
    // =========================================================================

    /**
     * Adiciona uma aresta entre dois vértices existentes no grafo.
     * Por ser não-direcionado, adiciona nas duas listas de adjacência.
     * Valida se os vértices existem e se a aresta não é duplicada.
     *
     * Complexidade: O(E) para verificação de duplicatas
     *
     * @param source      Vértice de origem
     * @param destination Vértice de destino
     * @return Código de resultado: 0=sucesso, 1=vértice inexistente, 2=self-loop, 3=aresta duplicada
     */
    public int addEdge(String source, String destination) {
        // Validação: ambos os vértices devem existir
        if (!adjacencyList.containsKey(source) || !adjacencyList.containsKey(destination)) {
            return 1; // Vértice não encontrado
        }

        // Validação: não permitir self-loops (aresta de um vértice para si mesmo)
        if (source.equals(destination)) {
            return 2; // Self-loop não permitido
        }

        // Validação: verificar duplicatas
        Edge newEdge = new Edge(source, destination);
        if (edges.contains(newEdge)) {
            return 3; // Aresta já existe
        }

        // Adicionar aresta na lista global
        edges.add(newEdge);

        // Atualizar lista de adjacência em ambas as direções (grafo não-direcionado)
        adjacencyList.get(source).add(destination);
        adjacencyList.get(destination).add(source);

        return 0; // Sucesso
    }

    /**
     * Retorna uma cópia da lista de arestas do grafo.
     * Retorna cópia para evitar modificações externas na lista interna.
     *
     * @return Lista de arestas
     */
    public List<Edge> getEdges() {
        return new ArrayList<>(edges);
    }

    /**
     * Retorna o número de arestas no grafo.
     *
     * @return Quantidade de arestas
     */
    public int getEdgeCount() {
        return edges.size();
    }

    /**
     * Retorna os vizinhos de um vértice específico.
     *
     * @param vertex Identificador do vértice
     * @return Lista de vértices adjacentes, ou lista vazia se não existir
     */
    public List<String> getNeighbors(String vertex) {
        return adjacencyList.getOrDefault(vertex, new ArrayList<>());
    }

    // =========================================================================
    // MÉTODOS DE EXIBIÇÃO
    // =========================================================================

    /**
     * Exibe o grafo completo no console de forma formatada.
     * Mostra lista de adjacência e lista de arestas.
     */
    public void display() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║          ESTRUTURA DO GRAFO DE REDE          ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf("  ║  Vértices (dispositivos): %-19d║%n", getVertexCount());
        System.out.printf("  ║  Arestas  (conexões):     %-19d║%n", getEdgeCount());
        System.out.println("  ╚══════════════════════════════════════════════╝");

        if (adjacencyList.isEmpty()) {
            System.out.println("\n  [!] Grafo vazio. Adicione vértices e arestas.");
            return;
        }

        // Exibir lista de adjacência
        System.out.println("\n  ── LISTA DE ADJACÊNCIA ──────────────────────────");
        List<String> sortedVertices = new ArrayList<>(adjacencyList.keySet());
        java.util.Collections.sort(sortedVertices);

        for (String vertex : sortedVertices) {
            List<String> neighbors = adjacencyList.get(vertex);
            if (neighbors.isEmpty()) {
                System.out.printf("  │  %-20s → [isolado]%n", vertex);
            } else {
                System.out.printf("  │  %-20s → %s%n", vertex, neighbors);
            }
        }

        // Exibir lista de arestas
        System.out.println("\n  ── LISTA DE ARESTAS ─────────────────────────────");
        if (edges.isEmpty()) {
            System.out.println("  │  Nenhuma aresta cadastrada.");
        } else {
            for (int i = 0; i < edges.size(); i++) {
                System.out.printf("  │  [%02d] %s%n", i + 1, edges.get(i));
            }
        }
        System.out.println("  ─────────────────────────────────────────────────");
    }

    /**
     * Verifica se o grafo está vazio (sem vértices).
     *
     * @return true se o grafo não possui vértices
     */
    public boolean isEmpty() {
        return adjacencyList.isEmpty();
    }

    /**
     * Verifica se o grafo possui arestas.
     *
     * @return true se o grafo possui pelo menos uma aresta
     */
    public boolean hasEdges() {
        return !edges.isEmpty();
    }
}
