package poo.services;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import poo.helpers.Utils;
import poo.model.Cliente;
import poo.model.Envio;
import poo.model.Estado;
import poo.model.TipoEstado;

public class EnvioService implements Service<Envio> {
    private final Class<? extends Envio> subclase;
    private final Service<Cliente> clientes;
    private final String fileName;
    protected List<Envio> list;

    public EnvioService(Class<? extends Envio> subclase, Service<Cliente> clientes) throws Exception {
        this.subclase = subclase;
        this.clientes = clientes;
        fileName = Utils.PATH + subclase.getSimpleName() + ".json";
        if (Utils.fileExists(fileName)) {
            load();
        } else {
            list = new ArrayList<>();
        }
    }

    @Override
    public JSONObject add(String strJson) throws Exception {
        Envio e = dataToAddOk(strJson);
        if (list.add(e)) {
            Utils.writeJSON(list, fileName);
        }
        return new JSONObject().put("message", "ok").put("data", e.toJSONObject());

    }

    public Envio dataToAddOk(String strJson) throws Exception {
        JSONObject json = new JSONObject(strJson);
        if (json.getString("remitente").equals(json.getString("destinatario"))) {
            throw new IllegalArgumentException(
                    "Se espera un destinatario diferente al remitente: id = " + json.getString("remitente"));
        }
        if (json.has("nroGuia")) {
            try {
                Utils.stringOk("nroGuia", 8, json);
            } catch (Exception e) {
                json.put("nroGuia", Utils.getRandomKey(8));
            }
        }
        if (!json.has("nroGuia") || json.getString("nroGuia").isBlank()) {
            json.put("nroGuia", Utils.getRandomKey(8));
        }
        if (!json.has("estados")) {
            Estado estado = new Estado(LocalDateTime.now().withNano(0), TipoEstado.RECIBIDO);
            json.put("estados", new JSONArray().put(estado.toJSONObject()));
        } else {

        }
        if (!json.has("fragil")) {
            json.put("fragil", false);
        }
        updateCliente(json, "remitente");
        updateCliente(json, "destinatario");

        Utils.stringOk("contenido", 3, json);

        Utils.doubleOk("peso", 0, 20000, json);

        if (!(subclase.getSimpleName().equals("Sobre"))) {
            Utils.doubleOk("valorDeclarado", 9, 10000000, json);
        }

        Envio envio = subclase.getConstructor(JSONObject.class).newInstance(json);

        if (list.contains(envio)) {
            throw new ArrayStoreException(String.format("La instancia de %s con guía %s, ya existe",
                    subclase.getSimpleName(), envio.getNroGuia()));
        }
        return envio;
    }

    private void updateCliente(JSONObject json, String cliente) throws Exception {
        String idCliente = json.getString(cliente);
        JSONObject jsonCliente = clientes.get(idCliente);
        json.put(cliente, jsonCliente);
    }

    @Override
    public JSONObject get(int index) {
        return list.get(index).toJSONObject();
    }

    @Override
    public JSONObject get(String nroGuia) throws Exception {
        Envio e = getItem(nroGuia);
        if (e == null) {
            throw new NoSuchElementException(
                    String.format("El envio tipo %s con el numero de guia %s no existe", subclase.getSimpleName(),
                            nroGuia));
        }

        return e.toJSONObject();
    }

    @Override
    public Envio getItem(String nroGuia) throws Exception {
        Envio e = subclase.getConstructor(String.class).newInstance(nroGuia);
        int i = list.indexOf(e);
        if (i > -1) {
            return list.get(i);
        } else
            return null;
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
            return Utils.keyValueToJson("message", "Sin acceso a datos de envios", "error", e.getMessage());
        }
    }

    @Override
    public List<Envio> load() throws Exception {
        list = new ArrayList<>();
        JSONArray jsonArr = new JSONArray(Utils.readText(fileName));
        for (int i = 0; i < jsonArr.length(); i++) {
            JSONObject jsonObj = jsonArr.getJSONObject(i);
            Envio envio = subclase.getConstructor(JSONObject.class).newInstance(jsonObj);
            list.add(envio);
        }
        return list;
    }

    @Override
    public JSONObject update(String nroGuia, String strJson) throws Exception {
        JSONObject newData = new JSONObject(strJson);
        // Buscar y referenciar el envio que se debe actualizar
        Envio envio = subclase.cast(getItem(nroGuia));
        if (envio == null) {
            throw new NullPointerException(
                    String.format("No se encontró el envio tipo %s con nroGuia: %s ", subclase.getSimpleName(),
                            nroGuia));
        }
        // Buscar la posición del envio en la lista y actualizarlo
        int i = list.indexOf(envio);
        envio = getUpdated(newData, envio);
        list.set(i, envio);
        // Actualizar archivo y enviar reporte
        Utils.writeJSON(list, fileName);
        return new JSONObject().put("message", "ok").put("data", envio.toJSONObject());
    }

    @Override
    public JSONObject remove(String id) throws Exception {
        Envio envio = getItem(id);
        list.remove(envio);
        Utils.writeJSON(list, fileName);
        return new JSONObject().put("message", "ok").put("data", envio.toJSONObject());
    }

    @SuppressWarnings("unchecked")
    @Override
    public Class<Envio> getDataType() {
        return (Class<Envio>) subclase;

    }

    @Override
    public Envio getUpdated(JSONObject newData, Envio current) throws Exception {
        JSONObject updated = current.toJSONObject();

        if (newData.has("estados")) {
            updated.put("estados", newData.get("estados"));
        }

        if (newData.has("destinatario")) {
            updateCliente(newData, "destinatario");
            updated.put("destinatario", newData.get("destinatario"));
        }
        if (newData.has("remitente")) {
            updateCliente(newData, "remitente");
            updated.put("remitente", newData.get("remitente"));
        }
        if (newData.has("peso")) {
            updated.put("peso", Utils.doubleOk("peso", 0, 2500, newData));

        }
        if (newData.has("ancho")) {
            updated.put("ancho", Utils.doubleOk("ancho", 0.1, 2.44, newData));

        }
        if (newData.has("largo")) {
            updated.put("largo", Utils.doubleOk("largo", 0.1, 12.19, newData));

        }
        if (newData.has("alto")) {
            updated.put("alto", Utils.doubleOk("alto", 0.1, 2.59, newData));

        }
        if (newData.has("contenido")) {
            updated.put("contenido", Utils.stringOk("contenido", 3, newData));
        }
        if (newData.has("valorDeclarado")) {
            
        }
        if (!(subclase.getSimpleName().equals("Sobre"))) {
            if (newData.has("valorDeclarado")) {
                updated.put("valorDeclarado", Utils.doubleOk("valorDeclarado", 9, 10000000, newData));
            }
        }
        if (newData.has("fragil")) {
            updated.put("fragil", newData.getBoolean("fragil"));
        }
        if (newData.has("certificado")) {
            updated.put("certificado", newData.getBoolean("certificado"));
        }
        Envio envio = subclase.getConstructor(JSONObject.class).newInstance(updated);
        return envio;

    }

    @Override
    public JSONObject size() {
        return new JSONObject().put("size", list.size()).put("message", "ok");
    }
    

}
