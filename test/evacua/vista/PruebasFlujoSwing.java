package evacua.vista;

import evacua.edificio.TipoNodo;
import evacua.persistencia.GestorEscenarios;
import evacua.simulacion.TipoDesastre;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

public class PruebasFlujoSwing {
    private final VentanaPrincipal v;
    private final File directorio;
    private final Deque<Consumer<JDialog>> respuestas = new ArrayDeque<>();
    private Throwable error;

    private PruebasFlujoSwing(VentanaPrincipal ventana, File directorio) {
        this.v = ventana;
        this.directorio = directorio;
    }

    private static void exigir(boolean ok, String detalle) {
        if (!ok) throw new AssertionError(detalle);
    }

    private static <T> List<T> componentes(Container raiz, Class<T> tipo) {
        List<T> lista = new ArrayList<>();
        for (Component c : raiz.getComponents()) {
            if (tipo.isInstance(c)) lista.add(tipo.cast(c));
            if (c instanceof Container) lista.addAll(componentes((Container)c, tipo));
        }
        return lista;
    }

    private void pulsar(String nombre) {
        componentes(v, AbstractButton.class).stream().filter(b -> nombre.equals(b.getText()))
                .findFirst().orElseThrow(() -> new AssertionError(nombre)).doClick(0);
        if (error != null) throw new AssertionError(nombre, error);
        exigir(respuestas.isEmpty(), "Faltó abrir un diálogo: " + nombre);
    }

    private void celda(int c) {
        for (int evento : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED})
            v.grid.dispatchEvent(new MouseEvent(v.grid, evento, 0, 0, 2 + c * PanelEdificio.CELL, 2, 1, false));
    }

    private void atender() {
        for (Window w : Window.getWindows()) {
            if (!(w instanceof JDialog) || !w.isShowing()) continue;
            JDialog d = (JDialog)w;
            try {
                Consumer<JDialog> respuesta = respuestas.poll();
                exigir(respuesta != null, "Diálogo inesperado: " + d.getTitle());
                respuesta.accept(d);
            } catch (Throwable t) {
                error = t;
                d.dispose();
            }
            return;
        }
    }

    private static void aceptar(JDialog d) {
        componentes(d, JOptionPane.class).get(0).setValue(JOptionPane.OK_OPTION);
    }

    private void texto(String esperado) {
        respuestas.add(d -> {
            exigir(componentes(d, JTextArea.class).stream().anyMatch(a -> a.getText().contains(esperado)), esperado);
            aceptar(d);
        });
    }

    private void archivo(File f) {
        respuestas.add(d -> {
            JFileChooser selector = componentes(d, JFileChooser.class).get(0);
            selector.setSelectedFile(f);
            selector.approveSelection();
        });
    }

    private void probar() throws Exception {
        exigir(v.isShowing() && v.mapa.pisos == 3 && v.mapa.personas.size() == 9, "Arranque de EVACUA");
        javax.swing.Timer dialogos = new javax.swing.Timer(40, e -> atender());
        dialogos.start();
        try {
            v.mapa = GestorEscenarios.deTexto("HDPS.\n#PERSONAS\n0 0 ADULTO SANO");
            v.actualizarEstado();
            for (String marca : new String[]{"bombero", "Hazmat", "confundida", "incapacitada", "humo", "Fuente de gas", "Dep-###"})
                exigir(componentes(v, JLabel.class).stream().anyMatch(l -> l.getText() != null && l.getText().contains(marca)),
                        "Leyenda: " + marca);
            pulsar("+ Agregar piso");
            exigir(v.pisoActual == 1, "Nuevo piso");
            pulsar("Piso 1");
            pulsar("Deshacer (Ctrl+Z)");
            exigir(v.mapa.pisos == 1, "Deshacer piso");
            for (TipoNodo tipo : new TipoNodo[]{TipoNodo.HABITACION, TipoNodo.PASILLO, TipoNodo.ESCALERA, TipoNodo.SALIDA}) {
                pulsar(tipo.nombre);
                celda(4);
                exigir(v.mapa.n[0][4].tipo == tipo, "Pincel " + tipo);
            }
            pulsar("Colocar / quitar persona");
            celda(4);
            exigir(v.mapa.personas.size() == 2, "Registro");
            celda(4);
            exigir(v.mapa.personas.size() == 1, "Quitar persona");
            pulsar("Bloquear / desbloquear zonas");
            celda(2);
            exigir(v.mapa.n[0][2].bloqueado, "Bloqueo");
            celda(2);
            exigir(!v.mapa.n[0][2].bloqueado, "Desbloqueo");
            pulsar("Estado del nodo");
            respuestas.add(d -> { componentes(d, JCheckBox.class).get(0).setSelected(true); aceptar(d); });
            celda(2);
            exigir(v.mapa.n[0][2].danado, "Estado dañado");
            respuestas.add(d -> {
                componentes(d, JSpinner.class).get(0).setValue(3);
                aceptar(d);
            });
            v.editarConexion();
            exigir(v.mapa.conexiones.size() == 1 && v.mapa.conexiones.get(0).capacidad == 3,
                    "Editor interno de conexiones");
            texto("Dep-001");
            pulsar("Gestionar familiares");
            for (String extension : new String[]{"txt", "json", "xml"}) {
                File f = new File(directorio, "edificio." + extension);
                archivo(f);
                pulsar("Guardar escenario");
                exigir(f.length() > 0, "Guardar " + extension);
                archivo(f);
                pulsar("Cargar escenario");
                exigir(v.mapa.personas.size() == 1 && v.mapa.n[0][2].danado, "Cargar " + extension);
            }
            respuestas.add(PruebasFlujoSwing::aceptar);
            archivo(new File(directorio, "edificio.json"));
            archivo(new File(directorio, "edificio.xml"));
            texto("edificio.xml");
            pulsar("Comparar escenarios");
            texto("TOTAL nodos explorados");
            pulsar("Comparar Dijkstra vs A*");
            v.velocidad.setValue(10);
            exigir(v.timer.getDelay() == 100, "Control de velocidad");
            pulsar("Iniciar emergencia y simular evacuacion");
            pulsar("Detener simulacion");
            exigir(!v.timer.isRunning() && v.motor.tick == 0, "Pausa");
            pulsar("Generar evento aleatorio");
            exigir(v.motor.mapa.n[0][2].bloqueado && !v.mapa.n[0][2].bloqueado, "Evento aislado del editor");
            respuestas.add(d -> {
                for (JComboBox<?> cb : componentes(d, JComboBox.class))
                    if ("A*".equals(cb.getItemAt(0))) cb.setSelectedIndex(1);
                aceptar(d);
            });
            pulsar("Configurar parametros de simulacion");
            exigir(v.motor.params.astar && !v.params.astar && v.estado.getText().contains("Algoritmo: A*"),
                    "El indicador debe mostrar el algoritmo de la ejecución activa");
            pulsar("Volver a edicion");
            exigir(v.motor == null && !v.mapa.n[0][2].bloqueado, "Restaurar editor");
            v.chkTiempoReal.setSelected(false);
            for (TipoDesastre tipo : TipoDesastre.values()) {
                respuestas.add(d -> {
                    for (JComboBox<?> cb : componentes(d, JComboBox.class)) {
                        if (cb.getItemAt(0) instanceof TipoDesastre) cb.setSelectedItem(tipo);
                        if ("Aleatorio".equals(cb.getItemAt(0)) && tipo.requiereOrigen()) cb.setSelectedIndex(1);
                    }
                    aceptar(d);
                });
                pulsar("Configurar parametros de simulacion");
                if (tipo.requiereOrigen()) {
                    exigir(v.seleccionandoOrigen, "Selección de origen en el formulario");
                    celda(0);
                    exigir(!v.seleccionandoOrigen && v.params.colOrigen == 0, "Origen elegido en el plano");
                }
                pulsar("Iniciar emergencia y simular evacuacion");
                exigir(v.motor.tick > 0 && !v.timer.isRunning(), "Ejecución completa de " + tipo);
                texto("Ticks simulados: " + v.motor.tick);
                pulsar("Generar reporte de simulacion");
            }
            respuestas.add(PruebasFlujoSwing::aceptar);
            File individual = new File(directorio, "individual.txt");
            archivo(individual);
            pulsar("Exportar reporte individual por persona");
            exigir(Files.readString(individual.toPath()).contains("P1"), "Reporte individual");
            archivo(directorio);
            pulsar("Exportar reportes de todas las personas");
            exigir(new File(directorio, "reporte_P1.txt").isFile(), "Exportación colectiva");
        } finally {
            dialogos.stop();
            v.timer.stop();
            v.dispose();
        }
    }

    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Flujo Swing no verificado: requiere pantalla.");
            return;
        }
        File directorio = Files.createTempDirectory("evacua-interfaz").toFile();
        evacua.Main.main(args);
        SwingUtilities.invokeAndWait(() -> {
            try {
                VentanaPrincipal ventana = Arrays.stream(Window.getWindows()).filter(VentanaPrincipal.class::isInstance)
                        .map(VentanaPrincipal.class::cast).findFirst().orElseThrow();
                new PruebasFlujoSwing(ventana, directorio).probar();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
        System.out.println("Flujo Swing: edición, persistencia, parámetros, simulaciones consecutivas y reportes OK");
    }
}
