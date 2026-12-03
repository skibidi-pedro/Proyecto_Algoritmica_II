package evacua.importacion;

import java.util.ArrayList;
import java.util.List;

public class PlanoDatos {
    public static class NodoDef {
        public String id, tipo;
        public Integer x, y;
        public Integer piso = 1;
        public boolean bloqueado, danado, peligroso, reparable;
    }

    public static class ConexionDef {
        public String origen, destino;
        public Double tiempo;
        public Integer capacidad;
        public boolean bloqueada;
        public String condicion = "NORMAL";
    }

    public static class PersonaDef {
        public String departamento;
        public String nodo, tipo = "ADULTO", salud = "SANO";
    }

    public boolean cuadricula;
    public Integer filas, columnas, pisos;
    public final List<NodoDef> nodos = new ArrayList<>();
    public final List<ConexionDef> conexiones = new ArrayList<>();
    public final List<PersonaDef> personas = new ArrayList<>();
}
