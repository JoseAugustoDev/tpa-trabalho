package org.colecoes.incendio.servico;

import java.util.Objects;
import java.util.Random;

import org.colecoes.incendio.modelo.ArvoreFlorestal;
import org.colecoes.incendio.modelo.ConfiguracaoIncendio;
import org.colecoes.incendio.modelo.EstadoArvore;
import org.colecoes.incendio.modelo.ResumoRodada;
import org.colecoes.src.grafo.Grafo;
import org.colecoes.src.listaencadeada.ListaEncadeada;

/** Motor do incêndio, independente do menu e de qualquer interface gráfica. */
public final class SimuladorIncendio {
    private final Grafo<ArvoreFlorestal> grafo;
    private final int foco;
    private final ConfiguracaoIncendio configuracao;
    private Random aleatorio;
    private int quantidadeArvores;
    private int rodada;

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
    }

    /**
     * Uma rodada custa O(V²), com O(V) de espaço auxiliar. Captura os estados antes
     * dos sorteios para que uma nova ignição só transmita na rodada seguinte.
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
        return resumo();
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
