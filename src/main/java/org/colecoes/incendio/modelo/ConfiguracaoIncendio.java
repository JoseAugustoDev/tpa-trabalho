package org.colecoes.incendio.modelo;

/** Parâmetros fixos de uma execução. Probabilidades são valores entre 0 e 1. */
public final class ConfiguracaoIncendio {
    private final float distanciaLimite;
    private final double probabilidadeAteLimite;
    private final double probabilidadeAposLimite;
    private final int maximoRodadas;
    private final long semente;

    public ConfiguracaoIncendio(float distanciaLimite, double probabilidadeAteLimite,
            double probabilidadeAposLimite, int maximoRodadas, long semente) {
        if (!Float.isFinite(distanciaLimite) || distanciaLimite < 0) {
            throw new IllegalArgumentException("O limite de distância deve ser finito e maior ou igual a zero.");
        }
        validarProbabilidade(probabilidadeAteLimite);
        validarProbabilidade(probabilidadeAposLimite);
        if (maximoRodadas <= 0) {
            throw new IllegalArgumentException("A quantidade máxima de rodadas deve ser maior que zero.");
        }
        this.distanciaLimite = distanciaLimite;
        this.probabilidadeAteLimite = probabilidadeAteLimite;
        this.probabilidadeAposLimite = probabilidadeAposLimite;
        this.maximoRodadas = maximoRodadas;
        this.semente = semente;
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
}
