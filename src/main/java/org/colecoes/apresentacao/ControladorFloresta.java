package org.colecoes.apresentacao;

import java.io.IOException;
import java.nio.file.Path;

import org.colecoes.biblioteca.grafo.Grafo;
import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;
import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.dominio.floresta.ConfiguracaoIncendio;
import org.colecoes.dominio.floresta.ResumoRodada;
import org.colecoes.persistencia.LeitorFloresta;
import org.colecoes.servico.SimuladorIncendio;

/** Coordena as ações da apresentação; as regras do fogo permanecem no serviço. */
public final class ControladorFloresta {
    private final LeitorFloresta leitor = new LeitorFloresta();
    private Grafo<ArvoreFlorestal> grafo;
    private SimuladorIncendio simulacao;
    private ListaEncadeada<ResumoRodada> historico = new ListaEncadeada<>();

    public ListaEncadeada<Path> listarArquivos() throws IOException { return leitor.listarArquivos(); }

    public void carregar(Path arquivo, ConfiguracaoIncendio configuracao) throws IOException {
        Grafo<ArvoreFlorestal> novo = leitor.carregar(arquivo);
        SimuladorIncendio nova = new SimuladorIncendio(novo, 0, configuracao);
        grafo = novo;
        simulacao = nova;
        limparHistorico();
    }

    public void iniciar(int foco, ConfiguracaoIncendio configuracao) {
        simulacao = new SimuladorIncendio(grafo, foco, configuracao);
        limparHistorico();
    }

    public void avancar() { historico.adicionar(simulacao.avancarRodada()); }

    public void adicionarArvore(String identificador) {
        if (!grafo.adicionarVertice(new ArvoreFlorestal(identificador))) {
            throw new IllegalArgumentException("Já existe uma árvore com esse identificador.");
        }
        reiniciar();
    }

    public void conectar(int origem, int destino, float metros) {
        if (!Float.isFinite(metros) || metros <= 0) throw new IllegalArgumentException("A distância deve ser positiva e finita.");
        if (origem == destino) throw new IllegalArgumentException("Escolha duas árvores diferentes.");
        grafo.adicionarAresta(grafo.getVertice(origem).getValor(), grafo.getVertice(destino).getValor(), metros);
        reiniciar();
    }

    public void reiniciar() { simulacao.reiniciar(); limparHistorico(); }
    public boolean carregado() { return simulacao != null; }
    public Grafo<ArvoreFlorestal> getGrafo() { return grafo; }
    public SimuladorIncendio getSimulacao() { return simulacao; }

    public ListaEncadeada<ResumoRodada> getHistorico() {
        ListaEncadeada<ResumoRodada> copia = new ListaEncadeada<>();
        for (ResumoRodada resumo : historico) copia.adicionar(resumo);
        return copia;
    }

    private void limparHistorico() {
        historico = new ListaEncadeada<>();
        historico.adicionar(simulacao.resumo());
    }
}
