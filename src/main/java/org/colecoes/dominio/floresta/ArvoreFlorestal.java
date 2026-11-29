package org.colecoes.dominio.floresta;

import java.util.Objects;

public final class ArvoreFlorestal {
    private final String identificador;
    private EstadoArvore estado = EstadoArvore.PRESERVADA;
    private boolean protegida;

    public ArvoreFlorestal(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            throw new IllegalArgumentException("O identificador da árvore não pode ser vazio.");
        }
        this.identificador = identificador.trim();
    }

    public String getIdentificador() {
        return identificador;
    }

    public EstadoArvore getEstado() {
        return estado;
    }

    public void setEstado(EstadoArvore estado) {
        Objects.requireNonNull(estado, "O estado não pode ser nulo.");
        if (protegida && estado != EstadoArvore.PRESERVADA) {
            throw new IllegalStateException("Uma árvore protegida deve permanecer preservada.");
        }
        this.estado = estado;
    }

    public boolean isProtegida() {
        return protegida;
    }

    public void proteger() {
        if (estado != EstadoArvore.PRESERVADA) {
            throw new IllegalStateException("Somente árvores preservadas podem ser protegidas.");
        }
        protegida = true;
    }

    public void reiniciar() {
        protegida = false;
        estado = EstadoArvore.PRESERVADA;
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof ArvoreFlorestal arvore
                && identificador.equals(arvore.identificador);
    }

    @Override
    public int hashCode() {
        return identificador.hashCode();
    }

    @Override
    public String toString() {
        return identificador;
    }
}
