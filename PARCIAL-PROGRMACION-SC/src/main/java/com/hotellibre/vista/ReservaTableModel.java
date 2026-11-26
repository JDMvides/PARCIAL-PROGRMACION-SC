package com.hotellibre.vista;

import com.hotellibre.persistencia.ReservaDAO;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.util.List;

public class ReservaTableModel extends AbstractTableModel {
    private static final String[] COLUMNAS = {
            "ID", "Huésped", "Habitación", "Tipo", "Entrada", "Salida",
            "Personas", "Alojamiento", "Opcionales", "Minibar + IVA", "Total"
    };

    private List<ReservaDAO.RegistroReserva> reservas = List.of();

    public void setReservas(List<ReservaDAO.RegistroReserva> reservas) {
        this.reservas = List.copyOf(reservas);
        fireTableDataChanged();
    }

    public ReservaDAO.RegistroReserva getRegistroAt(int fila) {
        return reservas.get(fila);
    }

    @Override
    public int getRowCount() {
        return reservas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return switch (columna) {
            case 0 -> Long.class;
            case 6 -> Integer.class;
            case 7, 8, 9, 10 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        ReservaDAO.RegistroReserva registro = reservas.get(fila);
        var reserva = registro.reserva();
        return switch (columna) {
            case 0 -> registro.id();
            case 1 -> reserva.getHuesped();
            case 2 -> reserva.getHabitacion().getNumero();
            case 3 -> reserva.getHabitacion().getTipo();
            case 4 -> reserva.getFechaEntrada().toString();
            case 5 -> reserva.getFechaSalida().toString();
            case 6 -> reserva.getPersonas();
            case 7 -> reserva.calcularAlojamiento();
            case 8 -> reserva.calcularOpcionales();
            case 9 -> reserva.getMinibarConIVA();
            case 10 -> reserva.calcularTotal();
            default -> throw new IndexOutOfBoundsException("Columna inválida: " + columna);
        };
    }
}