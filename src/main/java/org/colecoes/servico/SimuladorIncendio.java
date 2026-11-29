package org.colecoes.servico;

import java.util.Objects;
import java.util.Random;

import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.dominio.floresta.ConfiguracaoIncendio;
import org.colecoes.dominio.floresta.EstadoArvore;
import org.colecoes.dominio.floresta.ResumoRodada;
import org.colecoes.biblioteca.grafo.Grafo;
import org.colecoes.biblioteca.grafo.ComponentesConexas;
import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;

/** Motor do incêndio, independente do menu e de qualquer interface gráfica. */
public final class SimuladorIncendio {
    private final Grafo<ArvoreFlorestal> grafo;
    private final int foco;
    private final ConfiguracaoIncendio configuracao;
    private Random aleatorio;
    private int quantidadeArvores;
    private int rodada;
    private boolean preservacaoAcionada;
    private int rodadaPreservacao;
    private double percentualNoAcionamento;
    private ListaEncadeada<ListaEncadeada<ArvoreFlorestal>> gruposCandidatos;
    private ListaEncadeada<ArvoreFlorestal> areaProtegida;

    public SimuladorIncendio(Grafo<ArvoreFlorestal> grafo, int foco, ConfiguracaoIncendio configuracao) {
        this.grafo = Objects.requireNonNull(grafo, "A floresta não pode ser nula.");
        this.configuracao = Objects.requireNonNull(configuracao, "A configuração não pode ser nula.");
        this.foco = foco;
        reiniciar();
    }

    /** Restaura estados, proteções e sorteios, mantendo conexões e configuração. */
    public void reiniciar() {
        validarFloresta();
        quantidadeArvores = grafo.quantidadeVertices();
        for (int i = 0; i < quantidadeArvores; i++) grafo.getVertice(i).getValor().reiniciar();
        grafo.getVertice(foco).getValor().setEstado(EstadoArvore.EM_CHAMAS);
        rodada = 0;
        aleatorio = new Random(configuracao.getSemente());
        preservacaoAcionada = false;
        rodadaPreservacao = -1;
        percentualNoAcionamento = 0;
        gruposCandidatos = new ListaEncadeada<>();
        areaProtegida = new ListaEncadeada<>();
        atualizarPreservacao();
    }

    /**
     * A propagação custa O(V²), com O(V) de espaço auxiliar. A rodada do gatilho
     * acrescenta o custo do Union-Find, executado uma vez por reinício. Captura os
     * estados para que uma nova ignição só transmita na rodada seguinte.
     */
    public ResumoRodada avancarRodada() {
        verificarQuantidadeArvores();
        if (concluida()) throw new IllegalStateException("A simulação já terminou.");
        validarFloresta();
        EstadoArvore[] anteriores = new EstadoArvore[quantidadeArvores];
        boolean[] protegidas = new boolean[quantidadeArvores];
        boolean[] novasChamas = new boolean[quantidadeArvores];
        ListaEncadeada<Integer> frente = new ListaEncadeada<>();
        for (int i = 0; i < quantidadeArvores; i++) {
            ArvoreFlorestal arvore = grafo.getVertice(i).getValor();
            anteriores[i] = arvore.getEstado();
            protegidas[i] = arvore.isProtegida();
            if (anteriores[i] == EstadoArvore.EM_CHAMAS) frente.adicionar(i);
        }
        while (!frente.estaVazia()) {
            int origem = frente.removerPrimeiro();
            for (int destino = 0; destino < quantidadeArvores; destino++) {
                if (anteriores[destino] == EstadoArvore.PRESERVADA && !protegidas[destino]
                        && !novasChamas[destino] && grafo.temAresta(origem, destino)) {
                    double probabilidade = configuracao.probabilidadePara(grafo.getPesoAresta(origem, destino));
                    // Outro foco ainda pode tentar se este sorteio falhar.
                    if (aleatorio.nextDouble() < probabilidade) novasChamas[destino] = true;
                }
            }
        }
        // Só aplica as alterações depois de processar todos os focos anteriores.
        for (int i = 0; i < quantidadeArvores; i++) {
            if (anteriores[i] == EstadoArvore.EM_CHAMAS) {
                grafo.getVertice(i).getValor().setEstado(EstadoArvore.QUEIMADA);
            } else if (novasChamas[i]) {
                grafo.getVertice(i).getValor().setEstado(EstadoArvore.EM_CHAMAS);
            }
        }
        rodada++;
        atualizarPreservacao();
        return resumo();
    }

    /** Calcula uma única vez, após os estados simultâneos da rodada (ou na rodada zero). */
    private void atualizarPreservacao() {
        if (preservacaoAcionada) return;
        ResumoRodada resumo = resumo();
        if (resumo.getQueimadas() * 100.0 < configuracao.getPercentualGatilho() * quantidadeArvores) return;

        boolean[] participantes = new boolean[quantidadeArvores];
        for (int i = 0; i < quantidadeArvores; i++) {
            participantes[i] = grafo.getVertice(i).getValor().getEstado() == EstadoArvore.PRESERVADA;
        }
        gruposCandidatos = ComponentesConexas.agrupar(grafo, participantes);
        int maiorTamanho = 0;
        for (ListaEncadeada<ArvoreFlorestal> grupo : gruposCandidatos) {
            int tamanho = grupo.quantidadeNos();
            // Em empate, mantém o primeiro grupo na ordem de cadastro.
            if (tamanho > maiorTamanho) {
                areaProtegida = grupo;
                maiorTamanho = tamanho;
            }
        }
        for (ArvoreFlorestal arvore : areaProtegida) arvore.proteger();
        preservacaoAcionada = true;
        rodadaPreservacao = rodada;
        percentualNoAcionamento = resumo.getQueimadas() * 100.0 / quantidadeArvores;
    }

    public boolean isPreservacaoAcionada() { return preservacaoAcionada; }
    public int getRodadaPreservacao() { return rodadaPreservacao; }
    public double getPercentualNoAcionamento() { return percentualNoAcionamento; }

    public double getPercentualQueimadas() {
        return resumo().getQueimadas() * 100.0 / quantidadeArvores;
    }

    /** Devolve cópias das listas para impedir que consultas alterem a seleção. */
    public ListaEncadeada<ArvoreFlorestal> getAreaProtegida() {
        return copiarGrupo(areaProtegida);
    }

    public ListaEncadeada<ListaEncadeada<ArvoreFlorestal>> getGruposCandidatos() {
        ListaEncadeada<ListaEncadeada<ArvoreFlorestal>> copia = new ListaEncadeada<>();
        for (ListaEncadeada<ArvoreFlorestal> grupo : gruposCandidatos) copia.adicionar(copiarGrupo(grupo));
        return copia;
    }

    private ListaEncadeada<ArvoreFlorestal> copiarGrupo(ListaEncadeada<ArvoreFlorestal> grupo) {
        ListaEncadeada<ArvoreFlorestal> copia = new ListaEncadeada<>();
        for (ArvoreFlorestal arvore : grupo) copia.adicionar(arvore);
        return copia;
    }

    public boolean concluida() {
        verificarQuantidadeArvores();
        return rodada >= configuracao.getMaximoRodadas() || !temFocosAtivos();
    }

    public boolean temFocosAtivos() {
        verificarQuantidadeArvores();
        for (int i = 0; i < quantidadeArvores; i++) {
            if (grafo.getVertice(i).getValor().getEstado() == EstadoArvore.EM_CHAMAS) return true;
        }
        return false;
    }

    public ResumoRodada resumo() {
        verificarQuantidadeArvores();
        int preservadas = 0, emChamas = 0, queimadas = 0;
        for (int i = 0; i < quantidadeArvores; i++) {
            switch (grafo.getVertice(i).getValor().getEstado()) {
                case PRESERVADA -> preservadas++;
                case EM_CHAMAS -> emChamas++;
                case QUEIMADA -> queimadas++;
            }
        }
        return new ResumoRodada(rodada, preservadas, emChamas, queimadas);
    }

    public ConfiguracaoIncendio getConfiguracao() { return configuracao; }
    public int getFoco() { return foco; }
    public int getRodada() { return rodada; }

    private void verificarQuantidadeArvores() {
        if (grafo.quantidadeVertices() != quantidadeArvores) {
            throw new IllegalStateException("Reinicie a simulação após adicionar árvores.");
        }
    }

    /** Valida antes de alterar estados ou consumir sorteios. */
    private void validarFloresta() {
        int n = grafo.quantidadeVertices();
        if (n == 0) throw new IllegalArgumentException("A floresta não pode estar vazia.");
        if (foco < 0 || foco >= n) throw new IllegalArgumentException("O foco inicial é inválido.");
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                if (grafo.temAresta(i, j)) configuracao.probabilidadePara(grafo.getPesoAresta(i, j));
            }
        }
    }
}
