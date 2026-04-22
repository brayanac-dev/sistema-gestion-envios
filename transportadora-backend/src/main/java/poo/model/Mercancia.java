package poo.model;

import java.time.LocalDateTime;
import org.json.JSONObject;
import static java.time.temporal.ChronoUnit.DAYS;

public class Mercancia implements Costeable {
    private String contenido;
    private double ancho, alto, largo;
    private LocalDateTime fechaHoraIngreso;
    private LocalDateTime fechaHoraSalida;
    private String bodega;
    private String id;
    private Cliente cliente;

    // Constructores
    public Mercancia(JSONObject json) {
        this(json.getString("contenido"), json.getDouble("ancho"), json.getDouble("alto"), json.getDouble("largo"),
                LocalDateTime.parse(json.getString("fechaHoraIngreso")),
                LocalDateTime.parse(json.getString("fechaHoraSalida")), json.getString("bodega"),
                new Cliente(json.getJSONObject("cliente")),
                json.getString("id"));
    }

    public Mercancia(String contenido, double ancho, double alto, double largo, LocalDateTime fechaHoraIngreso,
            LocalDateTime fechaHoraSalida, String bodega, Cliente cliente) {
        this(contenido, ancho, alto, largo, fechaHoraIngreso, fechaHoraSalida, bodega, cliente,
                poo.helpers.Utils.getRandomKey(5));
    }

    public Mercancia(String id) {
        this();
        setId(id);
    }

    public Mercancia(Mercancia m) {
        this(m.contenido, m.ancho, m.alto, m.largo, m.fechaHoraIngreso, m.fechaHoraSalida, m.bodega, m.cliente, m.id);
    }

    public Mercancia() {
        this("", 0, 0, 0, LocalDateTime.now(), LocalDateTime.now(), "", new Cliente(), "id");
    }

    public Mercancia(String contenido, double ancho, double alto, double largo, LocalDateTime fechaHoraIngreso,
            LocalDateTime fechaHoraSalida, String bodega, Cliente cliente, String id) {
        this.contenido = contenido;
        this.ancho = ancho;
        this.alto = alto;
        this.largo = largo;
        this.fechaHoraIngreso = fechaHoraIngreso;
        this.fechaHoraSalida = fechaHoraSalida;
        this.bodega = bodega;
        this.cliente = cliente;
        this.id = id;

    }

    // Getters and Setters
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public double getAncho() {
        return ancho;
    }

    public void setAncho(double ancho) {
        this.ancho = ancho;
    }

    public double getAlto() {
        return alto;
    }

    public void setAlto(double alto) {
        this.alto = alto;
    }

    public double getLargo() {
        return largo;
    }

    public void setLargo(double largo) {
        this.largo = largo;
    }

    public LocalDateTime getFechaHoraIngreso() {
        return fechaHoraIngreso;
    }

    public void setFechaHoraIngreso(LocalDateTime fechaHoraIngreso) {
        this.fechaHoraIngreso = fechaHoraIngreso;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
    }

    public String getBodega() {
        return bodega;
    }

    public void setBodega(String bodega) {
        this.bodega = bodega;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getDias() {
        long dias = DAYS.between(getFechaHoraIngreso(), getFechaHoraSalida());
        if (dias < 1) {
            dias = 1;
        }
        return dias;
    }

    public double getVolumen() {
        double volumen = (getAlto() * getAncho() * getLargo());
        volumen = Math.round(volumen * 1000.0) / 1000.0; // Redondea a 3 decimales
        return volumen;
    }

    // Otros metodos
    @Override
    public double getCosto() {
        double volumen = getVolumen();
        if (getVolumen() < 0.125) {
            volumen = 0.125;
        }
        double valor = (getDias() * volumen * 10000);
        return valor;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return this.id.equals(((Mercancia) obj).id);
    }

    @Override
    public String toString() {
        return (new JSONObject(this)).toString(2);
    }

    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }

    @Override
    public String toJSON() {
        return this.toJSONObject().toString();
    }
}
