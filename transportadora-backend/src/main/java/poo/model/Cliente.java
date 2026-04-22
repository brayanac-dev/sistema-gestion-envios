package poo.model;

import org.json.JSONObject;

public class Cliente {
    private String id, nombre, direccion, telefono, ciudad;

    // Constructores
    // Constructor crea un objeto a partir de un Json
    public Cliente(JSONObject json) {
        this(json.getString("id"), json.getString("nombre"), json.getString("direccion"), json.getString("telefono"),
                json.getString("ciudad"));
    }

    public Cliente(String nombre, String direccion, String telefono, String ciudad) {
        this(poo.helpers.Utils.getRandomKey(5), nombre, direccion, telefono, ciudad);
    }

    public Cliente(String id) {
        this();
        setId(id);
    }

    public Cliente(Cliente c) {
        this(c.id, c.nombre, c.direccion, c.telefono, c.ciudad);
    }

    public Cliente() {
        this("", "", "", "", "");
    }

    public Cliente(String id, String nombre, String direccion, String telefono, String ciudad) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.ciudad = ciudad;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    // Otros metodos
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
        return this.id.equals(((Cliente) obj).id);
    }

    public JSONObject toJSONObject() {
        return new JSONObject(this);
    }


    public String toJSON() {
        return this.toJSONObject().toString();
    }
}
