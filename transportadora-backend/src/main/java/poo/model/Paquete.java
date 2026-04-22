package poo.model;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

public class Paquete extends Envio {
    // Constructores
    public Paquete(JSONObject json) {
        this(json.getDouble("peso"), json.getBoolean("fragil"), json.getString("contenido"),
                json.getDouble("valorDeclarado"), new Cliente(json.getJSONObject("remitente")),
                new Cliente(json.getJSONObject("destinatario")), json.getString("nroGuia"), new ArrayList<>());
        JSONArray jsonArray = json.getJSONArray("estados");
        for (int i = 0; i < jsonArray.length(); i++) {
            this.estados.add(new Estado(jsonArray.getJSONObject(i)));
        }
    }

    public Paquete(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario, ArrayList<Estado> estados) {
        this(peso, fragil, contenido, valorDeclarado, remitente, destinatario, poo.helpers.Utils.getRandomKey(5),
                estados);
    }

    public Paquete(String nroGuia) {
        this();
        setNroGuia(nroGuia);
    }

    public Paquete(Envio e) {
        this(e.peso, e.fragil, e.contenido, e.valorDeclarado, e.remitente, e.destinatario, e.nroGuia, e.estados);
    }

    public Paquete() {
        this(0, false, "", 0, new Cliente(), new Cliente(), "", new ArrayList<>());
    }

    public Paquete(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario, String nroGuia, ArrayList<Estado> estados) {
        this.peso = peso;
        this.fragil = fragil;
        this.contenido = contenido;
        this.valorDeclarado = valorDeclarado;
        this.remitente = remitente;
        this.destinatario = destinatario;
        this.nroGuia = nroGuia;
        this.estados = estados;
    }

    // Otros metodos
    @Override
    public double getCosto() {
        return (30 * getPeso()*1000);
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
        return this.nroGuia.equals(((Paquete) obj).nroGuia);
    }

    @Override
    public String toJSON() {
        return this.toJSONObject().toString();
    }

    @Override
    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }

}
