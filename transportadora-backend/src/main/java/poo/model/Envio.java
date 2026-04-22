package poo.model;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Envio implements Costeable {
    protected double peso;
    protected boolean fragil;
    protected String contenido;
    protected double valorDeclarado;
    protected Cliente remitente;
    protected Cliente destinatario;
    protected String nroGuia;
    protected ArrayList<Estado> estados = new ArrayList<>();

    // Constructores
    public Envio(JSONObject json) {
        this(json.getDouble("peso"), json.getBoolean("fragil"), json.getString("contenido"),
                json.getDouble("valorDeclarado"), new Cliente(json.getJSONObject("remitente")),
                new Cliente(json.getJSONObject("destinatario")), json.getString("nroGuia"), new ArrayList<>());
        JSONArray jsonArray = json.getJSONArray("estados");
        for (int i = 0; i < jsonArray.length(); i++) {
            this.estados.add(new Estado(jsonArray.getJSONObject(i)));
        }
    }

    public Envio(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
            Cliente destinatario, ArrayList<Estado> estados) {
        this(peso, fragil, contenido, valorDeclarado, remitente, destinatario, poo.helpers.Utils.getRandomKey(5),
                estados);
    }

    public Envio(String nroGuia) {
        this();
        setNroGuia(nroGuia);
    }

    public Envio(Envio e) {
        this(e.peso, e.fragil, e.contenido, e.valorDeclarado, e.remitente, e.destinatario, e.nroGuia, e.estados);
    }

    public Envio() {
        this(0, false, "", 0, new Cliente(), new Cliente(), "", new ArrayList<>());
    }

    public Envio(double peso, boolean fragil, String contenido, double valorDeclarado, Cliente remitente,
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

    // Getters and Setters
    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public boolean getFragil() {
        return fragil;
    }

    public void setFragil(boolean fragil) {
        this.fragil = fragil;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    public void setValorDeclarado(double valorDeclarado) {
        this.valorDeclarado = valorDeclarado;
    }

    public String getNroGuia() {
        return nroGuia;
    }

    public String getId() {
        return nroGuia;
    }

    public void setNroGuia(String nroGuia) {
        this.nroGuia = nroGuia;
    }

    public ArrayList<Estado> getEstados() {
        return estados;
    }

    public void setEstados(ArrayList<Estado> estados) {
        this.estados = estados;
    }

    public Cliente getRemitente() {
        return remitente;
    }

    public void setRemitente(Cliente remitente) {
        this.remitente = remitente;
    }

    public Cliente getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(Cliente destinatario) {
        this.destinatario = destinatario;
    }

    // Otros metodos
    public String getTipo() {
        return this.getClass().getSimpleName();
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
        return this.nroGuia.equals(((Envio) obj).nroGuia);
    }

    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }

    @Override
    public String toJSON() {
        return this.toJSONObject().toString();
    }

}
