package poo.model;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

public class Caja extends Envio {
    private double ancho, alto, largo;

    // Constructores
    public Caja(JSONObject json) {
        this(json.getDouble("peso"), json.getBoolean("fragil"), json.getString("contenido"),
                json.getDouble("valorDeclarado"), new Cliente(json.getJSONObject("remitente")),
                new Cliente(json.getJSONObject("destinatario")), json.getString("nroGuia"), new ArrayList<>(),
                json.getDouble("ancho"), json.getDouble("alto"), json.getDouble("largo"));
        JSONArray jsonArray = json.getJSONArray("estados");
        for (int i = 0; i < jsonArray.length(); i++) {
            this.estados.add(new Estado(jsonArray.getJSONObject(i)));
        }
    }

    public Caja(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario,
            ArrayList<Estado> estados, double ancho, double alto, double largo) {
        this(peso, fragil, contenido, valorDeclarado, remitente, destinatario, poo.helpers.Utils.getRandomKey(5),
                estados, ancho, alto, largo);

    }

    public Caja(String nroGuia) {
        this();
        setNroGuia(nroGuia);
    }

    public Caja(Caja c) {
        this(c.peso, c.fragil, c.contenido, c.valorDeclarado, c.remitente, c.destinatario, c.nroGuia, c.estados,
                c.ancho, c.alto, c.largo);
    }

    public Caja() {
        this(0, false, "", 0, new Cliente(), new Cliente(), "", new ArrayList<>(), 0, 0, 0);
    }

    public Caja(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario, String nroGuia,
            ArrayList<Estado> estados, double ancho, double alto, double largo) {
        super(peso, fragil, contenido, valorDeclarado, remitente, destinatario, nroGuia, estados);
        this.ancho = ancho;
        this.alto = alto;
        this.largo = largo;
    }

    // Getters and Setters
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

    public double getVolumen() {
        double volumen = (getAlto() * getAncho() * getLargo());
        volumen = Math.round(volumen * 1000.0) / 1000.0; // Redondea a 3 decimales
        return volumen;
    }

    // Otros metodos
    
    @Override
    public double getCosto() {
        double volumen = getVolumen();
        double valor = 0;
        if (volumen <= 0.5) {
            valor = 10000 + (500 * peso);
        } else if (volumen <= 1) {
            valor = 12000 + (500 * peso);
        } else if (volumen <= 3) {
            valor = 15000 + (500 * peso);
        } else if (volumen <= 6) {
            valor = 25000 + (500 * peso);
        } else if (volumen <= 10) {
            valor = 30000 + (500 * peso);
        } else {
            valor = 10000 * (volumen / 10) + (500 * peso);
        }
        return valor;
    }

    @Override
    public String toString() {
        return (new JSONObject(this)).toString(2);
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
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        return this.nroGuia.equals(((Caja) obj).nroGuia);
    }

    @Override
    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }

    @Override
    public String toJSON() {
        return this.toJSONObject().toString();
    }

}
