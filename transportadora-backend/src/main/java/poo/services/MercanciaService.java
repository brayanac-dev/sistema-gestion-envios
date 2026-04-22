package poo.services;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import poo.helpers.Utils;
import poo.model.Cliente;
import poo.model.Mercancia;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class MercanciaService implements Service<Mercancia> {
    private List<Mercancia> list;
    private final String fileName;
    private final Service<Cliente> clientes;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public MercanciaService(Service<Cliente> clientes) throws Exception {
        this.clientes = clientes;
        fileName = Utils.PATH + "Mercancia.json";
        if (Utils.fileExists(fileName)) {
            load();
        } else {
            list = new ArrayList<>();
        }
    }

    @Override
    public JSONObject add(String strJson) throws Exception {
        Mercancia m = dataToAddOk(strJson);
        if (list.add(m)) {
            Utils.writeJSON(list, fileName);
        }
        return new JSONObject().put("message", "ok").put("data", m.toJSONObject());

    }

    public Mercancia dataToAddOk(String strJson) throws Exception {
        JSONObject json = new JSONObject(strJson);
        if (!json.has("id") || json.getString("id").isBlank()) {
            json.put("id", Utils.getRandomKey(8));
        }
        Utils.stringOk("id", 8, json);
        updateCliente(json);
        Utils.stringOk("contenido", 4, json);
        Utils.stringOk("bodega", 10, json);
        Utils.doubleOk("ancho", 0.1, 2.44, json);
        Utils.doubleOk("alto", 0.1, 2.59, json);
        Utils.doubleOk("largo", 0.1, 12.19, json);

        // Convertir los Strings a LocalDateTime
        try {
            LocalDateTime ingreso = LocalDateTime.parse(json.getString("fechaHoraIngreso"), formatter);
            LocalDateTime salida = LocalDateTime.parse(json.getString("fechaHoraSalida"), formatter);
            if (ingreso.isAfter(salida)) {
                throw new Exception("La fecha de ingreso no puede ser posterior a la hora de salida");
            }
        } catch (DateTimeParseException e) {
            throw new Exception("Asegurse de usar correctamente el formato de fecha y hora yyyy-MM-dd'T'HH:mm");
        }

        Mercancia m = new Mercancia(json);
        if (list.contains(m)) {
            throw new Exception(String.format("La mercancia id = %s ya existe", m.getId()));
        }
        return m;

    }

    private void updateCliente(JSONObject json) throws Exception {
        String idCliente = json.getString("cliente");
        JSONObject jsonCliente = clientes.get(idCliente);
        json.put("cliente", jsonCliente);

    }

    @Override
    public JSONObject get(int index) {
        return list.get(index).toJSONObject();
    }

    @Override
    public JSONObject get(String id) throws Exception {
        int i = list.indexOf(new Mercancia(id));
        if (i > -1) {
            return get(i);
        }
        throw new Exception(String.format("La mercancia con id  %s no existe", id));
    }

    @Override
    public Mercancia getItem(String id) throws Exception {
        int i = list.indexOf(new Mercancia(id));
        if (i > -1) {
            return list.get(i);
        } else {
            throw new Exception(String.format("La mercancia con el id %s no existe", id));
        }

    }

    @Override
    public JSONObject getAll() {
        try {
            JSONArray data = new JSONArray();
            if (Utils.fileExists(fileName)) {
                data = new JSONArray(Utils.readText(fileName));
            }
            return new JSONObject().put("message", "ok").put("data", data);
        } catch (IOException | JSONException e) {
            Utils.printStackTrace(e);
            return Utils.keyValueToJson("message", "Sin acceso a datos de mercancia", "error", e.getMessage());
        }
    }

    @Override
    public List<Mercancia> load() throws Exception {
        list = new ArrayList<>();
        JSONArray jsonArr = new JSONArray(Utils.readText(fileName));
        for (int i = 0; i < jsonArr.length(); i++) {
            JSONObject jsonObj = jsonArr.getJSONObject(i);
            list.add(new Mercancia(jsonObj));
        }
        return list;
    }

    @Override
    public JSONObject update(String id, String strJson) throws Exception {
        JSONObject newData = new JSONObject(strJson);
        // buscar el cliente que se debe actualizar
        Mercancia current = getItem(id);
        int i = list.indexOf(current);
        if (current == null) {
            throw new NullPointerException("No se encontró la mercancia " + id);
        }

        current = getUpdated(newData, current);

        // Buscar la posicion de la mercancia en la lista y actualizarlo
        list.set(i, current);
        // actualizar el archivo de mercancia
        Utils.writeJSON(list, fileName);
        // devolver la mercancia con los cambios realizados
        return new JSONObject().put("message", "ok").put("data", current);

    }

    @Override
    public JSONObject remove(String id) throws Exception {
        JSONObject mercancia = get(id);
        Mercancia m = new Mercancia(mercancia);
        list.remove(m);
        Utils.writeJSON(list, fileName);
        return new JSONObject().put("message", "ok").put("data", mercancia);
    }

    @Override
    public Class<Mercancia> getDataType() {
        return Mercancia.class;
    }

    @Override
    public Mercancia getUpdated(JSONObject newData, Mercancia current) throws Exception {
        JSONObject updated = current.toJSONObject();
        if (newData.has("cliente")) {
            try {
                updateCliente(newData);
                updated.put("cliente", newData.get("cliente"));
            } catch (Exception e) {
                throw new IllegalArgumentException("Error al determinar el cliente propietario de la mercancía");
            }
        }
        if (newData.has("contenido")) {
            updated.put("contenido", Utils.stringOk("contenido", 4, newData));
        }
        if (newData.has("bodega")) {
            updated.put("bodega", Utils.stringOk("bodega", 10, newData));
        }

        if (newData.has("ancho")) {
            updated.put("ancho", Utils.doubleOk("ancho", 0.1, 2.44, newData));
        }
        if (newData.has("alto")) {
            updated.put("alto", Utils.doubleOk("alto", 0.1, 2.59, newData));
        }
        if (newData.has("largo")) {
            updated.put("largo", Utils.doubleOk("largo", 0.1, 12.19, newData));
        }
        if (newData.has("fechaHoraIngreso")) {
            updated.put("fechaHoraIngreso", newData.getString("fechaHoraIngreso"));
        }
        if (newData.has("fechaHoraSalida")) {
            updated.put("fechaHoraSalida", newData.getString("fechaHoraSalida"));
        }
        try {
            LocalDateTime ingreso = LocalDateTime.parse(updated.getString("fechaHoraIngreso"), formatter);
            LocalDateTime salida = LocalDateTime.parse(updated.getString("fechaHoraSalida"), formatter);
            if (ingreso.isAfter(salida)) {
                throw new Exception("La fecha de ingreso no puede ser posterior a la hora de salida");
            }
        } catch (DateTimeParseException e) {
            throw new Exception("Asegurse de usar correctamente el formato de fecha y hora yyyy-MM-dd'T'HH:mm");
        }

        Mercancia m = new Mercancia(updated);
        return m;

    }

    @Override
    public JSONObject size() {
        return new JSONObject().put("size", list.size()).put("message", "ok");
    }

}
