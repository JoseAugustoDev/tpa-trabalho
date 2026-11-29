package org.colecoes.dominio.floresta;

/** Contagens de uma rodada, sem referências mutáveis à floresta. */
public final class ResumoRodada {
    private final int rodada;
    private final int preservadas;
    private final int emChamas;
    private final int queimadas;

    public ResumoRodada(int rodada, int preservadas, int emChamas, int queimadas) {
        this.rodada = rodada;
        this.preservadas = preservadas;
        this.emChamas = emChamas;
        this.queimadas = queimadas;
    }

    public int getRodada() { return rodada; }
    public int getPreservadas() { return preservadas; }
    public int getEmChamas() { return emChamas; }
    public int getQueimadas() { return queimadas; }

    @Override
    public String toString() {
        return "Rodada " + rodada + " | Preservadas: " + preservadas
                + " | Em chamas: " + emChamas + " | Queimadas: " + queimadas;
    }
}
