package poo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

import org.json.JSONObject;

import poo.model.Cliente;
import poo.model.Envio;
import poo.model.Estado;
import poo.model.Paquete;
import poo.model.TipoEstado;

public class Pruebas {
    public static void main(String[] args) {
        ArrayList<Estado> estados = pruebaEstado();
        Cliente c = pruebaConstructoresClientes();
        Envio paquete = new Paquete(10, false, "insumos", 30000, c, new Cliente(), estados);
        System.out.println("-".repeat(20));
        System.out.println(paquete);
        String json = """
                        {
                            "contenido": "Insumos",
                            "nroGuia": "4P5V4",
                            "peso": 10,
                            "fragil": false,
                            "remitente": {
                                "ciudad": "Pereira",
                                "direccion": "El Lago",
                                "id": "C06",
                                "telefono": "3125557777",
                                "nombre": "Andrea"
                            },
                            "valorDeclarado": 30000,
                            "destinatario": {
                                "ciudad": "",
                                "direccion": "",
                                "id": "MQGHX",
                                "telefono": "",
                                "nombre": "NN"
                            },
                            "estados": [
                                {
                                "estado": "EN_PREPARACION",
                                "fechaHora": "2024-10-06T17:35:23"
                                },
                                {
                                "estado": "ENTREGADO",
                                "fechaHora": "2024-10-06T17:35:23"
                                }
                            ]
                        }
                """;
        JSONObject jsonObject = new JSONObject(json);
        Paquete p = new Paquete(jsonObject);
        System.out.println("-".repeat(20));
        System.out.println(p);
    }

    private static ArrayList<Estado> pruebaEstado() {
        System.out.println();
        LocalDateTime ldt = LocalDateTime.now();
        Estado e1 = new Estado(ldt.plusDays(1), TipoEstado.EN_PREPARACION);
        Estado e2 = new Estado(ldt.plusDays(1), TipoEstado.ENTREGADO);

        System.out.println(e1.equals(e2));
        System.out.println(ldt);
        System.out.println(ldt.withNano(0));
        System.out.println(ldt.truncatedTo(ChronoUnit.SECONDS));

        ArrayList<Estado> estados = new ArrayList<>();
        estados.add(e1);
        estados.add(e2);
        return estados;
    }

    private static Cliente pruebaConstructoresClientes() {
        System.out.println();
        // constructor por defecto
        Cliente c1 = new Cliente();
        System.out.println(c1);

        // constructor parametrizado
        Cliente c2 = new Cliente("C2", "Carlos", "Av. Fundadores", "3113334444", "Manizales");
        System.out.println(c2);

        // Constructor copia
        Cliente c3 = new Cliente(c2);
        System.out.println(c3);

        // Constructor que recibe sólo el ID y asigna los otros datos vacíos o
        // arbitrarios
        Cliente c4 = new Cliente("C4");
        System.out.println(c4);

        // Constructor que recibe todos los datos, menos el ID y genera éste último de
        // forma aleatoria
        Cliente c5 = new Cliente("Jorge", "El Cable", "3128887777", "Manizales");
        System.out.println(c5);

        JSONObject jsonObject = new JSONObject(
                "{\"ciudad\":\"Pereira\",\"direccion\":\"El Lago\",\"id\":\"C06\",\"telefono\":\"3125557777\",\"nombre\":\"Andrea\"}");
        // Constructor que recibe un JSONObject
        Cliente c6 = new Cliente(jsonObject);
        System.out.println(c6);

        return c6;
    };

}
