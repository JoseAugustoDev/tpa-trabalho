package org.colecoes.apresentacao;

import java.util.function.IntConsumer;

import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import org.colecoes.biblioteca.grafo.Grafo;
import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;
import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.dominio.floresta.EstadoArvore;
import org.colecoes.servico.SimuladorIncendio;

/** Desenha a matriz como grafo. Coordenadas são esquemáticas, não metros. */
public final class MapaFloresta extends Pane {
    public static final Color VERDE = Color.web("#26815a");
    public static final Color FOGO = Color.web("#ed7138");
    public static final Color CINZA = Color.web("#70817b");
    public static final Color AZUL = Color.web("#247fb7");
    private record Conexao(int origem, int destino, Shape linha) { }

    private final Group arestas = new Group(), vertices = new Group();
    private ListaEncadeada<Conexao> conexoes = new ListaEncadeada<>();
    private Grafo<ArvoreFlorestal> grafo;
    private Group[] nos = new Group[0];
    private Circle[] circulos = new Circle[0], halos = new Circle[0], focos = new Circle[0];
    private Text[] rotulosFoco = new Text[0];
    private Tooltip[] dicas = new Tooltip[0];
    private int[] niveis;
    private IntConsumer selecionar = indice -> { };
    private double inicioX, inicioY, noX, noY;
    private boolean moveu;

    public MapaFloresta() {
        setId("mapa"); getStyleClass().add("mapa");
        setMinSize(300, 250); setPrefSize(900, 480);
        getChildren().addAll(arestas, vertices);
        widthProperty().addListener((obs, antigo, novo) -> organizar());
        heightProperty().addListener((obs, antigo, novo) -> organizar());
    }

    public void aoSelecionar(IntConsumer acao) { selecionar = acao; }

    public void definir(Grafo<ArvoreFlorestal> grafo, SimuladorIncendio simulacao) {
        this.grafo = grafo;
        int n = grafo.quantidadeVertices();
        nos = new Group[n]; circulos = new Circle[n]; halos = new Circle[n];
        focos = new Circle[n]; rotulosFoco = new Text[n]; dicas = new Tooltip[n];
        arestas.getChildren().clear(); vertices.getChildren().clear(); conexoes = new ListaEncadeada<>();
        for (int i = 0; i < n; i++) criarVertice(i);
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) if (grafo.temAresta(i, j)) criarConexao(i, j);
        }
        atualizar(simulacao); organizar();
    }

    private void criarVertice(int indice) {
        Group no = new Group(); nos[indice] = no;
        Circle halo = new Circle(29); halos[indice] = halo;
        Circle foco = new Circle(25, Color.TRANSPARENT); focos[indice] = foco;
        foco.setStroke(FOGO); foco.setStrokeWidth(1.7); foco.getStrokeDashArray().addAll(4.0, 4.0);
        Circle circulo = new Circle(20); circulos[indice] = circulo;
        circulo.setId("arvore-" + indice); circulo.setStroke(Color.WHITE); circulo.setStrokeWidth(2);
        Text id = new Text(grafo.getVertice(indice).getValor().getIdentificador());
        id.setFont(Font.font("System", FontWeight.BOLD, 14)); id.setFill(Color.WHITE);
        id.setX(-id.getLayoutBounds().getWidth() / 2); id.setY(5);
        Text origem = new Text("FOCO"); origem.setFont(Font.font("System", FontWeight.BOLD, 9));
        origem.setFill(FOGO); origem.setX(-13); origem.setY(-35); rotulosFoco[indice] = origem;
        no.getChildren().addAll(halo, foco, circulo, id, origem);
        no.setCursor(javafx.scene.Cursor.HAND);
        dicas[indice] = new Tooltip(); Tooltip.install(no, dicas[indice]);
        no.setOnMousePressed(evento -> {
            var ponto = sceneToLocal(evento.getSceneX(), evento.getSceneY());
            inicioX = ponto.getX(); inicioY = ponto.getY(); noX = no.getLayoutX(); noY = no.getLayoutY(); moveu = false;
            evento.consume();
        });
        no.setOnMouseDragged(evento -> {
            var ponto = sceneToLocal(evento.getSceneX(), evento.getSceneY());
            double dx = ponto.getX() - inicioX, dy = ponto.getY() - inicioY;
            if (Math.hypot(dx, dy) > 3) moveu = true;
            if (moveu) {
                no.setLayoutX(Math.max(35, Math.min(getWidth() - 35, noX + dx)));
                no.setLayoutY(Math.max(48, Math.min(getHeight() - 35, noY + dy)));
            }
            evento.consume();
        });
        no.setOnMouseReleased(evento -> { if (!moveu) selecionar.accept(indice); evento.consume(); });
        vertices.getChildren().add(no);
    }

    private void criarConexao(int a, int b) {
        Shape linha;
        if (a == b) {
            Arc arco = new Arc(0, 0, 19, 19, 0, 290);
            arco.setFill(Color.TRANSPARENT);
            arco.centerXProperty().bind(nos[a].layoutXProperty().add(17));
            arco.centerYProperty().bind(nos[a].layoutYProperty().subtract(18)); linha = arco;
        } else {
            Line segmento = new Line();
            segmento.startXProperty().bind(nos[a].layoutXProperty()); segmento.startYProperty().bind(nos[a].layoutYProperty());
            segmento.endXProperty().bind(nos[b].layoutXProperty()); segmento.endYProperty().bind(nos[b].layoutYProperty()); linha = segmento;
        }
        linha.setMouseTransparent(true);
        float metros = grafo.getPesoAresta(a, b);
        String texto = metros == (long) metros ? Long.toString((long) metros) : Float.toString(metros);
        Label peso = new Label(texto + " m"); peso.getStyleClass().add("peso-aresta"); peso.setMouseTransparent(true);
        peso.layoutXProperty().bind(nos[a].layoutXProperty().add(nos[b].layoutXProperty()).divide(2).subtract(peso.widthProperty().divide(2)));
        peso.layoutYProperty().bind(nos[a].layoutYProperty().add(nos[b].layoutYProperty()).divide(2).subtract(a == b ? 46 : 10));
        arestas.getChildren().addAll(linha, peso); conexoes.adicionar(new Conexao(a, b, linha));
    }

    public void atualizar(SimuladorIncendio simulacao) {
        niveis = grafo.distanciasEmLargura(grafo.getVertice(simulacao.getFoco()).getValor());
        for (int i = 0; i < nos.length; i++) {
            ArvoreFlorestal arvore = grafo.getVertice(i).getValor();
            Color cor = arvore.isProtegida() ? AZUL : switch (arvore.getEstado()) {
                case PRESERVADA -> VERDE; case EM_CHAMAS -> FOGO; case QUEIMADA -> CINZA;
            };
            circulos[i].setFill(cor);
            halos[i].setFill(cor.deriveColor(0, 1, 1, .14));
            halos[i].setVisible(arvore.isProtegida() || arvore.getEstado() == EstadoArvore.EM_CHAMAS);
            focos[i].setVisible(i == simulacao.getFoco()); rotulosFoco[i].setVisible(i == simulacao.getFoco());
            dicas[i].setText("Árvore " + arvore + "\nEstado: " + arvore.getEstado()
                    + "\nNível desde o foco: " + (niveis[i] == -1 ? "inalcançável" : niveis[i])
                    + (arvore.isProtegida() ? "\nProtegida até reiniciar." : "")
                    + "\nArraste para mover. Clique para escolher o foco.");
        }
        for (Conexao conexao : conexoes) {
            boolean protegida = grafo.getVertice(conexao.origem()).getValor().isProtegida()
                    && grafo.getVertice(conexao.destino()).getValor().isProtegida();
            conexao.linha().setStroke(protegida ? AZUL.deriveColor(0, 1, 1, .3) : Color.web("#93a99c"));
            conexao.linha().setStrokeWidth(protegida ? 6 : 1.6);
        }
    }

    /** Prefere colunas da BFS; usa grade se muitos níveis ou isolados não couberem. */
    public void organizar() {
        if (grafo == null || getWidth() < 100 || getHeight() < 100) return;
        int maiorNivel = 0; boolean isolados = false;
        for (int nivel : niveis) { maiorNivel = Math.max(maiorNivel, nivel); if (nivel == -1) isolados = true; }
        int colunas = maiorNivel + 1 + (isolados ? 1 : 0);
        int[] quantidades = new int[colunas], posicoes = new int[colunas];
        int maiorColuna = 0;
        for (int nivel : niveis) maiorColuna = Math.max(maiorColuna, ++quantidades[nivel == -1 ? colunas - 1 : nivel]);
        boolean grade = colunas > Math.max(1, (getWidth() - 100) / 65) || maiorColuna > Math.max(1, (getHeight() - 90) / 58);
        if (grade) {
            int c = Math.max(1, (int) Math.ceil(Math.sqrt(nos.length)));
            int l = (int) Math.ceil((double) nos.length / c);
            for (int i = 0; i < nos.length; i++) {
                nos[i].setLayoutX(55 + (i % c + .5) * (getWidth() - 110) / c);
                nos[i].setLayoutY(48 + (i / c + .5) * (getHeight() - 83) / l);
            }
        } else {
            for (int i = 0; i < nos.length; i++) {
                int coluna = niveis[i] == -1 ? colunas - 1 : niveis[i];
                nos[i].setLayoutX(colunas == 1 ? getWidth() / 2 : 60 + coluna * (getWidth() - 120) / (colunas - 1));
                nos[i].setLayoutY(45 + (++posicoes[coluna]) * (getHeight() - 80) / (quantidades[coluna] + 1));
            }
        }
    }
}
