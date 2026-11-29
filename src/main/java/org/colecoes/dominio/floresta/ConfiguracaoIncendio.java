package org.colecoes.dominio.floresta;

/** Parâmetros fixos de uma execução. Probabilidades são valores entre 0 e 1. */
public final class ConfiguracaoIncendio {
    private final float distanciaLimite;
    private final double probabilidadeAteLimite;
    private final double probabilidadeAposLimite;
    private final int maximoRodadas;
    private final long semente;
    private final double percentualGatilho;

    /** Mantém as chamadas anteriores: com 100%, o gatilho aguarda todas queimarem. */
    public ConfiguracaoIncendio(float distanciaLimite, double probabilidadeAteLimite,
            double probabilidadeAposLimite, int maximoRodadas, long semente) {
        this(distanciaLimite, probabilidadeAteLimite, probabilidadeAposLimite, maximoRodadas, semente, 100);
    }

    public ConfiguracaoIncendio(float distanciaLimite, double probabilidadeAteLimite,
            double probabilidadeAposLimite, int maximoRodadas, long semente, double percentualGatilho) {
        if (!Float.isFinite(distanciaLimite) || distanciaLimite < 0) {
            throw new IllegalArgumentException("O limite de distância deve ser finito e maior ou igual a zero.");
        }
        validarProbabilidade(probabilidadeAteLimite);
        validarProbabilidade(probabilidadeAposLimite);
        if (maximoRodadas <= 0) {
            throw new IllegalArgumentException("A quantidade máxima de rodadas deve ser maior que zero.");
        }
        if (!Double.isFinite(percentualGatilho) || percentualGatilho < 0 || percentualGatilho > 100) {
            throw new IllegalArgumentException("O percentual do gatilho deve estar entre 0 e 100.");
        }
        this.distanciaLimite = distanciaLimite;
        this.probabilidadeAteLimite = probabilidadeAteLimite;
        this.probabilidadeAposLimite = probabilidadeAposLimite;
        this.maximoRodadas = maximoRodadas;
        this.semente = semente;
        this.percentualGatilho = percentualGatilho;
    }

    private static void validarProbabilidade(double probabilidade) {
        if (!Double.isFinite(probabilidade) || probabilidade < 0 || probabilidade > 1) {
            throw new IllegalArgumentException("As probabilidades devem estar entre 0 e 1.");
        }
    }

    /** Considera somente a distância da aresta, sem acumular metros desde o foco. */
    public double probabilidadePara(float metros) {
        if (!Float.isFinite(metros) || metros <= 0) {
            throw new IllegalArgumentException("A distância da conexão deve ser positiva e finita.");
        }
        return metros <= distanciaLimite ? probabilidadeAteLimite : probabilidadeAposLimite;
    }

    public float getDistanciaLimite() { return distanciaLimite; }
    public double getProbabilidadeAteLimite() { return probabilidadeAteLimite; }
    public double getProbabilidadeAposLimite() { return probabilidadeAposLimite; }
    public int getMaximoRodadas() { return maximoRodadas; }
    public long getSemente() { return semente; }
    public double getPercentualGatilho() { return percentualGatilho; }
}
