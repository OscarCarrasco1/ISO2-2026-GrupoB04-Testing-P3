package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import es.uclm.esi.iso2.riego.excepciones.HoraInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException;

/**
 * Datos de entrada del invernadero. Las comprobaciones se hacen en el
 * constructor a través de los setters, así un objeto LecturaSensores
 * siempre es válido.
 */
public final class LecturaSensores {

    public static final double HUMEDAD_MIN = 0.0;
    public static final double HUMEDAD_MAX = 100.0;
    public static final double TEMPERATURA_MIN = -50.0;
    public static final double TEMPERATURA_MAX = 60.0;

    private double humedad;
    private double temperatura;
    private boolean previsionLluvia;
    private LocalTime hora;

    public LecturaSensores(double humedad, double temperatura, boolean previsionLluvia, LocalTime hora)
            throws LecturaInvalidaException {
        setHumedad(humedad);
        setTemperatura(temperatura);
        setPrevisionLluvia(previsionLluvia);
        setHora(hora);
    }

    public double getHumedad() {
        return humedad;
    }

    public void setHumedad(double humedad) throws HumedadInvalidaException {
        if (Double.isNaN(humedad) || humedad < HUMEDAD_MIN || humedad > HUMEDAD_MAX) {
            throw new HumedadInvalidaException(
                    "La humedad debe estar entre " + HUMEDAD_MIN + " y " + HUMEDAD_MAX + " %: " + humedad);
        }
        this.humedad = humedad;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) throws TemperaturaInvalidaException {
        if (Double.isNaN(temperatura) || temperatura < TEMPERATURA_MIN || temperatura > TEMPERATURA_MAX) {
            throw new TemperaturaInvalidaException(
                    "La temperatura debe estar entre " + TEMPERATURA_MIN + " y " + TEMPERATURA_MAX + " ºC: "
                            + temperatura);
        }
        this.temperatura = temperatura;
    }

    public boolean isPrevisionLluvia() {
        return previsionLluvia;
    }

    public void setPrevisionLluvia(boolean previsionLluvia) {
        this.previsionLluvia = previsionLluvia;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) throws HoraInvalidaException {
        if (hora == null) {
            throw new HoraInvalidaException("La hora no puede ser nula");
        }
        this.hora = hora;
    }

    @Override
    public String toString() {
        return "LecturaSensores[humedad=" + humedad + "%, temperatura=" + temperatura + "ºC, lluvia="
                + previsionLluvia + ", hora=" + hora + "]";
    }
}
