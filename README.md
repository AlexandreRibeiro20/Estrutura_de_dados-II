# War Room — Vertex Cover em Java

Sistema completo em Java para resolver o problema de **Vertex Cover (Cobertura de Vértices)** em grafos, aplicado ao contexto de análise de redes de infraestrutura crítica após um ataque cibernético.

## 📌 Contexto

Uma empresa de infraestrutura crítica sofreu um ataque cibernético e montou um **War Room** para analisar sua rede de comunicação. O sistema encontra o menor conjunto de vértices capaz de cobrir todas as arestas do grafo.

## 📁 Estrutura do Projeto

```
trabalho-estrutura/
├── Edge.java              # Representa uma aresta (conexão entre dispositivos)
├── Graph.java             # Grafo não-direcionado (HashMap + ArrayList)
├── VertexCoverSolver.java # Algoritmo Greedy 2-Approximation
├── Main.java              # Interface de console com menu interativo
├── executar.bat           # Script Windows para compilar e executar
└── README.md
```

## 🚀 Como Executar

### Opção 1 — Script automático (Windows)
```
Duplo clique em executar.bat
```

### Opção 2 — Terminal (cmd ou PowerShell)
```cmd
javac Edge.java Graph.java VertexCoverSolver.java Main.java
java "-Dfile.encoding=UTF-8" Main
```

**Requisito:** Java JDK 11 ou superior instalado.

## 🎮 Funcionalidades do Menu

| Opção | Funcionalidade |
|-------|---------------|
| `1` | Adicionar vértice (dispositivo de rede) |
| `2` | Adicionar aresta (conexão entre dispositivos) |
| `3` | Exibir grafo completo (lista de adjacência) |
| `4` | Executar algoritmo Vertex Cover (passo a passo) |
| `5` | Exibir resultado da cobertura com verificação |
| `6` | Mostrar análise de complexidade computacional |
| `7` | Carregar exemplo automático (12 dispositivos, 14 conexões) |
| `0` | Encerrar o sistema |

## 🧠 Algoritmo Implementado

**Greedy 2-Approximation para Vertex Cover:**

```
Enquanto existirem arestas não cobertas:
  1. Selecionar uma aresta (u, v)
  2. Adicionar u e v à cobertura
  3. Remover todas as arestas incidentes em u ou v
```

### Complexidade

| Tipo | Complexidade |
|------|-------------|
| Tempo | O(V + E) |
| Espaço | O(V + E) |
| Aproximação | ≤ 2 × OPT |

## 📊 Classificação do Problema

- **Vertex Cover** pertence à classe **NP-Completo**
- A solução ótima exata exigiria explorar **2^V subconjuntos**
- O algoritmo implementado garante resultado **≤ 2× a solução ótima**
- Melhor razão de aproximação conhecida para VC (Dinur & Safra, 2005)

## 🏗️ Estrutura de Dados

- **HashMap** para lista de adjacência: acesso O(1) por vértice  
- **ArrayList** para lista de vizinhos e lista global de arestas  
- **HashSet** para o conjunto de cobertura: inserção/busca O(1)

## 📋 Exemplo de Saída

```
Tamanho da cobertura:  10 vértices
Total de vértices:     12
Total de arestas:      14
Cobertura VÁLIDA ✓ — todas as arestas cobertas
```
