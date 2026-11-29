package org.colecoes.apresentacao;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.Scanner;

import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.dominio.floresta.ConfiguracaoIncendio;
import org.colecoes.persistencia.LeitorFloresta;
import org.colecoes.servico.SimuladorIncendio;
import org.colecoes.biblioteca.grafo.ComponentesConexas;
import org.colecoes.biblioteca.grafo.Grafo;
import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;

public class ProgramaGrafo {
    private static final Path DIRETORIO_DADOS = Path.of("src", "main", "java", "org", "colecoes", "incendio");
    private final Scanner scanner;
    private Grafo<ArvoreFlorestal> grafo;

    public ProgramaGrafo(Scanner scanner) {
        this.scanner = scanner;
        grafo = new Grafo<>(Comparator.comparing(ArvoreFlorestal::getIdentificador));
    }

    public void executar() {
        System.out.println("Floresta criada como grafo não direcionado. Identifique as árvores por texto (ex.: A, B, C).");
        while (true) {
            exibirMenu();
            if (!scanner.hasNextLine()) return;
            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1" -> adicionarVertice();
                case "2" -> adicionarAresta();
                case "3" -> listarConexoes();
                case "4" -> consultarVizinhos();
                case "5" -> caminharEmLargura();
                case "6" -> System.out.println("Grupos conectados: " + ComponentesConexas.agrupar(grafo));
                case "7" -> exibirMatrizAdjacencia();
                case "8" -> simularIncendio();
                case "9" -> carregarFloresta();
                case "10" -> exibirEstados();
                case "0" -> {
                    System.out.println("Quantidade atual de vértices: " + grafo.quantidadeVertices());
                    return;
                }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private void exibirMenu() {
        System.out.println("Escolha uma opção do grafo:");
        System.out.println("1 - Adicionar vértice (nó)");
        System.out.println("2 - Adicionar ou atualizar aresta");
        System.out.println("3 - Listar vértices, conexões e pesos");
        System.out.println("4 - Consultar vizinhos de um vértice");
        System.out.println("5 - Caminhamento em largura (BFS)");
        System.out.println("6 - Mostrar grupos conectados");
        System.out.println("7 - Mostrar matriz de adjacência");
        System.out.println("8 - Simular incêndio florestal");
        System.out.println("9 - Carregar floresta de um arquivo");
        System.out.println("10 - Mostrar estados das árvores");
        System.out.println("0 - Sair");
    }

    private void adicionarVertice() {
        System.out.println("Digite o identificador do vértice:");
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            System.out.println("O identificador não pode ser vazio.");
        } else if (grafo.adicionarVertice(new ArvoreFlorestal(valor))) {
            System.out.println("Vértice adicionado: " + valor);
        } else {
            System.out.println("Já existe um vértice com esse identificador.");
        }
    }

    private void adicionarAresta() {
        System.out.println("Digite o identificador do vértice de origem:");
        String origem = scanner.nextLine().trim();
        System.out.println("Digite o identificador do vértice de destino:");
        String destino = scanner.nextLine().trim();
        System.out.println("Digite a distância da conexão em metros, maior que zero (ex.: 10 ou 2,5):");
        String entradaPeso = scanner.nextLine().trim();
        try {
            float peso = Float.parseFloat(entradaPeso.replace(',', '.'));
            if (!Float.isFinite(peso) || peso <= 0) {
                throw new IllegalArgumentException("A distância deve ser positiva e finita.");
            }
            ArvoreFlorestal chaveOrigem = chave(origem), chaveDestino = chave(destino);
            if (grafo.adicionarAresta(chaveOrigem, chaveDestino, peso)) {
                System.out.println("Conexão criada ou atualizada: " + grafo.pesquisarAresta(chaveOrigem, chaveDestino));
            } else {
                System.out.println("Origem ou destino não encontrado. Cadastre os dois vértices antes de criar a aresta.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Peso inválido. Digite um número (ex.: 2,5).");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Uma chave temporária pesquisa a árvore pelo identificador, sem alterar seu estado. */
    private ArvoreFlorestal chave(String identificador) {
        return identificador.isBlank() ? null : new ArvoreFlorestal(identificador);
    }

    private void carregarFloresta() {
        if (!Files.isDirectory(DIRETORIO_DADOS)) {
            System.out.println("Diretório de dados não encontrado: " + DIRETORIO_DADOS);
            return;
        }
        try {
            ListaEncadeada<Path> arquivos = new ListaEncadeada<>(Comparator.comparing(
                    arquivo -> arquivo.getFileName().toString(), String.CASE_INSENSITIVE_ORDER), true);
            try (DirectoryStream<Path> diretorio = Files.newDirectoryStream(DIRETORIO_DADOS)) {
                for (Path arquivo : diretorio) {
                    if (Files.isRegularFile(arquivo)
                            && arquivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                        arquivos.adicionar(arquivo);
                    }
                }
            }
            if (arquivos.estaVazia()) {
                System.out.println("Nenhum arquivo .txt encontrado em " + DIRETORIO_DADOS + ".");
                return;
            }
            while (true) {
                System.out.println("Escolha um arquivo de " + DIRETORIO_DADOS + ":");
                int numero = 1;
                for (Path arquivo : arquivos) System.out.println(numero++ + " - " + arquivo.getFileName());
                System.out.println("0 - Voltar");
                if (!scanner.hasNextLine()) return;
                String opcao = scanner.nextLine().trim();
                // Os números são resolvidos pela lista para aceitar novos arquivos sem alterar os cases.
                switch (opcao) {
                    case "0" -> { return; }
                    default -> {
                        int selecionado;
                        try {
                            selecionado = Integer.parseInt(opcao);
                        } catch (NumberFormatException e) {
                            System.out.println("Opção inválida. Escolha o número de um arquivo.");
                            continue;
                        }
                        if (selecionado < 1 || selecionado >= numero) {
                            System.out.println("Opção inválida. Escolha o número de um arquivo.");
                            continue;
                        }
                        Grafo<ArvoreFlorestal> novaFloresta = new LeitorFloresta().carregar(arquivos.get(selecionado - 1));
                        // Só substitui a floresta depois da validação completa do arquivo.
                        grafo = novaFloresta;
                        System.out.println("Floresta carregada com sucesso: " + grafo.quantidadeVertices() + " árvores.");
                        return;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Não foi possível carregar a floresta: " + e.getMessage());
            System.out.println("A floresta atual foi mantida.");
        }
    }

    private void exibirEstados() {
        if (grafo.quantidadeVertices() == 0) {
            System.out.println("O grafo está vazio.");
            return;
        }
        for (int i = 0; i < grafo.quantidadeVertices(); i++) {
            ArvoreFlorestal arvore = grafo.getVertice(i).getValor();
            System.out.println(arvore.getIdentificador() + " | Estado: " + arvore.getEstado()
                    + " | Protegida: " + (arvore.isProtegida() ? "sim" : "não"));
        }
    }

    private void listarConexoes() {
        if (grafo.quantidadeVertices() == 0) {
            System.out.println("O grafo está vazio.");
            return;
        }
        for (int i = 0; i < grafo.quantidadeVertices(); i++) {
            exibirVizinhos(i);
        }
    }

    private void exibirMatrizAdjacencia() {
        int n = grafo.quantidadeVertices();
        if (n == 0) {
            System.out.println("O grafo está vazio.");
            return;
        }
        int largura = 1;
        for (int i = 0; i < n; i++) {
            largura = Math.max(largura, grafo.getVertice(i).getValor().getIdentificador().length());
            for (int j = 0; j < n; j++) {
                largura = Math.max(largura, pesoComoTexto(i, j).length());
            }
        }
        String formato = "%" + (largura + 2) + "s";
        System.out.println("Matriz de adjacência (0 = sem conexão):");
        System.out.printf(formato, "");
        for (int i = 0; i < n; i++) System.out.printf(formato, grafo.getVertice(i).getValor());
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf(formato, grafo.getVertice(i).getValor());
            for (int j = 0; j < n; j++) System.out.printf(formato, pesoComoTexto(i, j));
            System.out.println();
        }
    }

    private String pesoComoTexto(int origem, int destino) {
        return grafo.temAresta(origem, destino)
                ? Float.toString(grafo.getPesoAresta(origem, destino)) : "0";
    }

    private void consultarVizinhos() {
        System.out.println("Digite o identificador do vértice a consultar:");
        String valor = scanner.nextLine().trim();
        int indice = grafo.indiceDoVertice(chave(valor));
        if (indice == -1) System.out.println("Vértice não encontrado.");
        else exibirVizinhos(indice);
    }

    private void exibirVizinhos(int indice) {
        System.out.println("Conexões de " + grafo.getVertice(indice).getValor() + ":");
        boolean temVizinho = false;
        for (int vizinho = 0; vizinho < grafo.quantidadeVertices(); vizinho++) {
            if (grafo.temAresta(indice, vizinho)) {
                System.out.println("  -> " + grafo.getVertice(vizinho).getValor()
                        + " (peso: " + grafo.getPesoAresta(indice, vizinho) + ")");
                temVizinho = true;
            }
        }
        if (!temVizinho) System.out.println("  Sem conexões (vértice isolado).");
    }

    private void caminharEmLargura() {
        System.out.println("Digite a origem da BFS ou pressione Enter para percorrer todo o grafo:");
        String origem = scanner.nextLine().trim();
        if (origem.isEmpty()) {
            System.out.println("BFS: " + grafo.caminharEmLargura());
        } else if (grafo.pesquisarVertice(chave(origem)) == null) {
            System.out.println("Vértice não encontrado.");
        } else {
            ArvoreFlorestal chaveOrigem = chave(origem);
            System.out.println("BFS: " + grafo.caminharEmLargura(chaveOrigem));
            int[] distancias = grafo.distanciasEmLargura(chaveOrigem);
            System.out.println("Distâncias a partir de " + origem + " (número de conexões):");
            for (int i = 0; i < distancias.length; i++) {
                System.out.println("  " + grafo.getVertice(i).getValor() + ": "
                        + (distancias[i] == -1 ? "inalcançável (-1)" : Integer.toString(distancias[i])));
            }
        }
    }

    /** Lê um percentual de 0 a 100; -1 indica uma entrada inválida. */
    private double lerPercentual(String mensagem) {
        System.out.println(mensagem);
        try {
            double percentual = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            if (!(percentual >= 0 && percentual <= 100)) return -1;
            return percentual;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double lerProbabilidade(String mensagem) {
        double percentual = lerPercentual(mensagem);
        return percentual == -1 ? -1 : percentual / 100.0;
    }

    /** Lê um número inteiro não negativo; -1 se for inválido. */
    private int lerInteiro(String mensagem) {
        System.out.println(mensagem);
        try {
            int valor = Integer.parseInt(scanner.nextLine().trim());
            return valor < 0 ? -1 : valor;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** A interface coleta parâmetros e exibe resultados; o serviço executa as regras. */
    private void simularIncendio() {
        if (grafo.quantidadeVertices() == 0) {
            System.out.println("O grafo está vazio. Cadastre as árvores antes de simular.");
            return;
        }

        System.out.println("Digite o identificador da árvore onde o incêndio começa:");
        int foco = grafo.indiceDoVertice(chave(scanner.nextLine().trim()));
        if (foco == -1) {
            System.out.println("Vértice não encontrado.");
            return;
        }

        System.out.println("Digite o limite de distância em metros entre duas árvores (ex.: 100):");
        float distanciaLimite;
        try {
            distanciaLimite = Float.parseFloat(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("O limite de distância deve ser um número maior ou igual a zero.");
            return;
        }
        if (!Float.isFinite(distanciaLimite) || distanciaLimite < 0) {
            System.out.println("O limite de distância deve ser finito e maior ou igual a zero.");
            return;
        }
        double probabilidadeX = lerProbabilidade("Digite a probabilidade em % para distâncias até o limite, inclusive:");
        double probabilidadeY = lerProbabilidade("Digite a probabilidade em % para distâncias acima do limite:");
        if (probabilidadeX == -1 || probabilidadeY == -1) {
            System.out.println("As probabilidades devem ser números entre 0 e 100.");
            return;
        }
        double percentualGatilho = lerPercentual("Digite o percentual de árvores QUEIMADAS para disparar a proteção (0 a 100):");
        if (percentualGatilho == -1) {
            System.out.println("O percentual do gatilho deve estar entre 0 e 100.");
            return;
        }
        int rodadas = lerInteiro("Digite a quantidade máxima de rodadas:");
        if (rodadas <= 0) {
            System.out.println("A quantidade de rodadas deve ser um inteiro maior que zero.");
            return;
        }

        System.out.println("Digite uma semente (número) para repetir a simulação ou Enter para aleatória:");
        String entradaSemente = scanner.nextLine().trim();
        long semente;
        try {
            semente = entradaSemente.isEmpty() ? System.nanoTime() : Long.parseLong(entradaSemente);
        } catch (NumberFormatException e) {
            System.out.println("Semente inválida. Simulação cancelada.");
            return;
        }
        try {
            ConfiguracaoIncendio configuracao = new ConfiguracaoIncendio(
                    distanciaLimite, probabilidadeX, probabilidadeY, rodadas, semente, percentualGatilho);
            SimuladorIncendio simulador = new SimuladorIncendio(grafo, foco, configuracao);
            System.out.println("Semente da simulação: " + configuracao.getSemente());
            executarMenuSimulacao(simulador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Não foi possível executar a simulação: " + e.getMessage());
        }
    }

    private void executarMenuSimulacao(SimuladorIncendio simulador) {
        exibirSituacaoSimulacao(simulador);
        while (true) {
            System.out.println("Escolha uma opção da simulação:");
            System.out.println("1 - Próxima rodada");
            System.out.println("2 - Consultar estados e proteção");
            System.out.println("3 - Reiniciar com o mesmo foco, configuração e semente");
            System.out.println("0 - Voltar ao menu da floresta");
            if (!scanner.hasNextLine()) return;
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    if (simulador.concluida()) {
                        System.out.println("A simulação já terminou. Use 3 para reiniciar ou 0 para voltar.");
                    } else {
                        simulador.avancarRodada();
                        exibirSituacaoSimulacao(simulador);
                    }
                }
                case "2" -> exibirSituacaoSimulacao(simulador);
                case "3" -> {
                    simulador.reiniciar();
                    System.out.println("Simulação reiniciada com a mesma semente.");
                    exibirSituacaoSimulacao(simulador);
                }
                case "0" -> {
                    System.out.println("Execução encerrada. Uma nova simulação reiniciará os estados da floresta.");
                    return;
                }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private void exibirSituacaoSimulacao(SimuladorIncendio simulador) {
        System.out.println(simulador.resumo());
        exibirEstados();
        if (simulador.isPreservacaoAcionada()) {
            System.out.printf("Gatilho acionado na rodada %d: %.2f%% de árvores queimadas.%n",
                    simulador.getRodadaPreservacao(), simulador.getPercentualNoAcionamento());
            int numero = 1;
            for (ListaEncadeada<ArvoreFlorestal> grupo : simulador.getGruposCandidatos()) {
                System.out.println("Grupo candidato no acionamento " + numero++ + ": " + grupo);
            }
            ListaEncadeada<ArvoreFlorestal> area = simulador.getAreaProtegida();
            if (area.estaVazia()) {
                System.out.println("Não havia árvores preservadas disponíveis para proteger no acionamento.");
            } else {
                System.out.println("Área protegida até reiniciar: " + area);
                System.out.println("Árvores na área protegida: " + area.quantidadeNos());
            }
        } else {
            System.out.printf("Aguardando gatilho de %.2f%% de árvores queimadas. Atual: %.2f%%.%n",
                    simulador.getConfiguracao().getPercentualGatilho(), simulador.getPercentualQueimadas());
        }
        if (simulador.concluida()) {
            if (simulador.temFocosAtivos()) {
                System.out.println("Limite de rodadas atingido. Ainda existem árvores em chamas.");
            } else {
                System.out.println("Incêndio encerrado: não existem árvores em chamas.");
            }
        }
    }
}
