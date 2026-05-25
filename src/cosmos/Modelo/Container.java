package cosmos.Modelo;

import javax.swing.JFrame;

public class Container extends JFrame {

    // Construtor: Inicializa a Janela do Sistema Operacional.
    public Container() {
        add(new Fase());
        setTitle("Cosmos 2D"); // Deixei o nome com mais "cara de projeto"
        setSize(1024, 728);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        this.setResizable(false);
        setVisible(true);
    }

    // Ponto de entrada (Entry Point) da Aplicação Java.
    public static void main(String[] args) {
        new Container();
    }
}