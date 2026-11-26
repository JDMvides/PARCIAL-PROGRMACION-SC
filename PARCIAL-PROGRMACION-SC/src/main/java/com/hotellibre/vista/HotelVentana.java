package com.hotellibre.vista;

import com.hotellibre.excepciones.CapacidadExcedidaException;
import com.hotellibre.excepciones.FechasInvalidasException;
import com.hotellibre.excepciones.HabitacionOcupadaException;
import com.hotellibre.modelo.ConMinibar;
import com.hotellibre.modelo.Doble;
import com.hotellibre.modelo.Habitacion;
import com.hotellibre.modelo.Reserva;
import com.hotellibre.modelo.ReservaBuilder;
import com.hotellibre.modelo.Sencilla;
import com.hotellibre.modelo.Suite;
import com.hotellibre.persistencia.ReservaDAO;
import com.hotellibre.servicio.ReservaService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class HotelVentana extends JFrame {
    private final ReservaService servicio;
    private final ReservaTableModel modeloTabla = new ReservaTableModel();
    private final JTable tablaReservas = new JTable(modeloTabla);
    private final JTextField campoHuesped = new JTextField(18);
    private final JComboBox<OpcionHabitacion> comboHabitacion = new JComboBox<>();
    private final JTextField campoEntrada = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField campoSalida = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final JSpinner spinnerPersonas = new JSpinner(new SpinnerNumberModel(1, 1, 4, 1));
    private final JCheckBox checkDesayuno = new JCheckBox("Desayuno");
    private final JCheckBox checkParqueadero = new JCheckBox("Parqueadero");
    private final JCheckBox checkSalidaTardia = new JCheckBox("Salida tardía");
    private final JTextField campoMinibar = new JTextField("0", 10);
    private final JTextField campoFechaConsulta = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField campoMesConsulta = new JTextField(YearMonth.now().toString(), 7);
    private final JButton botonGuardar = new JButton("Guardar");
    private Long reservaSeleccionadaId;

    public HotelVentana(ReservaService servicio) {
        super("HotelLibre - Gestión de reservas");
        this.servicio = Objects.requireNonNull(servicio);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 620));
        setSize(1150, 720);
        setLocationRelativeTo(null);

        cargarOpcionesHabitacion();
        setContentPane(crearContenido());
        configurarTabla();
        agregarEventos();
        actualizarCamposSegunHabitacion();
        refrescarTabla();
    }

    private JPanel crearContenido() {
        JPanel principal = new JPanel(new BorderLayout(8, 8));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(0, 4, 8, 6));
        formulario.setBorder(BorderFactory.createTitledBorder("Datos de la reserva"));
        agregarCampo(formulario, "Huésped", campoHuesped);
        agregarCampo(formulario, "Habitación", comboHabitacion);
        agregarCampo(formulario, "Entrada (AAAA-MM-DD)", campoEntrada);
        agregarCampo(formulario, "Salida (AAAA-MM-DD)", campoSalida);
        agregarCampo(formulario, "Personas", spinnerPersonas);
        agregarCampo(formulario, "Minibar ($)", campoMinibar);
        formulario.add(new JLabel("Opcionales"));
        formulario.add(checkDesayuno);
        formulario.add(checkParqueadero);
        formulario.add(checkSalidaTardia);

        JButton botonNueva = new JButton("Nueva / Limpiar");
        JButton botonEliminar = new JButton("Eliminar");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(botonNueva);
        acciones.add(botonGuardar);
        acciones.add(botonEliminar);

        JPanel consultas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        consultas.setBorder(BorderFactory.createTitledBorder("Consultas de negocio"));
        JButton botonOcupadas = new JButton("Habitaciones ocupadas");
        JButton botonIngresos = new JButton("Ingresos por tipo");
        consultas.add(new JLabel("Fecha (AAAA-MM-DD):"));
        consultas.add(campoFechaConsulta);
        consultas.add(botonOcupadas);
        consultas.add(new JLabel("Mes (AAAA-MM):"));
        consultas.add(campoMesConsulta);
        consultas.add(botonIngresos);

        JPanel zonaInferior = new JPanel(new BorderLayout());
        zonaInferior.add(acciones, BorderLayout.NORTH);
        zonaInferior.add(consultas, BorderLayout.SOUTH);

        principal.add(formulario, BorderLayout.NORTH);
        principal.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);
        principal.add(zonaInferior, BorderLayout.SOUTH);

        botonNueva.addActionListener(evento -> limpiarFormulario());
        botonEliminar.addActionListener(evento -> eliminarSeleccionada());
        botonOcupadas.addActionListener(evento -> consultarOcupadas());
        botonIngresos.addActionListener(evento -> consultarIngresos());
        return principal;
    }

    private void cargarOpcionesHabitacion() {
        comboHabitacion.setModel(new DefaultComboBoxModel<>(new OpcionHabitacion[]{
                new OpcionHabitacion(new Sencilla("204", 2)),
                new OpcionHabitacion(new Doble("310", 3)),
                new OpcionHabitacion(new Suite("501", 5)),
                new OpcionHabitacion(new Suite("502", 5))
        }));
    }

    private void configurarTabla() {
        tablaReservas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tablaReservas.setAutoCreateRowSorter(true);
        tablaReservas.setFillsViewportHeight(true);
        tablaReservas.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarSeleccionDeTabla();
            }
        });
    }

    private void agregarEventos() {
        comboHabitacion.addActionListener(evento -> actualizarCamposSegunHabitacion());
        botonGuardar.addActionListener(evento -> guardar());
    }

    private void actualizarCamposSegunHabitacion() {
        OpcionHabitacion opcion = (OpcionHabitacion) comboHabitacion.getSelectedItem();
        if (opcion == null) {
            return;
        }
        Habitacion habitacion = opcion.habitacion();
        spinnerPersonas.setModel(new SpinnerNumberModel(1, 1, habitacion.getCapacidad(), 1));
        boolean permiteMinibar = habitacion instanceof ConMinibar;
        campoMinibar.setEnabled(permiteMinibar);
        if (!permiteMinibar) {
            campoMinibar.setText("0");
        }
    }

    private void guardar() {
        try {
            ReservaBuilder builder = construirBuilder();
            if (reservaSeleccionadaId == null) {
                servicio.crear(builder);
                mostrarMensaje("Reserva guardada.");
            } else {
                servicio.actualizar(reservaSeleccionadaId, builder);
                mostrarMensaje("Reserva actualizada.");
            }
            limpiarFormulario();
            refrescarTabla();
        } catch (SQLException | FechasInvalidasException | CapacidadExcedidaException
                 | HabitacionOcupadaException | DateTimeParseException
                 | IllegalArgumentException | IllegalStateException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private ReservaBuilder construirBuilder() {
        OpcionHabitacion opcion = (OpcionHabitacion) comboHabitacion.getSelectedItem();
        if (opcion == null) {
            throw new IllegalStateException("Seleccione una habitación");
        }
        String textoMinibar = campoMinibar.getText().trim();
        BigDecimal minibar = textoMinibar.isEmpty() ? BigDecimal.ZERO : new BigDecimal(textoMinibar);

        ReservaBuilder builder = new ReservaBuilder()
                .conHuesped(campoHuesped.getText().trim())
                .conHabitacion(opcion.habitacion())
                .conFechas(
                        LocalDate.parse(campoEntrada.getText().trim()),
                        LocalDate.parse(campoSalida.getText().trim()))
                .conPersonas((Integer) spinnerPersonas.getValue())
                .conMinibar(minibar);
        if (checkDesayuno.isSelected()) {
            builder.conDesayuno();
        }
        if (checkParqueadero.isSelected()) {
            builder.conParqueadero();
        }
        if (checkSalidaTardia.isSelected()) {
            builder.conSalidaTardia();
        }
        return builder;
    }

    private void cargarSeleccionDeTabla() {
        int filaSeleccionada = tablaReservas.getSelectedRow();
        if (filaSeleccionada < 0) {
            reservaSeleccionadaId = null;
            botonGuardar.setText("Guardar");
            return;
        }

        int filaModelo = tablaReservas.convertRowIndexToModel(filaSeleccionada);
        ReservaDAO.RegistroReserva registro = modeloTabla.getRegistroAt(filaModelo);
        Reserva reserva = registro.reserva();
        reservaSeleccionadaId = registro.id();
        campoHuesped.setText(reserva.getHuesped());
        seleccionarHabitacion(reserva.getHabitacion().getNumero());
        campoEntrada.setText(reserva.getFechaEntrada().toString());
        campoSalida.setText(reserva.getFechaSalida().toString());
        spinnerPersonas.setValue(reserva.getPersonas());
        checkDesayuno.setSelected(reserva.tieneDesayuno());
        checkParqueadero.setSelected(reserva.tieneParqueadero());
        checkSalidaTardia.setSelected(reserva.tieneSalidaTardia());
        campoMinibar.setText(reserva.getConsumoMinibar().toPlainString());
        botonGuardar.setText("Actualizar");
    }

    private void seleccionarHabitacion(String numero) {
        for (int indice = 0; indice < comboHabitacion.getItemCount(); indice++) {
            OpcionHabitacion opcion = comboHabitacion.getItemAt(indice);
            if (opcion.habitacion().getNumero().equals(numero)) {
                comboHabitacion.setSelectedIndex(indice);
                return;
            }
        }
        mostrarError("La habitación " + numero + " no está disponible en el formulario.");
    }

    private void eliminarSeleccionada() {
        if (reservaSeleccionadaId == null) {
            mostrarError("Seleccione una reserva de la tabla antes de eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar la reserva seleccionada?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            servicio.eliminar(reservaSeleccionadaId);
            limpiarFormulario();
            refrescarTabla();
            mostrarMensaje("Reserva eliminada.");
        } catch (SQLException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void consultarOcupadas() {
        try {
            LocalDate fecha = LocalDate.parse(campoFechaConsulta.getText().trim());
            List<ReservaDAO.RegistroReserva> ocupadas = servicio.consultarOcupadas(fecha);
            Object[][] filas = ocupadas.stream()
                    .map(registro -> {
                        Reserva reserva = registro.reserva();
                        return new Object[]{
                                reserva.getHabitacion().getNumero(),
                                reserva.getHabitacion().getTipo(),
                                reserva.getHuesped(),
                                reserva.getFechaEntrada(),
                                reserva.getFechaSalida()
                        };
                    })
                    .toArray(Object[][]::new);
            mostrarTablaConsulta(
                    "Habitaciones ocupadas el " + fecha,
                    new String[]{"Habitación", "Tipo", "Huésped", "Entrada", "Salida"},
                    filas);
        } catch (SQLException | DateTimeParseException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void consultarIngresos() {
        try {
            YearMonth mes = YearMonth.parse(campoMesConsulta.getText().trim());
            Object[][] filas = servicio.consultarIngresos(mes).stream()
                    .map(ingreso -> new Object[]{ingreso.tipoHabitacion(), ingreso.ingreso()})
                    .toArray(Object[][]::new);
            mostrarTablaConsulta(
                    "Ingresos de alojamiento en " + mes,
                    new String[]{"Tipo de habitación", "Ingreso"},
                    filas);
        } catch (SQLException | DateTimeParseException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void mostrarTablaConsulta(String titulo, String[] columnas, Object[][] filas) {
        DefaultTableModel modelo = new DefaultTableModel(filas, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setFillsViewportHeight(true);
        JScrollPane contenido = new JScrollPane(tabla);
        contenido.setPreferredSize(new Dimension(650, 250));
        JOptionPane.showMessageDialog(this, contenido, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void refrescarTabla() {
        try {
            modeloTabla.setReservas(servicio.listar());
        } catch (SQLException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void limpiarFormulario() {
        reservaSeleccionadaId = null;
        tablaReservas.clearSelection();
        campoHuesped.setText("");
        campoEntrada.setText(LocalDate.now().toString());
        campoSalida.setText(LocalDate.now().plusDays(1).toString());
        comboHabitacion.setSelectedIndex(0);
        spinnerPersonas.setValue(1);
        checkDesayuno.setSelected(false);
        checkParqueadero.setSelected(false);
        checkSalidaTardia.setSelected(false);
        campoMinibar.setText("0");
        botonGuardar.setText("Guardar");
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "HotelLibre", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }

    private void agregarCampo(JPanel panel, String etiqueta, java.awt.Component componente) {
        panel.add(new JLabel(etiqueta, SwingConstants.RIGHT));
        panel.add(componente);
    }

    private record OpcionHabitacion(Habitacion habitacion) {
        @Override
        public String toString() {
            return habitacion.getNumero() + " - " + habitacion.getTipo()
                    + " (capacidad " + habitacion.getCapacidad() + ")";
        }
    }
}
