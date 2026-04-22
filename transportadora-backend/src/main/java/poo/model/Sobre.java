package poo.model;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

public class Sobre extends Envio {
    private boolean certificado;

    // Constructores
    public Sobre(JSONObject json) {
        this(json.getDouble("peso"), json.getBoolean("fragil"), json.getString("contenido"),
                json.getDouble("valorDeclarado"), new Cliente(json.getJSONObject("remitente")),
                new Cliente(json.getJSONObject("destinatario")), json.getString("nroGuia"), new ArrayList<>(),
                json.getBoolean("certificado"));
        JSONArray jsonArray = json.getJSONArray("estados");
        for (int i = 0; i < jsonArray.length(); i++) {
            this.estados.add(new Estado(jsonArray.getJSONObject(i)));
        }
    }

    public Sobre(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario,
            ArrayList<Estado> estados, boolean certificado) {
        this(0, false, contenido, 0, remitente, destinatario, poo.helpers.Utils.getRandomKey(5),
                estados, certificado);
    }

    public Sobre(String nroGuia) {
        this();
        setNroGuia(nroGuia);
    }

    public Sobre(Sobre s) {
        this(s.peso, s.fragil, s.contenido, s.valorDeclarado, s.remitente, s.destinatario, s.nroGuia, s.estados,
                s.certificado);
    }

    public Sobre() {
        this(0, false, "", 0, new Cliente(), new Cliente(), "", new ArrayList<>(), false);
    }

    public Sobre(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario, String nroGuia,
            ArrayList<Estado> estados, boolean certificado) {
        super(0, false, contenido, 0, remitente, destinatario, nroGuia, estados);
        this.certificado = certificado;
    }

    // Getters and Setters
    public boolean getCertificado() {
        return certificado;
    }

    public void setCertificado(boolean certificado) {
        this.certificado = certificado;
    }

    // Otros metodos
    @Override
    public double getCosto() {
        double valor = Math.round((1300000 / 1000) * 2);
        if (certificado == true) {
            valor = valor + (valor * 0.10);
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
        return this.nroGuia.equals(((Sobre) obj).nroGuia);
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
