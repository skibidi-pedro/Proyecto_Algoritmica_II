package evacua.edificio;

import evacua.personas.EstadoSalud;
import evacua.personas.Persona;
import evacua.personas.TipoPersona;

import java.util.ArrayList;
import java.util.List;

public class Edificio {
    public final int filas, cols;
    public final int filasPorPiso, pisos;
    public final Nodo[][] n;
    public final List<Persona> personas = new ArrayList<>();
    public int sigId = 1;

    public final List<Conexion> conexiones = new ArrayList<>();

    public boolean conexionesExplicitas;

    public final java.util.Map<String, Integer> idANodo = new java.util.LinkedHashMap<>();

    public Edificio(int filas, int cols) {
        this(filas, cols, 1);
    }

    public Edificio(int filasPorPiso, int cols, int pisos) {
        if (pisos < 1) throw new IllegalArgumentException("El edificio necesita al menos un piso.");
        this.filasPorPiso = filasPorPiso;
        this.pisos = pisos;
        this.filas = filasPorPiso * pisos;
        this.cols = cols;
        n = new Nodo[filas][cols];
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < cols; j++) n[i][j] = new Nodo();
    }

    public int piso(int f) {
        return f / filasPorPiso;
    }

    public boolean dentro(int f, int c) {
        return f >= 0 && c >= 0 && f < filas && c < cols;
    }

    public boolean caminable(int f, int c) {
        return caminable(f, c, false);
    }

    public boolean caminable(int f, int c, boolean pasoEspecial) {
        return caminable(f, c, Nodo.Paso.paraAccesos(pasoEspecial));
    }

    public boolean caminable(int f, int c, Nodo.Paso paso) {
        return dentro(f, c) && paso.permite(n[f][c]);
    }

    public void rect(TipoNodo t, int f0, int c0, int f1, int c1) {
        for (int i = f0; i <= f1; i++)
            for (int j = c0; j <= c1; j++) n[i][j].tipo = t;
        actualizarDepartamentos();
    }

    public List<int[]> salidas() { return salidas(false); }

    public List<int[]> salidas(boolean pasoEspecial) {
        return salidas(Nodo.Paso.paraAccesos(pasoEspecial));
    }

    public List<int[]> salidas(Nodo.Paso pasoEspecial) {
        List<int[]> r = new ArrayList<>();
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < cols; j++)
                if (n[i][j].tipo == TipoNodo.SALIDA && caminable(i, j, pasoEspecial)) r.add(new int[]{i, j});
        return r;
    }

    public Persona agregar(TipoPersona t, EstadoSalud s, int f, int c) {
        Persona p = Persona.crear(sigId++, t, s, f, c);
        p.departamentoInicial = t == TipoPersona.RESCATE ? 0 : n[f][c].departamento;
        personas.add(p);
        return p;
    }

    public void actualizarDepartamentos() {
        Departamentos.detectar(this);
        for (Persona p : personas)
            p.departamentoInicial = p.tipo == TipoPersona.RESCATE ? 0 : n[p.f][p.c].departamento;
    }

    public String idDe(int f, int c) {
        for (java.util.Map.Entry<String, Integer> en : idANodo.entrySet())
            if (en.getValue() == f * cols + c) return en.getKey();
        return "N" + f + "_" + c;
    }

    public void crearNodo(TipoNodo tipo, int f, int c, String id) {
        if (!dentro(f, c)) throw new IllegalArgumentException("Celda fuera del edificio: (" + f + "," + c + ")");
        if (tipo == TipoNodo.VACIO) throw new IllegalArgumentException("Use eliminarNodo para quitar un nodo.");
        String nuevo = id != null ? id : idDe(f, c);
        Integer ocupado = idANodo.get(nuevo);
        if (ocupado != null && ocupado != f * cols + c) throw new IllegalArgumentException("Identificador repetido: " + nuevo);
        idANodo.values().removeIf(v -> v == f * cols + c);
        idANodo.put(nuevo, f * cols + c);
        n[f][c].tipo = tipo;
        actualizarDepartamentos();
    }

    public void modificarNodo(int f, int c, TipoNodo tipo) {
        if (n[f][c].tipo == TipoNodo.VACIO) throw new IllegalArgumentException("No hay nodo en (" + f + "," + c + ")");
        n[f][c].tipo = tipo;
        actualizarDepartamentos();
    }

    public void eliminarNodo(int f, int c) {
        int id = f * cols + c;
        n[f][c] = new Nodo();
        idANodo.values().removeIf(v -> v == id);
        conexiones.removeIf(k -> k.origen == id || k.destino == id);
        personas.removeIf(p -> p.f == f && p.c == c);
        actualizarDepartamentos();
    }

    public void bloquear(int f, int c, boolean valor) {
        if (n[f][c].tipo == TipoNodo.VACIO) throw new IllegalArgumentException("No hay nodo en (" + f + "," + c + ")");
        n[f][c].bloqueado = valor;
        n[f][c].bloqueoReparable = false;
    }

    public Conexion conectar(int f1, int c1, int f2, int c2, double tiempo, int capacidad) {
        if (!dentro(f1, c1) || !dentro(f2, c2) || n[f1][c1].tipo == TipoNodo.VACIO || n[f2][c2].tipo == TipoNodo.VACIO)
            throw new IllegalArgumentException("Las conexiones deben unir dos nodos existentes.");
        int a = f1 * cols + c1, b = f2 * cols + c2;
        if (a == b) throw new IllegalArgumentException("Elija dos nodos distintos.");
        Conexion k = new Conexion("C" + a + "_" + b, a, b, tiempo, capacidad);
        conexiones.removeIf(otra -> (otra.origen == a && otra.destino == b) || (otra.origen == b && otra.destino == a));
        conexiones.add(k);
        return k;
    }

    public void desconectar(int f1, int c1, int f2, int c2) {
        int a = f1 * cols + c1, b = f2 * cols + c2;
        conexiones.removeIf(k -> (k.origen == a && k.destino == b) || (k.origen == b && k.destino == a));
    }

    public void bloquearConexion(int f1, int c1, int f2, int c2, boolean valor) {
        int a = f1 * cols + c1, b = f2 * cols + c2;
        for (Conexion k : conexiones)
            if ((k.origen == a && k.destino == b) || (k.origen == b && k.destino == a)) k.bloqueada = valor;
    }

    public void restaurarEscenario(Edificio original) {
        if (original.pisos != pisos || original.filasPorPiso != filasPorPiso || original.cols != cols)
            throw new IllegalArgumentException("El escenario inicial debe tener las mismas dimensiones.");
        Edificio limpio = original.copia();
        System.arraycopy(limpio.n, 0, n, 0, filas);
        idANodo.clear();
        idANodo.putAll(limpio.idANodo);
        conexiones.clear();
        conexiones.addAll(limpio.conexiones);
        conexionesExplicitas = limpio.conexionesExplicitas;
        personas.clear();
        personas.addAll(limpio.personas);
        sigId = limpio.sigId;
    }

    public Edificio copia() {
        return copiaConPisos(pisos);
    }

    public Edificio copiaConPisos(int nuevosPisos) {
        if (nuevosPisos < pisos) throw new IllegalArgumentException("No se pueden quitar pisos con esta operacion.");
        Edificio e = new Edificio(filasPorPiso, cols, nuevosPisos);
        for (int i = 0; i < filas; i++)
            for (int j = 0; j < cols; j++) {
                e.n[i][j].fuegoActivo = n[i][j].fuegoActivo;
                e.n[i][j].fijarGas(n[i][j].concentracionGas());
                e.n[i][j].danado = n[i][j].danado;
                e.n[i][j].peligroso = n[i][j].peligroso;
                e.n[i][j].bloqueoReparable = n[i][j].bloqueoReparable;
                e.n[i][j].tipo = n[i][j].tipo;
                e.n[i][j].bloqueado = n[i][j].bloqueado;
            }
        e.idANodo.putAll(idANodo);
        e.conexionesExplicitas = conexionesExplicitas;
        for (Conexion k : conexiones) {
            Conexion nk = new Conexion(k.id, k.origen, k.destino, k.tiempo, k.capacidad);
            nk.condicion = k.condicion;
            nk.bloqueada = k.bloqueada;
            e.conexiones.add(nk);
        }
        Departamentos.detectar(e);
        for (Persona p : personas) e.personas.add(p.copiaParaEscenario());
        e.sigId = sigId;
        return e;
    }
}
