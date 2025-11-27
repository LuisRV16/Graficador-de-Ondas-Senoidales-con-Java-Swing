package gui;

// @author LuisR

import javax.swing.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class Graficador extends JFrame {

    private XYSeriesCollection dataset; // Es el conjunto de datos en el que todas las series de ondas se encuentran almacenadas

    private JFreeChart grafico; // Este es el gráfico
    private ChartPanel panelGrafico; // Este es el panel del gráfico

    private List<XYSeries> ondas; // Esta lista almacena todas las ondas (excepto ondas producto de una suma)

    private List<Comparable> keys; // Esta lista guarda todos los nombre de las ondas

    private List<double[]> datosOndas; // Esta lista almacena la amplitud y frecuencia de cada onda

    public Graficador(String titulo) {

        super(titulo);

        // Se crea la instancia de los objetos
        ondas = new ArrayList<>();
        keys = new ArrayList<>();
        datosOndas = new ArrayList<>();
        dataset = new XYSeriesCollection();
        /* 
               se indica que el objeto será utilizado para para generar un
               gráfico de líneas con ejes cartesianos en el que se pueden 
               representar series de datos XY (puntos bidimensionales).
         */
        grafico = ChartFactory.createXYLineChart(
                "Graficador de Ondas Senoidales", // Título del gráfico
                "Tiempo", // Etiqueta del eje X
                "Amplitud", // Etiqueta del eje Y
                dataset,
                PlotOrientation.VERTICAL,
                true, // Leyenda
                true,
                false
        );

        panelGrafico = new ChartPanel(grafico);
        panelGrafico.setPreferredSize(new Dimension(800, 600));

        // Se crean los botones para agregar y eliminar ondas senoidales
        JButton btnAñadirOnda = new JButton("Agregar Onda");
        btnAñadirOnda.addActionListener((ActionEvent e) -> {
            insertarOnda();
        });

        JButton btnSumarOnda = new JButton("Sumar Onda");
        btnSumarOnda.addActionListener((ActionEvent e) -> {
            sumarOndas();
        });

        JButton btnEliminarOnda = new JButton("Eliminar Onda");
        btnEliminarOnda.addActionListener((ActionEvent e) -> {
            eliminarOnda();
        });

        JButton btnOndas = new JButton("Ondas Predefinidas");
        btnOndas.addActionListener((ActionEvent e) -> {
            ondas();
        });

        // Se agregan los botones a un panel exclusivamente para estos
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnAñadirOnda);
        panelBotones.add(btnEliminarOnda);
        panelBotones.add(btnSumarOnda);
        panelBotones.add(btnOndas);

        // Se establece el diseño del Panel principal
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panelGrafico, BorderLayout.CENTER);
        getContentPane().add(panelBotones, BorderLayout.SOUTH);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    }

    private void insertarOnda() {

        XYSeries onda = new XYSeries("Onda " + (ondas.size() + 1));

        double[] datosOnda = {Math.random() * 10, Math.random() * 5};

        for (double x = 0; x <= 1; x += 0.001) {

            double y = datosOnda[0] * Math.sin(datosOnda[1] * x * 6.289475);

            onda.add(x, y);

        }

        ondas.add(onda);
        datosOndas.add(datosOnda);
        keys.add(onda.getKey());
        dataset.addSeries(onda);

    }

    private void ondas() {

        XYSeries onda1 = new XYSeries("Onda " + (ondas.size() + 1));

        XYSeries onda2 = new XYSeries("Onda " + (ondas.size() + 2));

        double amplitud = 5;
        double frecuencia = 4;

        double[] datosOnda1 = {amplitud, frecuencia};

        double amplitud1 = 10;
        double frecuencia1 = 2;

        double[] datosOnda2 = {amplitud1, frecuencia1};

        for (double x = 0; x <= 1; x += 0.001) {

            double y1 = amplitud * Math.sin(frecuencia * x * 6.289475);

            double y2 = amplitud1 * Math.sin(frecuencia1 * x * 6.289475);

            onda1.add(x, y1);

            onda2.add(x, y2);

        }

        ondas.add(onda1);
        keys.add(onda1.getKey());
        datosOndas.add(datosOnda1);
        dataset.addSeries(onda1);

        ondas.add(onda2);
        keys.add(onda2.getKey());
        datosOndas.add(datosOnda2);
        dataset.addSeries(onda2);

    }

    private void sumarOndas() {

        try {
            
            XYSeries ondaResultante = new XYSeries("Onda " + (ondas.size() - 1)
                    + "+" + (ondas.size()));

            int[] ondasSum = {ondas.size() - 1, ondas.size() - 2};

            double[] datosOnda1 = datosOndas.get(ondasSum[0]);
            double[] datosOnda2 = datosOndas.get(ondasSum[1]);

            for (double x = 0; x <= 1; x += 0.01) {

                double y = datosOnda1[0] * Math.sin(datosOnda1[1] * x * 6.289475)
                        + datosOnda2[0] * Math.sin(datosOnda2[1] * x * 6.289475);

                ondaResultante.add(x, y);

            }

            keys.add(ondaResultante.getKey());
            dataset.addSeries(ondaResultante);
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, """
                                                La onda generada a partir
                                                de esta suma ya existe.""",
                    "La onda ya existe", JOptionPane.ERROR_MESSAGE);
        } catch (IndexOutOfBoundsException e) {
            JOptionPane.showMessageDialog(null, """
                                                Ondas gráficadas insuficientes
                                                para realizar una suma.""",
                    "Ondas insuficientes", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void eliminarOnda() {

        if (dataset.getSeriesCount() != 0) {

            Comparable ondaKey = keys.remove(keys.size() - 1);

            dataset.removeSeries(dataset.getSeries(ondaKey));

            if (ondas.get(ondas.size() - 1).getKey().equals(ondaKey)) {
                ondas.remove(ondas.size() - 1);
            }

        } else {
            JOptionPane.showMessageDialog(null,
                    "No hay ondas en el gráfico a eliminar",
                    "Gráfico vacío", JOptionPane.WARNING_MESSAGE);
        }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Graficador interfaz = new Graficador("Graficador de Ondas Senoidales");
            interfaz.setVisible(true);
        });
    }
}
