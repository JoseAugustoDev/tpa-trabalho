package org.colecoes.apresentacao;

import java.nio.file.Path;
import java.util.function.Function;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import javafx.util.StringConverter;

import org.colecoes.dominio.floresta.ArvoreFlorestal;
import org.colecoes.dominio.floresta.ConfiguracaoIncendio;
import org.colecoes.dominio.floresta.ResumoRodada;

/** Apresentação JavaFX. Parâmetros são aplicados ao carregar ou reiniciar. */
public final class TelaFloresta extends BorderPane implements AutoCloseable {
    private final ControladorFloresta controlador = new ControladorFloresta();
    private final MapaFloresta mapa = new MapaFloresta();
    private final Timeline automatico = new Timeline();
    private final ComboBox<Path> arquivos = new ComboBox<>();
    private final ComboBox<ArvoreFlorestal> foco = new ComboBox<>();
    private final TextField distancia = new TextField("100"), gatilho = new TextField("30");
    private final TextField limite = new TextField("20"), semente = new TextField("42");
    private final Slider perto = new Slider(0, 100, 80), longe = new Slider(0, 100, 30);
    private final Slider intervalo = new Slider(200, 2000, 750);
    private final Button proxima = new Button("Próxima rodada"), executar = new Button("Executar automático");
    private final Button reiniciar = new Button("Reiniciar / aplicar"), adicionar = new Button("Adicionar árvore…");
    private final Button conectar = new Button("Conectar árvores…");
    private final Label status = new Label("Escolha uma floresta para começar.");
    private final Label descricao = new Label("Nenhuma floresta carregada"), rodada = new Label("RODADA 0");
    private final Label alteracoes = new Label("Os parâmetros são aplicados ao reiniciar.");
    private final Label estadoGatilho = new Label();
    private final Label[] contagens = {new Label("0"), new Label("0"), new Label("0"), new Label("0")};
    private final TextArea grupos = new TextArea(), matriz = new TextArea();
    private final NumberAxis eixoX = new NumberAxis(0, 5, 1), eixoY = new NumberAxis();
    private final LineChart<Number, Number> grafico = new LineChart<>(eixoX, eixoY);
    private final XYChart.Series<Number, Number> verdes = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> chamas = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> queimadas = new XYChart.Series<>();
    private final TableView<ResumoRodada> historico = new TableView<>();
    private boolean preenchendo;
    private Path arquivoAtual;

    public TelaFloresta() {
        getStyleClass().add("tela");
        configurarIds();
        setTop(cabecalho()); setLeft(painelConfiguracao()); setCenter(painelFloresta());
        status.getStyleClass().add("status"); status.setMaxWidth(Double.MAX_VALUE); status.setWrapText(true); setBottom(status);
        proxima.setOnAction(e -> avancar()); reiniciar.setOnAction(e -> reiniciar());
        executar.setOnAction(e -> alternarAutomatico());
        adicionar.setOnAction(e -> adicionarArvore()); conectar.setOnAction(e -> conectarArvores());
        mapa.aoSelecionar(indice -> { foco.getSelectionModel().select(indice); mensagem("Foco selecionado. Use Reiniciar / aplicar para iniciar nele.", false); });
        for (TextField campo : new TextField[] {distancia, gatilho, limite, semente}) campo.textProperty().addListener((o, a, b) -> marcarAlteracoes());
        foco.valueProperty().addListener((o, a, b) -> marcarAlteracoes());
        perto.valueProperty().addListener((o, a, b) -> marcarAlteracoes());
        longe.valueProperty().addListener((o, a, b) -> marcarAlteracoes());
        intervalo.valueProperty().addListener((o, a, b) -> { if (automatico.getStatus() == javafx.animation.Animation.Status.RUNNING) iniciarAutomatico(); });
        habilitar(false);
        atualizarArquivos();
        if (arquivos.getValue() != null) carregar(arquivos.getValue());
    }

    private void configurarIds() {
        arquivos.setId("arquivos"); foco.setId("foco"); distancia.setId("distancia"); gatilho.setId("gatilho");
        limite.setId("limite"); semente.setId("semente"); perto.setId("probabilidade-perto"); longe.setId("probabilidade-longe");
        intervalo.setId("intervalo"); proxima.setId("proxima"); executar.setId("automatico"); reiniciar.setId("reiniciar");
        status.setId("status"); rodada.setId("rodada"); estadoGatilho.setId("estado-gatilho");
        grupos.setId("grupos"); matriz.setId("matriz-bfs"); historico.setId("historico"); grafico.setId("evolucao");
        for (int i = 0; i < contagens.length; i++) contagens[i].setId("contagem-" + i);
    }

    private Node cabecalho() {
        Label titulo = new Label("Floresta em foco"); titulo.getStyleClass().add("titulo");
        Label subtitulo = new Label("SIMULAÇÃO DE INCÊNDIOS  /  MATRIZ · BFS · COMPONENTES CONEXAS"); subtitulo.getStyleClass().add("subtitulo");
        VBox textos = new VBox(5, titulo, subtitulo); Region espaco = new Region(); HBox.setHgrow(espaco, Priority.ALWAYS);
        Label selo = new Label("TEORIA DOS GRAFOS"); selo.getStyleClass().add("selo");
        HBox caixa = new HBox(20, textos, espaco, selo); caixa.getStyleClass().add("cabecalho"); return caixa;
    }

    private Node painelConfiguracao() {
        VBox painel = new VBox(11); painel.getStyleClass().add("sidebar"); painel.setPrefWidth(280);
        arquivos.setMaxWidth(Double.MAX_VALUE);
        arquivos.setConverter(new StringConverter<>() {
            @Override public String toString(Path caminho) { return caminho == null ? "" : caminho.getFileName().toString(); }
            @Override public Path fromString(String texto) { return null; }
        });
        Button carregar = new Button("Carregar"), atualizar = new Button("Atualizar lista");
        carregar.setId("carregar"); carregar.setOnAction(e -> carregar(arquivos.getValue())); atualizar.setOnAction(e -> atualizarArquivos());
        HBox botoesArquivo = new HBox(7, carregar, atualizar);
        foco.setMaxWidth(Double.MAX_VALUE);
        painel.getChildren().addAll(secao("ARQUIVO DA FLORESTA"), arquivos, botoesArquivo, new Separator(),
                secao("CONFIGURAR INCÊNDIO"), new Label("Árvore do foco inicial"), foco,
                new Label("Distância-limite entre árvores (m)"), distancia,
                controleProbabilidade("Até o limite, inclusive", perto), controleProbabilidade("Acima do limite", longe),
                new Label("Limite de rodadas"), limite, new Label("Semente dos sorteios"), semente,
                ajuda("Mesma floresta e semente permitem repetir o experimento. Deixe vazio para gerar uma semente."),
                new Separator(), secao("PROTEÇÃO AMBIENTAL"), new Label("Disparar com árvores queimadas (%)"), gatilho, estadoGatilho,
                ajuda("O maior grupo preservado fica azul e imune até reiniciar. Árvores em chamas não entram no percentual."),
                new Separator(), secao("CONTROLE DO TEMPO"), controleProbabilidade("Intervalo entre rodadas (ms)", intervalo),
                new Separator(), secao("EDITAR FLORESTA"), adicionar, conectar,
                ajuda("Editar reinicia os estados com a configuração já aplicada. Clique em uma árvore para escolher o foco; arraste para mover."));
        alteracoes.getStyleClass().add("ajuda"); alteracoes.setWrapText(true); estadoGatilho.setWrapText(true);
        ScrollPane rolagem = new ScrollPane(painel); rolagem.setFitToWidth(true); rolagem.setPrefWidth(300); rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return rolagem;
    }

    private Node controleProbabilidade(String texto, Slider slider) {
        Label valor = new Label(); valor.getStyleClass().add("valor-controle");
        valor.textProperty().bind(slider.valueProperty().asString(slider == intervalo ? "%.0f ms" : "%.0f%%"));
        Region espaco = new Region(); HBox.setHgrow(espaco, Priority.ALWAYS);
        slider.setBlockIncrement(slider == intervalo ? 100 : 5);
        return new VBox(4, new HBox(6, new Label(texto), espaco, valor), slider);
    }

    private Node painelFloresta() {
        VBox centro = new VBox(12); centro.getStyleClass().add("centro");
        Region espaco = new Region(); HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox identificacao = new HBox(12, descricao, espaco, rodada); descricao.getStyleClass().add("descricao"); rodada.getStyleClass().add("rodada");
        HBox indicadores = new HBox(10);
        String[] nomes = {"PRESERVADAS", "EM CHAMAS", "QUEIMADAS", "PROTEGIDAS"};
        String[] estilos = {"verde", "fogo", "cinza", "azul"};
        for (int i = 0; i < nomes.length; i++) {
            contagens[i].getStyleClass().add("numero");
            VBox card = new VBox(6, new Label(nomes[i]), contagens[i]); card.getStyleClass().addAll("indicador", estilos[i]);
            card.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(card, Priority.ALWAYS); indicadores.getChildren().add(card);
        }
        proxima.getStyleClass().add("primario"); executar.getStyleClass().add("secundario");
        Button organizar = new Button("Organizar grafo"); organizar.setId("organizar");
        organizar.setOnAction(e -> mapa.organizar());
        HBox acoes = new HBox(8, proxima, executar, reiniciar, organizar);
        HBox legenda = new HBox(18, legenda("Preservada", MapaFloresta.VERDE), legenda("Em chamas", MapaFloresta.FOGO),
                legenda("Queimada", MapaFloresta.CINZA), legenda("Protegida (imune)", MapaFloresta.AZUL));
        VBox areaMapa = new VBox(7, mapa, legenda, ajuda("Posições esquemáticas · Distâncias nas arestas em metros · Protegidas fazem parte das preservadas"));
        VBox.setVgrow(mapa, Priority.ALWAYS);
        configurarHistorico();
        TabPane abas = new TabPane(new Tab("Evolução", grafico), new Tab("Histórico", historico),
                new Tab("Área protegida", grupos), new Tab("Matriz e BFS", matriz));
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE); abas.setMinHeight(150); abas.setId("abas");
        grupos.setEditable(false); grupos.setWrapText(true); matriz.setEditable(false); matriz.getStyleClass().add("matriz");
        SplitPane divisao = new SplitPane(areaMapa, abas); divisao.setOrientation(Orientation.VERTICAL); divisao.setDividerPositions(.67);
        VBox.setVgrow(divisao, Priority.ALWAYS); centro.getChildren().addAll(identificacao, indicadores, acoes, alteracoes, divisao);
        ScrollPane rolagem = new ScrollPane(centro); rolagem.setFitToWidth(true); rolagem.setFitToHeight(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return rolagem;
    }

    private void configurarHistorico() {
        eixoX.setLabel("Rodada"); eixoX.setForceZeroInRange(true); eixoY.setLabel("Árvores"); eixoY.setAutoRanging(false); eixoY.setLowerBound(0);
        grafico.setAnimated(false); grafico.setCreateSymbols(true); grafico.setMinHeight(120);
        verdes.setName("Preservadas"); chamas.setName("Em chamas"); queimadas.setName("Queimadas");
        grafico.getData().add(verdes); grafico.getData().add(chamas); grafico.getData().add(queimadas);
        coluna("Rodada", ResumoRodada::getRodada); coluna("Preservadas", ResumoRodada::getPreservadas);
        coluna("Em chamas", ResumoRodada::getEmChamas); coluna("Queimadas", ResumoRodada::getQueimadas);
        historico.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void coluna(String nome, Function<ResumoRodada, Integer> valor) {
        TableColumn<ResumoRodada, Number> coluna = new TableColumn<>(nome);
        coluna.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(valor.apply(c.getValue()))); historico.getColumns().add(coluna);
    }

    private Label secao(String texto) { Label label = new Label(texto); label.getStyleClass().add("secao"); return label; }
    private Label ajuda(String texto) { Label label = new Label(texto); label.setWrapText(true); label.getStyleClass().add("ajuda"); return label; }
    private Node legenda(String texto, Color cor) { return new HBox(5, new Circle(4, cor), ajuda(texto)); }

    private ConfiguracaoIncendio lerConfiguracao() {
        float metros = Float.parseFloat(distancia.getText().trim().replace(',', '.'));
        double percentual = Double.parseDouble(gatilho.getText().trim().replace(',', '.'));
        int rodadas = Integer.parseInt(limite.getText().trim());
        String textoSemente = semente.getText().trim();
        long seed = textoSemente.isEmpty() ? System.nanoTime() : Long.parseLong(textoSemente);
        return new ConfiguracaoIncendio(metros, perto.getValue() / 100, longe.getValue() / 100, rodadas, seed, percentual);
    }

    private void atualizarArquivos() {
        Path anterior = arquivos.getValue();
        try {
            arquivos.getItems().clear();
            for (Path arquivo : controlador.listarArquivos()) arquivos.getItems().add(arquivo);
            if (arquivos.getItems().contains(anterior)) arquivos.getSelectionModel().select(anterior);
            else {
                arquivos.getSelectionModel().selectFirst();
                for (Path arquivo : arquivos.getItems()) if (arquivo.getFileName().toString().equals("floresta-exemplo.txt")) arquivos.setValue(arquivo);
            }
            if (arquivos.getItems().isEmpty()) mensagem("Nenhum arquivo .txt encontrado no diretório da floresta.", true);
        } catch (Exception erro) { mensagem("Não foi possível listar os arquivos: " + erro.getMessage(), true); }
    }

    public void carregar(Path arquivo) {
        pausar();
        if (arquivo == null) { mensagem("Selecione um arquivo da floresta.", true); return; }
        try {
            controlador.carregar(arquivo, lerConfiguracao()); arquivoAtual = arquivo; arquivos.setValue(arquivo);
            atualizarFocos(); confirmarConfiguracao(); mapa.definir(controlador.getGrafo(), controlador.getSimulacao());
            habilitar(true); atualizar(); mensagem("Floresta carregada. Avance uma rodada ou inicie o modo automático.", false);
        } catch (Exception erro) { mensagem("Não foi possível carregar: " + erro.getMessage(), true); }
    }

    private void atualizarFocos() {
        preenchendo = true;
        foco.getItems().clear();
        for (int i = 0; i < controlador.getGrafo().quantidadeVertices(); i++) foco.getItems().add(controlador.getGrafo().getVertice(i).getValor());
        foco.getSelectionModel().select(controlador.getSimulacao().getFoco()); preenchendo = false;
    }

    private void confirmarConfiguracao() {
        preenchendo = true; semente.setText(Long.toString(controlador.getSimulacao().getConfiguracao().getSemente())); preenchendo = false;
        alteracoes.setText("Parâmetros aplicados. Mesma semente ao reiniciar.");
    }

    private void marcarAlteracoes() {
        if (!preenchendo && controlador.carregado()) alteracoes.setText("Há alterações. Use Reiniciar / aplicar para começar com os novos parâmetros.");
    }

    private void reiniciar() {
        pausar();
        try {
            controlador.iniciar(foco.getSelectionModel().getSelectedIndex(), lerConfiguracao()); confirmarConfiguracao();
            atualizar();
            mensagem("Simulação reiniciada. Somente o foco começa em chamas; o gatilho foi rearmado.", false);
        } catch (Exception erro) { mensagem("Revise os parâmetros: " + erro.getMessage(), true); }
    }

    private void avancar() {
        if (!controlador.carregado() || controlador.getSimulacao().concluida()) { pausar(); return; }
        boolean acionada = controlador.getSimulacao().isPreservacaoAcionada();
        controlador.avancar(); atualizar();
        if (!acionada && controlador.getSimulacao().isPreservacaoAcionada()) {
            pausar();
            if (!controlador.getSimulacao().concluida()) {
                mensagem(controlador.getSimulacao().getAreaProtegida().estaVazia()
                        ? "Gatilho acionado. Não restam árvores preservadas disponíveis para proteger."
                        : "Gatilho acionado: área azul protegida. Execução pausada; ao continuar, ela permanecerá imune.", false);
            }
        }
    }

    private void atualizar() {
        var sim = controlador.getSimulacao(); var resumo = sim.resumo(); var grafo = controlador.getGrafo();
        mapa.atualizar(sim);
        descricao.setText((arquivoAtual == null ? "Floresta" : arquivoAtual.getFileName()) + " · " + grafo.quantidadeVertices() + " árvores · foco " + grafo.getVertice(sim.getFoco()).getValor());
        rodada.setText("RODADA " + resumo.getRodada());
        contagens[0].setText(Integer.toString(resumo.getPreservadas())); contagens[1].setText(Integer.toString(resumo.getEmChamas()));
        contagens[2].setText(Integer.toString(resumo.getQueimadas())); contagens[3].setText(Integer.toString(sim.getAreaProtegida().quantidadeNos()));
        StringBuilder texto = new StringBuilder();
        if (sim.isPreservacaoAcionada()) {
            estadoGatilho.setText(String.format("Acionado na rodada %d · %.2f%% queimadas.", sim.getRodadaPreservacao(), sim.getPercentualNoAcionamento()));
            texto.append(estadoGatilho.getText()).append('\n'); int numero = 1;
            for (var grupo : sim.getGruposCandidatos()) texto.append("Grupo no acionamento ").append(numero++).append(": ").append(grupo).append('\n');
            texto.append(sim.getAreaProtegida().estaVazia() ? "Não havia árvores preservadas disponíveis."
                    : "Área protegida até reiniciar: " + sim.getAreaProtegida());
        } else {
            estadoGatilho.setText(String.format("Aguardando %.2f%% · atual: %.2f%%.", sim.getConfiguracao().getPercentualGatilho(), sim.getPercentualQueimadas()));
            texto.append(estadoGatilho.getText()).append("\nO agrupamento ainda não foi executado.");
        }
        grupos.setText(texto.toString());
        verdes.getData().clear(); chamas.getData().clear(); queimadas.getData().clear(); historico.getItems().clear();
        for (ResumoRodada item : controlador.getHistorico()) {
            verdes.getData().add(new XYChart.Data<>(item.getRodada(), item.getPreservadas()));
            chamas.getData().add(new XYChart.Data<>(item.getRodada(), item.getEmChamas()));
            queimadas.getData().add(new XYChart.Data<>(item.getRodada(), item.getQueimadas())); historico.getItems().add(item);
        }
        eixoX.setUpperBound(Math.max(5, sim.getRodada())); eixoX.setTickUnit(Math.max(1, Math.ceil(sim.getRodada() / 8.0)));
        eixoY.setUpperBound(grafo.quantidadeVertices()); eixoY.setTickUnit(Math.max(1, Math.ceil(grafo.quantidadeVertices() / 4.0)));
        atualizarMatriz(); proxima.setDisable(sim.concluida()); executar.setDisable(sim.concluida());
        if (sim.concluida()) {
            pausar(); mensagem(sim.temFocosAtivos() ? "Limite de rodadas atingido. Ainda existem árvores em chamas."
                    : "Incêndio encerrado. Árvores preservadas: " + resumo.getPreservadas() + "; protegidas: " + sim.getAreaProtegida().quantidadeNos() + ".", false);
        } else mensagem("Rodada " + sim.getRodada() + " · semente " + sim.getConfiguracao().getSemente() + " · a área protegida permanece imune até reiniciar.", false);
    }

    private void atualizarMatriz() {
        var grafo = controlador.getGrafo(); int n = grafo.quantidadeVertices(), largura = 7;
        for (int i = 0; i < n; i++) {
            largura = Math.max(largura, grafo.getVertice(i).getValor().toString().length() + 2);
            for (int j = 0; j < n; j++) if (grafo.temAresta(i, j)) largura = Math.max(largura, Float.toString(grafo.getPesoAresta(i, j)).length() + 2);
        }
        String formato = "%" + largura + "s"; StringBuilder texto = new StringBuilder("MATRIZ DE ADJACÊNCIA · pesos em metros; 0 = sem conexão\n\n");
        texto.append(String.format(formato, ""));
        for (int i = 0; i < n; i++) texto.append(String.format(formato, grafo.getVertice(i).getValor()));
        for (int i = 0; i < n; i++) {
            texto.append('\n').append(String.format(formato, grafo.getVertice(i).getValor()));
            for (int j = 0; j < n; j++) texto.append(String.format(formato, grafo.temAresta(i, j) ? Float.toString(grafo.getPesoAresta(i, j)) : "0"));
        }
        ArvoreFlorestal origem = grafo.getVertice(controlador.getSimulacao().getFoco()).getValor();
        texto.append("\n\nBFS a partir de ").append(origem).append(": ").append(grafo.caminharEmLargura(origem));
        int[] niveis = grafo.distanciasEmLargura(origem);
        texto.append("\nNíveis em número de conexões (não metros):\n");
        for (int i = 0; i < n; i++) texto.append(grafo.getVertice(i).getValor()).append(": ").append(niveis[i] == -1 ? "inalcançável" : niveis[i]).append('\n');
        matriz.setText(texto.toString());
    }

    private void iniciarAutomatico() {
        automatico.stop(); automatico.getKeyFrames().setAll(new KeyFrame(Duration.millis(intervalo.getValue()), e -> avancar()));
        automatico.setCycleCount(Timeline.INDEFINITE); automatico.play(); executar.setText("Pausar automático");
    }
    private void alternarAutomatico() {
        if (automatico.getStatus() == javafx.animation.Animation.Status.RUNNING) pausar();
        else if (controlador.carregado() && !controlador.getSimulacao().concluida()) iniciarAutomatico();
    }
    private void pausar() { automatico.stop(); executar.setText("Executar automático"); }
    private void habilitar(boolean ativo) {
        foco.setDisable(!ativo); proxima.setDisable(!ativo); executar.setDisable(!ativo); reiniciar.setDisable(!ativo);
        adicionar.setDisable(!ativo); conectar.setDisable(!ativo);
    }
    private void mensagem(String texto, boolean erro) {
        status.setText(texto); status.setStyle(erro ? "-fx-text-fill: #a33832;" : "");
    }

    private void adicionarArvore() {
        pausar(); TextInputDialog dialogo = new TextInputDialog(); dialogo.setTitle("Adicionar árvore");
        dialogo.setHeaderText("A floresta será reiniciada após adicionar."); dialogo.setContentText("Identificador:"); dialogo.initOwner(getScene().getWindow());
        dialogo.showAndWait().ifPresent(id -> {
            try { controlador.adicionarArvore(id); aposEditar(); mensagem("Árvore adicionada. Estados e proteção reiniciados.", false); }
            catch (Exception erro) { mensagem(erro.getMessage(), true); }
        });
    }

    private void conectarArvores() {
        pausar(); Dialog<ButtonType> dialogo = new Dialog<>(); dialogo.setTitle("Conectar árvores"); dialogo.initOwner(getScene().getWindow());
        dialogo.setHeaderText("Crie ou atualize uma conexão. A execução será reiniciada.");
        ComboBox<ArvoreFlorestal> origem = new ComboBox<>(), destino = new ComboBox<>(); TextField metros = new TextField("100");
        for (int i = 0; i < controlador.getGrafo().quantidadeVertices(); i++) {
            origem.getItems().add(controlador.getGrafo().getVertice(i).getValor()); destino.getItems().add(controlador.getGrafo().getVertice(i).getValor());
        }
        origem.getSelectionModel().selectFirst(); destino.getSelectionModel().selectLast();
        GridPane form = new GridPane(); form.setHgap(12); form.setVgap(12); form.setPadding(new Insets(12));
        form.addRow(0, new Label("Origem"), origem); form.addRow(1, new Label("Destino"), destino); form.addRow(2, new Label("Distância (m)"), metros);
        dialogo.getDialogPane().setContent(form); dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
            try { controlador.conectar(origem.getSelectionModel().getSelectedIndex(), destino.getSelectionModel().getSelectedIndex(), Float.parseFloat(metros.getText().trim().replace(',', '.'))); aposEditar(); mensagem("Conexão atualizada. Estados e proteção reiniciados.", false); }
            catch (Exception erro) { mensagem(erro.getMessage(), true); }
        });
    }

    private void aposEditar() {
        atualizarFocos(); mapa.definir(controlador.getGrafo(), controlador.getSimulacao()); atualizar();
    }

    @Override public void close() { pausar(); }
}
