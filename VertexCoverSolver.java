import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Classe VertexCoverSolver - Resolve o problema de Cobertura de Vértices (Vertex Cover).
 *
 * ═══════════════════════════════════════════════════════════════════════════
 * DEFINIÇÃO DO PROBLEMA:
 *   Dado um grafo G = (V, E), encontrar o menor subconjunto S ⊆ V tal que
 *   para toda aresta (u, v) ∈ E, pelo menos um dos endpoints u ou v está em S.
 *
 * CLASSIFICAÇÃO DE COMPLEXIDADE:
 *   O problema de Vertex Cover (decisão: "existe cobertura de tamanho ≤ k?")
 *   é NP-Completo. Isso significa que:
 *   - Não se conhece algoritmo exato de tempo polinomial;
 *   - A solução ótima requer exploração exponencial (força bruta = O(2^V));
 *   - Portanto, utilizamos uma APROXIMAÇÃO GREEDY com garantia de qualidade.
 *
 * ALGORITMO IMPLEMENTADO - GREEDY 2-APPROXIMATION:
 *   Estratégia: a cada iteração, escolhe uma aresta arbitrária e adiciona
 *   AMBOS os seus vértices à cobertura, removendo todas as arestas cobertas.
 *
 *   Complexidade de Tempo: O(V + E)
 *     - Cada aresta é visitada no máximo uma vez: O(E)
 *     - Remoção de arestas incidentes por varredura: O(E)
 *     - Operações de HashSet (add, contains): O(1) amortizado
 *
 *   Complexidade de Espaço: O(V + E)
 *     - Armazenamento da cópia das arestas: O(E)
 *     - Conjunto da cobertura: O(V)
 *
 *   Garantia de Qualidade: A solução retornada tem tamanho ≤ 2 × OPT
 *   (no máximo o dobro da cobertura ótima). Esta é a melhor razão de
 *   aproximação conhecida para Vertex Cover, assumindo P ≠ NP.
 * ═══════════════════════════════════════════════════════════════════════════
 */
public class VertexCoverSolver {

    // Referência ao grafo da rede a ser analisada
    private final Graph graph;

    // Conjunto de vértices que compõem a cobertura encontrada
    private Set<String> coverResult;

    // Registro do passo a passo da execução para exibição
    private final List<String> executionLog;

    // Tempo de execução do algoritmo em milissegundos
    private long executionTimeMs;

    /**
     * Construtor do Solver.
     *
     * @param graph Grafo da rede a ser analisado
     */
    public VertexCoverSolver(Graph graph) {
        this.graph = graph;
        this.coverResult = new HashSet<>();
        this.executionLog = new ArrayList<>();
        this.executionTimeMs = 0;
    }

    // =========================================================================
    // ALGORITMO PRINCIPAL - GREEDY VERTEX COVER
    // =========================================================================

    /**
     * Executa o algoritmo de Vertex Cover por aproximação gulosa (greedy).
     *
     * PASSOS DO ALGORITMO:
     *   1. Copiar todas as arestas do grafo para lista de trabalho
     *   2. Enquanto existirem arestas não cobertas:
     *      a. Selecionar a primeira aresta disponível (u, v)
     *      b. Adicionar u e v ao conjunto de cobertura
     *      c. Remover todas as arestas que incidem em u ou v
     *   3. Retornar o conjunto de cobertura
     *
     * @return Conjunto de vértices que formam a cobertura
     */
    public Set<String> solve() {
        // Resetar estado anterior
        coverResult = new HashSet<>();
        executionLog.clear();

        // Validação: grafo deve ter arestas para cobrir
        if (!graph.hasEdges()) {
            executionLog.add("AVISO: Grafo sem arestas. Cobertura vazia.");
            return coverResult;
        }

        // Marcar início da medição de tempo
        long startTime = System.nanoTime();

        // PASSO 1: Criar cópia mutável das arestas (não modificar o grafo original)
        List<Edge> workingEdges = new ArrayList<>(graph.getEdges());

        executionLog.add(String.format("Iniciando com %d arestas para cobrir.", workingEdges.size()));
        executionLog.add("─".repeat(52));

        int step = 1;

        // PASSO 2: Loop principal - continua enquanto houver arestas não cobertas
        while (!workingEdges.isEmpty()) {

            // PASSO 2a: Selecionar a primeira aresta disponível (estratégia greedy simples)
            Edge selectedEdge = workingEdges.get(0);
            String u = selectedEdge.getSource();
            String v = selectedEdge.getDestination();

            executionLog.add(String.format("Passo %d:", step));
            executionLog.add(String.format("  → Aresta selecionada: %s", selectedEdge));
            executionLog.add(String.format("  → Adicionando vértices à cobertura: [%s] e [%s]", u, v));

            // PASSO 2b: Adicionar AMBOS os vértices à cobertura
            coverResult.add(u);
            coverResult.add(v);

            // PASSO 2c: Remover todas as arestas incidentes em u ou v
            List<Edge> toRemove = new ArrayList<>();
            for (Edge e : workingEdges) {
                if (e.contains(u) || e.contains(v)) {
                    toRemove.add(e);
                }
            }
            workingEdges.removeAll(toRemove);

            executionLog.add(String.format("  → Arestas removidas (cobertas por u ou v): %d", toRemove.size()));
            executionLog.add(String.format("  → Arestas restantes: %d", workingEdges.size()));
            executionLog.add(String.format("  → Cobertura atual (%d vértices): %s",
                    coverResult.size(), coverResult));
            executionLog.add("─".repeat(52));

            step++;
        }

        // Calcular tempo de execução
        executionTimeMs = (System.nanoTime() - startTime) / 1_000_000;

        executionLog.add(String.format("Algoritmo concluído em %d ms.", executionTimeMs));
        executionLog.add(String.format("Total de iterações: %d", step - 1));

        return coverResult;
    }

    // =========================================================================
    // MÉTODOS DE EXIBIÇÃO DOS RESULTADOS
    // =========================================================================

    /**
     * Exibe no console o passo a passo da execução do algoritmo.
     */
    public void displayExecutionLog() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║       EXECUÇÃO DO ALGORITMO - PASSO A PASSO         ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();

        if (executionLog.isEmpty()) {
            System.out.println("  [!] Execute o algoritmo primeiro (opção 4 do menu).");
            return;
        }

        for (String logLine : executionLog) {
            System.out.println("  " + logLine);
        }
    }

    /**
     * Exibe no console o resultado final da cobertura encontrada.
     */
    public void displayResult() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║              RESULTADO - VERTEX COVER                ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");

        if (coverResult == null || coverResult.isEmpty()) {
            System.out.println("\n  [!] Nenhuma cobertura calculada. Execute o algoritmo primeiro.");
            return;
        }

        System.out.println();
        System.out.println("  ┌─────────────────────────────────────────────────────┐");
        System.out.printf( "  │  Tamanho da cobertura:  %-28d│%n", coverResult.size());
        System.out.printf( "  │  Total de vértices:     %-28d│%n", graph.getVertexCount());
        System.out.printf( "  │  Total de arestas:      %-28d│%n", graph.getEdgeCount());
        System.out.printf( "  │  Tempo de execução:     %-28s│%n", executionTimeMs + " ms");
        System.out.println("  └─────────────────────────────────────────────────────┘");

        System.out.println("\n  ── VÉRTICES NA COBERTURA ────────────────────────────────");
        List<String> sortedCover = new ArrayList<>(coverResult);
        java.util.Collections.sort(sortedCover);

        for (int i = 0; i < sortedCover.size(); i++) {
            System.out.printf("  │  [%02d] %-48s│%n", i + 1, sortedCover.get(i));
        }
        System.out.println("  ─────────────────────────────────────────────────────────");

        // Verificação de cobertura
        System.out.println("\n  ── VERIFICAÇÃO DA COBERTURA ─────────────────────────────");
        boolean valid = verifyCover();
        if (valid) {
            System.out.println("  │  [✓] COBERTURA VÁLIDA: todas as arestas estão cobertas!");
        } else {
            System.out.println("  │  [✗] COBERTURA INVÁLIDA: existem arestas não cobertas.");
        }
        System.out.println("  ─────────────────────────────────────────────────────────");
    }

    /**
     * Exibe análise detalhada da complexidade computacional do algoritmo.
     */
    public void displayComplexityAnalysis() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║         ANÁLISE DE COMPLEXIDADE COMPUTACIONAL        ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  ┌─────────────────────────────────────────────────────┐");
        System.out.println("  │  PROBLEMA: VERTEX COVER                             │");
        System.out.println("  │  CLASSE: NP-Completo                                │");
        System.out.println("  └─────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("  O que significa NP-Completo?");
        System.out.println("  ─────────────────────────────────────────────────────────");
        System.out.println("  │ • NP = \"Nondeterministic Polynomial time\"             ");
        System.out.println("  │ • Não se conhece algoritmo EXATO em tempo polinomial  ");
        System.out.println("  │ • Uma solução pode ser VERIFICADA em tempo O(V × E)   ");
        System.out.println("  │ • Solução ótima exata requer explorar 2^V subconjuntos");
        System.out.println("  │ • Vertex Cover foi um dos 21 problemas NP-C originais ");
        System.out.println("  │   (Karp, 1972)                                        ");
        System.out.println();
        System.out.println("  ─────────────────────────────────────────────────────────");
        System.out.println("  ALGORITMO IMPLEMENTADO: Greedy 2-Approximation           ");
        System.out.println("  ─────────────────────────────────────────────────────────");
        System.out.println();
        System.out.println("  Complexidade de TEMPO:  O(V + E)");
        System.out.println("  ┌────────────────────────────────────────────────────────┐");
        System.out.println("  │  Operação                        │ Complexidade         │");
        System.out.println("  ├──────────────────────────────────┼──────────────────────┤");
        System.out.println("  │  Copiar lista de arestas         │ O(E)                 │");
        System.out.println("  │  Selecionar aresta (get(0))      │ O(1)                 │");
        System.out.println("  │  Adicionar vértice ao cover      │ O(1) amortizado      │");
        System.out.println("  │  Remover arestas incidentes      │ O(E) por varredura   │");
        System.out.println("  │  Iterações do loop principal     │ O(E) no total        │");
        System.out.println("  ├──────────────────────────────────┼──────────────────────┤");
        System.out.println("  │  TOTAL                           │ O(V + E)             │");
        System.out.println("  └────────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("  Complexidade de ESPAÇO: O(V + E)");
        System.out.println("  ┌────────────────────────────────────────────────────────┐");
        System.out.println("  │  Estrutura                       │ Complexidade         │");
        System.out.println("  ├──────────────────────────────────┼──────────────────────┤");
        System.out.println("  │  Grafo (lista de adjacência)     │ O(V + E)             │");
        System.out.println("  │  Cópia das arestas (work list)   │ O(E)                 │");
        System.out.println("  │  Conjunto da cobertura           │ O(V)                 │");
        System.out.println("  │  Log de execução                 │ O(E) linhas          │");
        System.out.println("  ├──────────────────────────────────┼──────────────────────┤");
        System.out.println("  │  TOTAL                           │ O(V + E)             │");
        System.out.println("  └────────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("  GARANTIA DE APROXIMAÇÃO:");
        System.out.println("  ─────────────────────────────────────────────────────────");
        System.out.println("  │ • Razão de aproximação: 2 (fator 2-aproximado)          ");
        System.out.println("  │ • Resultado ≤ 2 × solução ótima (OPT)                  ");
        System.out.println("  │ • Prova: cada aresta selecionada contribui 2 vértices,  ");
        System.out.println("  │   e nenhum vértice cobre mais de uma aresta selecionada.");
        System.out.println("  │ • Melhor razão de aproximação conhecida para VC         ");
        System.out.println("  │   (assumindo P ≠ NP, não é possível fazer melhor que   ");
        System.out.println("  │    1.3606 × OPT — resultado de Dinur & Safra, 2005)     ");
        System.out.println();

        // Exibir dados reais do grafo carregado
        System.out.println("  DADOS DO GRAFO ATUAL:");
        System.out.println("  ─────────────────────────────────────────────────────────");
        System.out.printf( "  │  Vértices (V):          %d%n", graph.getVertexCount());
        System.out.printf( "  │  Arestas  (E):          %d%n", graph.getEdgeCount());
        System.out.printf( "  │  Tamanho da Cobertura:  %d%n",
                (coverResult != null ? coverResult.size() : 0));
        if (graph.getVertexCount() > 0) {
            System.out.printf("  │  Força Bruta estimada:  2^%d ≈ %.2e subconjuntos%n",
                    graph.getVertexCount(),
                    Math.pow(2, graph.getVertexCount()));
        }
        System.out.println("  ─────────────────────────────────────────────────────────");
    }

    // =========================================================================
    // MÉTODOS AUXILIARES INTERNOS
    // =========================================================================

    /**
     * Verifica se a cobertura encontrada é válida (cobre todas as arestas).
     * Percorre todas as arestas e verifica se pelo menos um endpoint está na cobertura.
     *
     * Complexidade: O(E)
     *
     * @return true se a cobertura é válida
     */
    private boolean verifyCover() {
        for (Edge e : graph.getEdges()) {
            if (!coverResult.contains(e.getSource()) && !coverResult.contains(e.getDestination())) {
                return false; // Aresta não coberta encontrada
            }
        }
        return true;
    }

    /**
     * Retorna o resultado atual da cobertura (pode ser null se não executado).
     *
     * @return Conjunto de vértices da cobertura
     */
    public Set<String> getCoverResult() {
        return coverResult;
    }

    /**
     * Indica se o algoritmo foi executado e produziu resultado.
     *
     * @return true se a cobertura foi calculada
     */
    public boolean hasSolution() {
        return coverResult != null && !coverResult.isEmpty();
    }
}
