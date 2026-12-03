package pt.poo.margemsul.interfacegrafica;

import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** Apresenta a fotografia temporária do participante ou a sua inicial. */
public final class VistaAvatar extends StackPane {
    private final double tamanho;

    public VistaAvatar(double tamanho) {
        this.tamanho = tamanho;
        setMinSize(tamanho, tamanho);
        setPrefSize(tamanho, tamanho);
        setMaxSize(tamanho, tamanho);
        getStyleClass().add("vista-avatar");
    }

    /** Atualiza o retrato, mantendo uma inicial colorida como alternativa. */
    public void atualizar(Image fotografia, String nome, String cor) {
        getChildren().clear();
        Circle fundo = new Circle(tamanho / 2, Color.web(cor));
        Label inicial = new Label(nome == null || nome.isBlank()
                ? "?" : nome.trim().substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        inicial.setTextFill(Color.WHITE);
        inicial.setStyle("-fx-font-weight: 900; -fx-font-size: " + Math.max(8, tamanho * 0.40) + "px;");
        getChildren().addAll(fundo, inicial);

        if (fotografia != null && !fotografia.isError()) {
            ImageView imagem = new ImageView(fotografia);
            imagem.setViewport(recorteQuadrado(fotografia));
            imagem.setFitWidth(tamanho);
            imagem.setFitHeight(tamanho);
            imagem.setPreserveRatio(false);
            imagem.setSmooth(true);
            imagem.setClip(new Circle(tamanho / 2, tamanho / 2, tamanho / 2));
            getChildren().add(imagem);
        }

        Circle contorno = new Circle(tamanho / 2 - 0.8, Color.TRANSPARENT);
        contorno.setStroke(Color.WHITE);
        contorno.setStrokeWidth(Math.max(1, tamanho * 0.06));
        setAccessibleText("Fotografia de " + (nome == null ? "jogador" : nome));
        getChildren().add(contorno);
    }

    private static Rectangle2D recorteQuadrado(Image imagem) {
        double largura = imagem.getWidth();
        double altura = imagem.getHeight();
        if (largura <= 0 || altura <= 0) return null;
        if (largura > altura) {
            double margem = (largura - altura) / 2;
            return new Rectangle2D(margem, 0, altura, altura);
        }
        double margem = (altura - largura) / 2;
        return new Rectangle2D(0, margem, largura, largura);
    }
}
