import java.util.Scanner;

/**
 * Classe Main - Ponto de entrada do sistema War Room de Vertex Cover.
 *
 * Fornece uma interface de console interativa com menu completo para:
 *   - Gerenciar o grafo da rede (adicionar vértices e arestas)
 *   - Exibir a estrutura do grafo
 *   - Executar o algoritmo de Vertex Cover
 *   - Visualizar resultados e análise de complexidade
 *   - Carregar exemplo automático de rede para teste rápido
 *
 * Contexto: War Room de cibersegurança para análise de rede crítica.
 */
public class Main {

    // Scanner global para leitura de entradas do usuário
    private static final Scanner scanner = new Scanner(System.in);

    // Grafo da rede (instância global da sessão)
    private static Graph graph = new Graph();

    // Solver de Vertex Cover (reaproveitado para manter histórico de execução)
    private static VertexCoverSolver solver = new VertexCoverSolver(graph);

    // Flag para controlar se o solver precisa ser reinicializado após mudanças no grafo
    private static boolean graphModified = true;

    /**
     * Método principal - inicializa o sistema e entra no loop do menu.
     *
     * @param args Argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        exibirBanner();
        pausar();

        boolean executando = true;
        while (executando) {
            exibirMenu();
            int opcao = lerOpcao();

            switch (opcao) {
                case 1 -> adicionarVertice();
                case 2 -> adicionarAresta();
                case 3 -> exibirGrafo();
                case 4 -> executarAlgoritmo();
                case 5 -> exibirResultado();
                case 6 -> exibirComplexidade();
                case 7 -> carregarExemplo();
                case 0 -> {
                    encerrar();
                    executando = false;
                }
                default -> System.out.println("\n  [!] Opção inválida. Digite um número entre 0 e 7.");
            }

            if (executando && opcao != 0) {
                System.out.println();
                System.out.print("  Pressione ENTER para continuar...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    // =========================================================================
    // OPÇÕES DO MENU
    // =========================================================================

    /**
     * Opção 1: Adicionar vértice ao grafo.
     * Lê o identificador do vértice, valida e insere no grafo.
     */
    private static void adicionarVertice() {
        System.out.println();
        System.out.println("  ═══════════════════════════════════════════");
        System.out.println("  ▶  ADICIONAR VÉRTICE (Dispositivo de Rede)");
        System.out.println("  ═══════════════════════════════════════════");
        System.out.println();
        System.out.println("  Digite o identificador do dispositivo.");
        System.out.println("  Exemplos: Servidor-A, Roteador-01, Estacao-B");
        System.out.println();
        System.out.print("  Identificador: ");
        String vertice = scanner.nextLine().trim();

        // Validação: não aceitar identificadores vazios
        if (vertice.isEmpty()) {
            System.out.println("\n  [!] Identificador não pode ser vazio.");
            return;
        }

        // Tentar adicionar no grafo
        boolean adicionado = graph.addVertex(vertice);
        if (adicionado) {
            System.out.printf("%n  [✓] Dispositivo \"%s\" adicionado com sucesso!%n", vertice);
            System.out.printf("  Total de dispositivos na rede: %d%n", graph.getVertexCount());
            graphModified = true; // Marcar que o grafo foi modificado
        } else {
            System.out.printf("%n  [!] Dispositivo \"%s\" já existe na rede.%n", vertice);
        }
    }

    /**
     * Opção 2: Adicionar aresta ao grafo.
     * Lê os dois vértices, valida a entrada e insere a aresta.
     */
    private static void adicionarAresta() {
        System.out.println();
        System.out.println("  ════════════════════════════════════════════");
        System.out.println("  ▶  ADICIONAR ARESTA (Conexão entre Dispositivos)");
        System.out.println("  ════════════════════════════════════════════");

        // Verificar se há vértices suficientes
        if (graph.getVertexCount() < 2) {
            System.out.println("\n  [!] É necessário pelo menos 2 dispositivos na rede.");
            System.out.println("  [!] Use a opção 1 para adicionar dispositivos primeiro.");
            return;
        }

        // Exibir vértices disponíveis para referência
        System.out.println("\n  Dispositivos disponíveis na rede:");
        java.util.List<String> vertices = new java.util.ArrayList<>(graph.getVertices());
        java.util.Collections.sort(vertices);
        for (String v : vertices) {
            System.out.printf("    • %s%n", v);
        }

        System.out.println();
        System.out.print("  Dispositivo ORIGEM:  ");
        String origem = scanner.nextLine().trim();

        System.out.print("  Dispositivo DESTINO: ");
        String destino = scanner.nextLine().trim();

        // Validação de entradas vazias
        if (origem.isEmpty() || destino.isEmpty()) {
            System.out.println("\n  [!] Os identificadores não podem ser vazios.");
            return;
        }

        // Tentar adicionar aresta e tratar erros
        int resultado = graph.addEdge(origem, destino);
        switch (resultado) {
            case 0 -> {
                System.out.printf("%n  [✓] Conexão %s adicionada com sucesso!%n",
                        new Edge(origem, destino));
                System.out.printf("  Total de conexões na rede: %d%n", graph.getEdgeCount());
                graphModified = true;
            }
            case 1 -> {
                System.out.println("\n  [!] Um ou ambos os dispositivos não existem na rede.");
                System.out.println("  [!] Verifique os identificadores e tente novamente.");
            }
            case 2 -> System.out.println("\n  [!] Não é possível conectar um dispositivo a si mesmo (self-loop).");
            case 3 -> System.out.printf("%n  [!] A conexão entre \"%s\" e \"%s\" já existe.%n", origem, destino);
        }
    }

    /**
     * Opção 3: Exibir a estrutura atual do grafo.
     */
    private static void exibirGrafo() {
        if (graph.isEmpty()) {
            System.out.println("\n  [!] A rede está vazia. Adicione dispositivos e conexões.");
            return;
        }
        graph.display();
    }

    /**
     * Opção 4: Executar o algoritmo de Vertex Cover.
     * Recria o solver se o grafo foi modificado desde a última execução.
     */
    private static void executarAlgoritmo() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║         EXECUTANDO ALGORITMO VERTEX COVER            ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");

        if (graph.isEmpty()) {
            System.out.println("\n  [!] A rede está vazia. Adicione dispositivos e conexões.");
            return;
        }

        if (!graph.hasEdges()) {
            System.out.println("\n  [!] Nenhuma conexão (aresta) na rede.");
            System.out.println("  [!] Adicione conexões antes de executar o algoritmo.");
            return;
        }

        // Recriar solver se o grafo foi modificado
        if (graphModified) {
            solver = new VertexCoverSolver(graph);
            graphModified = false;
        }

        System.out.println("\n  Processando rede... aguarde.");

        // Executar algoritmo
        solver.solve();

        // Exibir log de execução e resultado resumido
        solver.displayExecutionLog();
        System.out.println();
        System.out.println("  [✓] Algoritmo concluído! Use a opção 5 para ver o resultado completo.");
    }

    /**
     * Opção 5: Exibir resultado completo da cobertura.
     */
    private static void exibirResultado() {
        if (!solver.hasSolution()) {
            System.out.println("\n  [!] Nenhum resultado disponível.");
            System.out.println("  [!] Execute o algoritmo primeiro (opção 4).");
            return;
        }
        solver.displayResult();
    }

    /**
     * Opção 6: Exibir análise de complexidade computacional.
     */
    private static void exibirComplexidade() {
        solver.displayComplexityAnalysis();
    }

    /**
     * Opção 7: Carregar exemplo automático de rede (War Room scenario).
     * Popula o grafo com uma topologia de rede representativa para testes rápidos.
     *
     * Topologia carregada:
     *
     *   Firewall-Central ──── Roteador-Norte ──── Servidor-DB
     *        │                      │
     *   Switch-DMZ           Roteador-Sul ──── Estacao-RH
     *        │                      │
     *   Servidor-Web         Switch-Interno ──── Workstation-01
     *        │                                       │
     *   Estacao-TI ─────────────────────────────── Servidor-Backup
     */
    private static void carregarExemplo() {
        System.out.println();
        System.out.println("  ════════════════════════════════════════════════════════");
        System.out.println("  ▶  CARREGANDO EXEMPLO: Rede Corporativa Crítica         ");
        System.out.println("  ════════════════════════════════════════════════════════");
        System.out.println();

        // Confirmar com usuário caso já haja dados
        if (!graph.isEmpty()) {
            System.out.println("  [!] ATENÇÃO: O grafo atual será substituído pelo exemplo.");
            System.out.print("  [?] Deseja continuar? (s/n): ");
            String confirmacao = scanner.nextLine().trim().toLowerCase();
            if (!confirmacao.equals("s") && !confirmacao.equals("sim")) {
                System.out.println("\n  [×] Operação cancelada.");
                return;
            }
            // Reiniciar grafo
            graph = new Graph();
        }

        System.out.println("  Criando topologia de rede corporativa...");

        // ── VÉRTICES (Dispositivos da Rede) ───────────────────────────────────
        String[] dispositivos = {
            "Firewall-Central",
            "Roteador-Norte",
            "Roteador-Sul",
            "Switch-DMZ",
            "Switch-Interno",
            "Servidor-Web",
            "Servidor-DB",
            "Servidor-Backup",
            "Estacao-TI",
            "Estacao-RH",
            "Workstation-01",
            "Workstation-02"
        };

        for (String d : dispositivos) {
            graph.addVertex(d);
            System.out.printf("  [+] Dispositivo adicionado: %s%n", d);
        }

        System.out.println();

        // ── ARESTAS (Conexões entre dispositivos) ─────────────────────────────
        String[][] conexoes = {
            {"Firewall-Central", "Roteador-Norte"},
            {"Firewall-Central", "Switch-DMZ"},
            {"Firewall-Central", "Roteador-Sul"},
            {"Roteador-Norte",  "Servidor-DB"},
            {"Roteador-Norte",  "Roteador-Sul"},
            {"Switch-DMZ",      "Servidor-Web"},
            {"Switch-DMZ",      "Estacao-TI"},
            {"Roteador-Sul",    "Estacao-RH"},
            {"Roteador-Sul",    "Switch-Interno"},
            {"Switch-Interno",  "Workstation-01"},
            {"Switch-Interno",  "Workstation-02"},
            {"Servidor-Web",    "Servidor-DB"},
            {"Workstation-01",  "Servidor-Backup"},
            {"Estacao-TI",      "Servidor-Backup"}
        };

        for (String[] c : conexoes) {
            graph.addEdge(c[0], c[1]);
            System.out.printf("  [~] Conexão estabelecida: (%s -- %s)%n", c[0], c[1]);
        }

        // Atualizar solver com novo grafo
        solver = new VertexCoverSolver(graph);
        graphModified = false;

        System.out.println();
        System.out.printf("  [✓] Rede carregada: %d dispositivos, %d conexões%n",
                graph.getVertexCount(), graph.getEdgeCount());
        System.out.println("  [✓] Execute a opção 4 para analisar a cobertura de vértices!");
    }

    /**
     * Opção 0: Encerrar o sistema com mensagem de despedida.
     */
    private static void encerrar() {
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                       ║");
        System.out.println("  ║   War Room encerrado. Rede protegida. Boa missão!     ║");
        System.out.println("  ║                                                       ║");
        System.out.println("  ╚═══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE INTERFACE
    // =========================================================================

    /**
     * Exibe o banner inicial do sistema War Room.
     */
    private static void exibirBanner() {
        limparTela();
        System.out.println();
        System.out.println("  ╔════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                            ║");
        System.out.println("  ║    ██╗    ██╗ █████╗ ██████╗     ██████╗  ██████╗  ██████╗║");
        System.out.println("  ║    ██║    ██║██╔══██╗██╔══██╗    ██╔══██╗██╔═══██╗██╔═══██╗");
        System.out.println("  ║    ██║ █╗ ██║███████║██████╔╝    ██████╔╝██║   ██║██║   ██║");
        System.out.println("  ║    ██║███╗██║██╔══██║██╔══██╗    ██╔══██╗██║   ██║██║   ██║");
        System.out.println("  ║    ╚███╔███╔╝██║  ██║██║  ██║    ██║  ██║╚██████╔╝╚██████╔╝");
        System.out.println("  ║     ╚══╝╚══╝ ╚═╝  ╚═╝╚═╝  ╚═╝    ╚═╝  ╚═╝ ╚═════╝  ╚═════╝ ║");
        System.out.println("  ║                                                            ║");
        System.out.println("  ╠════════════════════════════════════════════════════════════╣");
        System.out.println("  ║   Sistema de Análise: VERTEX COVER em Redes Críticas       ║");
        System.out.println("  ║   Contexto: Cibersegurança · Infraestrutura Crítica        ║");
        System.out.println("  ║   Algoritmo: Greedy 2-Approximation · O(V + E)             ║");
        System.out.println("  ╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  Bem-vindo ao War Room de Análise de Redes!");
        System.out.println("  Este sistema resolve o problema de Vertex Cover (NP-Completo)");
        System.out.println("  usando uma aproximação gulosa com garantia de qualidade 2×OPT.");
        System.out.println();
    }

    /**
     * Exibe o menu principal de opções.
     */
    private static void exibirMenu() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║           MENU PRINCIPAL - WAR ROOM          ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf( "  ║  Rede atual: %3d dispositivos, %3d conexões   ║%n",
                graph.getVertexCount(), graph.getEdgeCount());
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║                                              ║");
        System.out.println("  ║   [1] Adicionar Vértice (Dispositivo)        ║");
        System.out.println("  ║   [2] Adicionar Aresta  (Conexão)            ║");
        System.out.println("  ║   [3] Exibir Grafo da Rede                   ║");
        System.out.println("  ║   ─────────────────────────────────────────  ║");
        System.out.println("  ║   [4] Executar Algoritmo Vertex Cover         ║");
        System.out.println("  ║   [5] Exibir Resultado da Cobertura          ║");
        System.out.println("  ║   [6] Mostrar Análise de Complexidade        ║");
        System.out.println("  ║   ─────────────────────────────────────────  ║");
        System.out.println("  ║   [7] Carregar Exemplo Automático de Rede    ║");
        System.out.println("  ║   [0] Encerrar Sistema                       ║");
        System.out.println("  ║                                              ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.print("  Escolha uma opção: ");
    }

    /**
     * Lê e valida a opção do menu digitada pelo usuário.
     * Trata entradas não numéricas graciosamente.
     *
     * @return Número da opção selecionada, ou -1 se entrada inválida
     */
    private static int lerOpcao() {
        String entrada = scanner.nextLine().trim();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            return -1; // Retorna -1 para acionar o case default do switch
        }
    }

    /**
     * Aguarda o usuário pressionar ENTER para continuar.
     * Usado após o banner inicial.
     */
    private static void pausar() {
        System.out.print("  Pressione ENTER para entrar no sistema...");
        scanner.nextLine();
    }

    /**
     * Simula limpeza de tela imprimindo linhas em branco.
     * Compatível com todos os ambientes de terminal.
     */
    private static void limparTela() {
        for (int i = 0; i < 3; i++) {
            System.out.println();
        }
    }
}
