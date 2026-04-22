package poo.model;

import java.time.LocalDateTime;

import org.json.JSONObject;

public class Estado {
    private LocalDateTime fechaHora;
    private TipoEstado estado;

    // Constructores
    public Estado(JSONObject json) {
        this(LocalDateTime.parse(json.getString("fechaHora")), json.getEnum(TipoEstado.class, "estado"));
    }

    public Estado(Estado e) {
        this(e.fechaHora, e.estado);
    }

    public Estado() {
        this(LocalDateTime.now(), TipoEstado.INDEFINIDO);
    }

    public Estado(LocalDateTime fechaHora, TipoEstado estado) {
        this.fechaHora = fechaHora;
        this.estado = estado;
    }

    // Getters and Setters
    public String getId() {
        return String.valueOf(super.hashCode());
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public TipoEstado getEstado() {
        return estado;
    }

    public void setTipoEstado(TipoEstado estado) {
        this.estado = estado;
    }

    // Otros metodos
    @Override
    public String toString() {
        return (new JSONObject(this)).toString(2);
    }

    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }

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
        return (this.fechaHora.equals(((Estado) obj).fechaHora) && this.estado.equals(((Estado) obj).estado));

    }
}
