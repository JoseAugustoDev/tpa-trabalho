package org.colecoes.persistencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.DirectoryStream;
import java.util.Comparator;
import java.util.Locale;

import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.biblioteca.grafo.Grafo;
import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;


public class LeitorFloresta {
    public static final Path DIRETORIO_DADOS = Path.of("src", "main", "java", "org", "colecoes", "incendio");

    /** Catálogo ordenado dos arquivos de dados, compartilhado pelas interfaces. */
    public ListaEncadeada<Path> listarArquivos() throws IOException {
        ListaEncadeada<Path> arquivos = new ListaEncadeada<>(Comparator.comparing(
                arquivo -> arquivo.getFileName().toString(), String.CASE_INSENSITIVE_ORDER), true);
        try (DirectoryStream<Path> diretorio = Files.newDirectoryStream(DIRETORIO_DADOS)) {
            for (Path arquivo : diretorio) {
                if (Files.isRegularFile(arquivo)
                        && arquivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) arquivos.adicionar(arquivo);
            }
        }
        return arquivos;
    }

    public Grafo<ArvoreFlorestal> carregar(Path arquivo) throws IOException {
        Grafo<ArvoreFlorestal> grafo = new Grafo<>(
                Comparator.comparing(ArvoreFlorestal::getIdentificador));
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                
                if (numeroLinha == 1 && linha.startsWith("\uFEFF")) linha = linha.substring(1);
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) continue;
                try {
                    lerRegistro(grafo, linha);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linha " + numeroLinha + ": " + e.getMessage(), e);
                }
            }
        }
        if (grafo.quantidadeVertices() == 0) {
            throw new IOException("O arquivo não contém árvores.");
        }
        return grafo;
    }

    private void lerRegistro(Grafo<ArvoreFlorestal> grafo, String linha) {
        String[] campos = linha.split(";", -1);
        for (int i = 0; i < campos.length; i++) campos[i] = campos[i].trim();
        switch (campos[0]) {
            case "ARVORE" -> {
                if (campos.length != 2) {
                    throw new IllegalArgumentException("Use ARVORE;identificador.");
                }
                ArvoreFlorestal arvore = new ArvoreFlorestal(campos[1]);
                if (!grafo.adicionarVertice(arvore)) {
                    throw new IllegalArgumentException("Identificador duplicado: " + arvore + ".");
                }
            }
            case "ARESTA" -> {
                if (campos.length != 4) {
                    throw new IllegalArgumentException("Use ARESTA;origem;destino;distância.");
                }
                ArvoreFlorestal origem = new ArvoreFlorestal(campos[1]);
                ArvoreFlorestal destino = new ArvoreFlorestal(campos[2]);
                float metros;
                try {
                    metros = Float.parseFloat(campos[3].replace(',', '.'));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Distância inválida: " + campos[3] + ".", e);
                }
                if (!Float.isFinite(metros) || metros <= 0) {
                    throw new IllegalArgumentException("A distância deve ser positiva e finita.");
                }
                if (!grafo.adicionarAresta(origem, destino, metros)) {
                    throw new IllegalArgumentException("Cadastre as duas árvores antes da aresta: "
                            + origem + " e " + destino + ".");
                }
            }
            default -> throw new IllegalArgumentException("Registro desconhecido: " + campos[0] + ".");
        }
    }
}
