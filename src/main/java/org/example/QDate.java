package org.example;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Random;

public class QDate extends JPanel implements IQDate{
    private JComboBox<Integer> comboDia;
    private JComboBox<String> comboMes;
    private JTextField campoAnio;
    private int intentos = 0;

    public QDate() {
        setLayout(new FlowLayout());
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        comboDia = new JComboBox<>();
        comboMes = new JComboBox<>(new String[]{
                "Enero", "Febrero", "Marzo", "Abril",
                "Mayo", "Junio", "Julio", "Agosto",
                "Septiembre", "Octubre", "Noviembre", "Diciembre"
        });
        campoAnio = new JTextField(5);

        for (int i = 1; i <= 31; i++) comboDia.addItem(i);

        add(new JLabel("Día:"));
        add(comboDia);
        add(new JLabel("Mes:"));
        add(comboMes);
        add(new JLabel("Año:"));
        add(campoAnio);
    }


    @Override
    public void setDate(int year, int month, int day) throws QDateException {
        validarFecha(year, month, day);
        comboDia.setSelectedItem(day);
        comboMes.setSelectedIndex(month - 1);
        campoAnio.setText(String.valueOf(year));
    }

    @Override
    public void setDate(Date date) throws QDateException {
        if (date == null) {
            throw new QDateException("Fecha incompleta: el objeto Date es nulo");
        }
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        setDate(localDate.getYear(), localDate.getMonthValue(), localDate.getDayOfMonth());
    }

    @Override
    public void generateDateInRange(int year_begin, int year_end) throws QDateException {
        if (year_begin > year_end)
            throw new QDateException("El rango de años es incorrecto");

        Random random = new Random();
        int year = year_begin + random.nextInt(year_end - year_begin + 1);
        int month = 1 + random.nextInt(12);

        int maxDay = diasEnMes(month, year);
        int day = 1 + random.nextInt(maxDay);

        setDate(year, month, day);
    }

    @Override
    public Date getDate() {
        try {
            int year = getYear();
            int month = getMonth();
            int day = getDay();
            validarFecha(year, month, day);

            LocalDate localDate = LocalDate.of(year, month, day);
            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (QDateException e) {
            return null;
        }
    }

    @Override
    public int getYear() {
        String texto = campoAnio.getText().trim();
        if (texto.isEmpty()) return 0;
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public int getMonth() {
        return comboMes.getSelectedIndex() + 1;
    }

    @Override
    public int getDay() {
        Integer dia = (Integer) comboDia.getSelectedItem();
        return dia != null ? dia : 0;
    }

    @Override
    public int getIntentos() {
        return intentos;
    }


    private void validarFecha(int year, int month, int day) throws QDateException {
        intentos++;

        if (year == 0 || month == 0 || day == 0) {
            throw new QDateException("Fecha incompleta: falta día, mes o año");
        }

        if (month < 1 || month > 12) {
            throw new QDateException("Mes incorrecto");
        }

        int maxDia = diasEnMes(month, year);
        if (day < 1 || day > maxDia) {
            if (month == 2 && day == 29 && !esBisiesto(year)) {
                throw new QDateException("Fecha imposible: 29 de febrero de un año no bisiesto");
            } else {
                throw new QDateException("Fecha incorrecta: el día no existe en ese mes");
            }
        }
    }

    private boolean esBisiesto(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    private int diasEnMes(int mes, int anio) {
        switch (mes) {
            case 2:
                return esBisiesto(anio) ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }
}
