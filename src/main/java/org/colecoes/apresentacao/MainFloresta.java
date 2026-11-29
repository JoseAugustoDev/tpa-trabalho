package org.colecoes.apresentacao;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Screen;

/** Entrada da interface gráfica; Main continua disponível para o console. */
public class MainFloresta extends Application {
    private TelaFloresta tela;

    @Override
    public void start(Stage palco) {
        tela = new TelaFloresta();
        Scene cena = new Scene(tela, 1360, 900);
        cena.getStylesheets().add(MainFloresta.class.getResource("floresta.css").toExternalForm());
        palco.setTitle("Floresta em foco — Simulador de incêndios");
        var area = Screen.getPrimary().getVisualBounds();
        palco.setMinWidth(Math.min(1080, area.getWidth())); palco.setMinHeight(Math.min(740, area.getHeight()));
        palco.setScene(cena); palco.setWidth(Math.min(1360, area.getWidth())); palco.setHeight(Math.min(900, area.getHeight())); palco.show();
    }

    @Override
    public void stop() { if (tela != null) tela.close(); }

    public static void main(String[] args) { launch(args); }
}
