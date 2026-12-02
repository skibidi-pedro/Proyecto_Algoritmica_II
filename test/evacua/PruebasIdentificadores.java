package evacua;

import evacua.edificio.Edificio;
import evacua.edificio.TipoNodo;
import evacua.persistencia.GestorEscenarios;
import evacua.importacion.ParserJson;
import java.nio.file.Files;
import java.nio.file.Path;

public class PruebasIdentificadores {
    public static void main(String[] args) throws Exception {
        String id = "Sala\tA\r\n<&\"";
        java.util.List<String> errores = new java.util.ArrayList<>();
        Edificio e = new Edificio(1, 2);
        e.crearNodo(TipoNodo.HABITACION, 0, 0, id);
        e.crearNodo(TipoNodo.SALIDA, 0, 1, "S");
        e.conectar(0, 0, 0, 1, 2, 1);
        for (String extension : new String[]{"json", "xml"}) {
            Path archivo = Files.createTempFile("evacua-id", "." + extension);
            try {
                GestorEscenarios.guardar(archivo.toFile(), e);
                Edificio copia = GestorEscenarios.leer(archivo.toFile());
                if (!id.equals(copia.idDe(0, 0)) || copia.conexiones.size() != 1)
                    errores.add("El formato " + extension + " alteró el identificador");
            } finally {
                Files.delete(archivo);
            }
        }
        for (String valor : new String[]{"\"\\x\"", "\"a\nb\"", "+1", "01", "1."}) {
            try {
                ParserJson.parse("{\"dato\":" + valor + "}");
                errores.add("Se aceptó JSON inválido: " + valor);
            } catch (IllegalArgumentException esperado) {
                // El archivo se rechaza antes de construir el edificio.
            }
        }
        if (!errores.isEmpty()) throw new AssertionError(errores);
        System.out.println("Identificadores y sintaxis JSON/XML OK");
    }
}
