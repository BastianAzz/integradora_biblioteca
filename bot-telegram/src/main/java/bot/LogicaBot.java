package bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {
    private final ClienteApi api = new ClienteApi();

    private static final String AYUDA = "Comandos:\nlistar\nbuscar <id>\nautores\n"
            + "agregar titulo | seccion | idAutor\n(secciones: Infantil, General, Referencia)";

    public String responder(String mensaje) {
        String[] partes = mensaje.trim().split("\\s+", 2);
        String comando = partes[0].toLowerCase().replace("/", "");
        String resto = partes.length > 1 ? partes[1].trim() : "";
        try {
            return switch (comando) {
                case "listar" -> listar();
                case "buscar" -> buscar(resto);
                case "autores" -> autores();
                case "agregar" -> agregar(resto);
                default -> AYUDA;
            };
        } catch (Exception e) {
            return "La API no responde en este momento. Intenta mas tarde.";
        }
    }
//pide get/api/libros y muestra libro con autor,seccion y multa
    private String listar() throws Exception {
        JSONArray lista = new JSONArray(api.get("/api/libros"));
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < lista.length(); i++) texto.append(formato(lista.getJSONObject(i))).append("\n");
        return texto.isEmpty() ? "No hay libros." : texto.toString();
    }
//pide get/api/libros/2  si no existe dice que no existe dah
    private String buscar(String id) throws Exception {
        if (!id.matches("\\d+")) return "Usa: buscar <id>";
        String json = api.get("/api/libros/" + id);
        return json == null ? "No existe un libro con id " + id : formato(new JSONObject(json));
    }
//pide get/api/autores muestra cada autor con sus libros, es la vista relacion
    private String autores() throws Exception {
        JSONArray lista = new JSONArray(api.get("/api/autores"));
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < lista.length(); i++) {
            JSONObject a = lista.getJSONObject(i);
            texto.append(a.getInt("id")).append(". ").append(a.getString("nombre")).append("\n");
            for (Object titulo : a.getJSONArray("libros")) texto.append("   - ").append(titulo).append("\n");
        }
        return texto.isEmpty() ? "No hay autores." : texto.toString();
    }
//hace post con basic auth de agregar ej. agregar El hada de los dientes | fantasia | 1
    //y responde con "libro creado" y sale 201
    private String agregar(String datos) throws Exception {
        String[] d = datos.split("\\|");
        if (d.length != 3 || !d[2].trim().matches("\\d+")) return AYUDA;
        String json = new JSONObject()
                .put("titulo", d[0].trim())
                .put("seccion", d[1].trim())
                .put("autorId", Long.parseLong(d[2].trim()))
                .toString();
        int estado = api.post("/api/libros", json);
        return switch (estado) {
            case 201 -> "Libro creado.";
            case 400 -> "Datos invalidos: revisa titulo, seccion e id del autor.";
            case 401 -> "Credenciales incorrectas.";
            default -> "No se pudo crear (estado " + estado + ").";
        };
    }
//el formato xd pues que mas seria dah
    private String formato(JSONObject l) {
        String multa = l.has("multaPorDia") ? "$" + l.getInt("multaPorDia") + " por dia" : "no disponible";
        return l.getInt("id") + ". " + l.getString("titulo") + " - " + l.getString("autor")
                + " [" + l.getString("seccion") + "] Multa: " + multa;
    }
}

//comandos del bot