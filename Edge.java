/**
 * Classe Edge - Representa uma aresta (conexão) no grafo de rede.
 *
 * No contexto do War Room, cada aresta representa um canal de comunicação
 * entre dois dispositivos (servidores, roteadores ou estações).
 *
 * Estrutura de dados: par ordenado de vértices (u, v).
 */
public class Edge {

    // Identificador do vértice de origem
    private final String source;

    // Identificador do vértice de destino
    private final String destination;

    /**
     * Construtor da aresta.
     *
     * @param source      Vértice de origem (ex: "Servidor-A")
     * @param destination Vértice de destino (ex: "Roteador-B")
     */
    public Edge(String source, String destination) {
        this.source = source;
        this.destination = destination;
    }

    /**
     * Retorna o vértice de origem.
     *
     * @return String com o identificador do vértice fonte
     */
    public String getSource() {
        return source;
    }

    /**
     * Retorna o vértice de destino.
     *
     * @return String com o identificador do vértice destino
     */
    public String getDestination() {
        return destination;
    }

    /**
     * Verifica se um vértice específico faz parte desta aresta.
     *
     * @param vertex Identificador do vértice a verificar
     * @return true se o vértice é origem ou destino desta aresta
     */
    public boolean contains(String vertex) {
        return source.equals(vertex) || destination.equals(vertex);
    }

    /**
     * Representação textual da aresta para exibição no console.
     * Formato: (source -- destination)
     *
     * @return String formatada da aresta
     */
    @Override
    public String toString() {
        return "(" + source + " -- " + destination + ")";
    }

    /**
     * Comparação de igualdade entre arestas.
     * Duas arestas são iguais se conectam os mesmos dois vértices
     * (independente da direção, pois o grafo é não-direcionado).
     *
     * @param obj Objeto a comparar
     * @return true se as arestas são equivalentes
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Edge)) return false;
        Edge other = (Edge) obj;
        // Verifica ambas as direções (grafo não-direcionado)
        return (source.equals(other.source) && destination.equals(other.destination))
                || (source.equals(other.destination) && destination.equals(other.source));
    }

    /**
     * Hash code consistente com equals para uso em coleções.
     * Usa XOR para garantir simetria (u,v) == (v,u).
     *
     * @return Hash code da aresta
     */
    @Override
    public int hashCode() {
        return source.hashCode() ^ destination.hashCode();
    }
}
