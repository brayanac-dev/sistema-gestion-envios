package poo.services;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import poo.helpers.Utils;
import poo.model.Cliente;

public class ClienteService implements Service<Cliente> {
    private List<Cliente> list;
    private final String fileName;

    public ClienteService() throws Exception {
        fileName = Utils.PATH + "Cliente.json";
        if (Utils.fileExists(fileName)) {
            load();
        } else {
            list = new ArrayList<>();
        }
    }

    @Override
    public JSONObject add(String strJson) throws Exception {
        Cliente c = dataToAddOk(strJson);

        if (list.add(c)) {
            Utils.writeJSON(list, fileName);
        }
        return new JSONObject().put("message", "ok").put("data", c.toJSONObject());
    }

    public Cliente dataToAddOk(String strJson) throws Exception {
        JSONObject json = new JSONObject(strJson);

        if (!json.has("id") || json.getString("id").isBlank()) {
            json.put("id", Utils.getRandomKey(5));
        }
        Utils.stringOk("id", 5, json);
        Utils.stringOk("nombre", 1, json);
        Utils.stringOk("direccion", 10, json);
        Utils.stringOk("telefono", 10, json);
        Utils.stringOk("ciudad", 4, json);
        // Crear un cliente a partir del Json
        Cliente c = new Cliente(json);
        if (list.contains(c)) {
            throw new ArrayStoreException(String.format("El cliente %s - %s ya existe", c.getId(), c.getNombre()));
        }
        return c;
    }

    @Override
    public JSONObject get(int index) {
        return list.get(index).toJSONObject();
    }

    @Override
    public JSONObject get(String id) throws Exception {
        Cliente c = getItem(id);
        if (c == null) {
            throw new NoSuchElementException(String.format("El cliente con el id %s no existe", id));
        }

        return c.toJSONObject();
    }

    @Override
    public Cliente getItem(String id) throws Exception {
        int i = list.indexOf(new Cliente(id));
        if (i > -1) {
            return list.get(i);
        }
        throw new Exception(String.format("El cliente con el id %s no existe", id));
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
            return Utils.keyValueToJson("message", "Sin acceso a datos de clientes", "error", e.getMessage());
        }
    }

    @Override
    public List<Cliente> load() throws Exception {
        list = new ArrayList<>();
        JSONArray jsonArr = new JSONArray(Utils.readText(fileName));
        for (int i = 0; i < jsonArr.length(); i++) {
            JSONObject jsonObj = jsonArr.getJSONObject(i);
            list.add(new Cliente(jsonObj));
        }
        return list;
    }

    @Override
    public JSONObject update(String id, String strJson) throws Exception {
        // Crear un JSONObject con lad claves y valores que hay que actualizar
        JSONObject newData = new JSONObject(strJson);

        // buscar el cliente que se debe actualizar y recordar la posicion
        Cliente cliente = getItem(id);
        int i = list.indexOf(cliente);
        if (cliente == null) {
            throw new NullPointerException("No se encontró el cliente con ID: " + id);
        }

        cliente = getUpdated(newData, cliente);

        // Busca loa posicion del cliente en la lista y lo actualiza
        list.set(i, cliente);
        // actualizar el archivo de clientes
        Utils.writeJSON(list, fileName);
        // devolver el cliente con los cambios realizados
        return new JSONObject().put("message", "ok").put("data", cliente.toJSONObject());
    }

    @Override
    public JSONObject remove(String id) throws Exception {
        JSONObject cliente = get(id);
        Cliente c = new Cliente(cliente);
        exists(cliente);
        list.remove(c);
        Utils.writeJSON(list, fileName);
        return new JSONObject().put("message", "ok").put("data", cliente);
    }

    private void exists(JSONObject cliente) throws Exception {
        String id = cliente.getString("id");
        // Busca el cliente en mercancia y si existe, no permite eliminarlo
        if (Utils.exists(Utils.PATH + "Mercancia", "cliente", cliente)) {
            throw new Exception(String.format("No eliminado. El cliente %s tiene mercancías registradas", id));
        }
        // Buscar el cliente en envios y si existe no permitir eliminarlo
        exists("Paquete", cliente);
        exists("Sobre", cliente);
        exists("Caja", cliente);
        exists("Bulto", cliente);
    }

    private void exists(String filename, JSONObject cliente) throws Exception {
        if ((Utils.exists(Utils.PATH + filename, "remitente", cliente)) || (Utils.exists(Utils.PATH + filename, "destinatario", cliente))) {
            throw new Exception(String.format("No eliminado el cliente %s está registrado en envios de tipo %s",
                    cliente.getString("id"), filename));
        }
    }

    @Override
    public Class<Cliente> getDataType() {
        return Cliente.class;
    }

    @Override
    public Cliente getUpdated(JSONObject newData, Cliente current) throws Exception {
        JSONObject updated = current.toJSONObject();

        if (newData.has("id")) {
            updated.put("id", Utils.stringOk("id", 5, newData));
        }
        if (newData.has("nombre")) {
            updated.put("nombre", Utils.stringOk("nombre", 1, newData));
        }
        if (newData.has("direccion")) {
            updated.put("direccion", Utils.stringOk("direccion", 10, newData));
        }
        if (newData.has("telefono")) {
            updated.put("telefono", Utils.stringOk("telefono", 10, newData));
        }
        if (newData.has("ciudad")) {
            updated.put("ciudad", Utils.stringOk("ciudad", 4, newData));
        }
        Cliente c = new Cliente(updated);

        return c;

    }

    @Override
    public JSONObject size() {
        return new JSONObject().put("size", list.size()).put("message", "ok");
    }

}
