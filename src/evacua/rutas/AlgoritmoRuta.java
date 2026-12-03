package evacua.rutas;

import evacua.edificio.Edificio;
import evacua.edificio.Grafo;
import evacua.edificio.Nodo;
import evacua.estructuras.ColaPrioridad;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public abstract class AlgoritmoRuta {
    public enum Ambiente {
        NORMAL, HUMO, GAS;
        public double multiplicador(Nodo nodo) {
            if (this == HUMO) return nodo.costoHumo();
            if (this == GAS) return Nodo.costoConcentracion(nodo.concentracionGas());
            return 1;
        }
    }

    public abstract String nombre();

    protected abstract double h(Grafo g, int f, int c, List<int[]> metas);

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas) {
        return buscar(e, g, sf, sc, metas, null);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas, java.util.function.IntPredicate evitar) {
        return buscar(e, g, sf, sc, metas, evitar, (a, b) -> false);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar,
                                java.util.function.BiPredicate<Integer, Integer> sinCupo) {
        return buscar(e, g, sf, sc, metas, evitar, sinCupo, false);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar,
                                java.util.function.BiPredicate<Integer, Integer> sinCupo, boolean rescate) {
        return buscar(e, g, sf, sc, metas, evitar, sinCupo, rescate, false);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar,
                                java.util.function.BiPredicate<Integer, Integer> sinCupo,
                                boolean rescate, boolean pasoEspecial) {
        return buscar(e, g, sf, sc, metas, evitar, sinCupo, rescate, pasoEspecial, false);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar, java.util.function.BiPredicate<Integer, Integer> sinCupo,
                                boolean rescate, boolean pasoEspecial, boolean evitarIncendio) {
        return buscar(e, g, sf, sc, metas, evitar, sinCupo, rescate, pasoEspecial, evitarIncendio ? Ambiente.HUMO : Ambiente.NORMAL);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar, java.util.function.BiPredicate<Integer, Integer> sinCupo,
                                boolean rescate, boolean pasoEspecial, Ambiente ambiente) {
        return buscar(e, g, sf, sc, metas, evitar, sinCupo, rescate, Nodo.Paso.paraAccesos(pasoEspecial), ambiente);
    }

    public ResultadoRuta buscar(Edificio e, Grafo g, int sf, int sc, List<int[]> metas,
                                java.util.function.IntPredicate evitar, java.util.function.BiPredicate<Integer, Integer> sinCupo,
                                boolean rescate, Nodo.Paso pasoEspecial, Ambiente ambiente) {
        long t0 = System.nanoTime();
        if (!e.caminable(sf, sc, pasoEspecial)) return new ResultadoRuta();
        int C = g.cols, total = g.total();
        double[] dist = new double[total];
        Arrays.fill(dist, Double.MAX_VALUE);
        int[] prev = new int[total];
        Arrays.fill(prev, -1);
        boolean[] cerrado = new boolean[total];
        boolean[] esMeta = new boolean[total];
        List<int[]> validas = new ArrayList<>();
        for (int[] m : metas)
            if (e.caminable(m[0], m[1], pasoEspecial)) {
                esMeta[m[0] * C + m[1]] = true;
                validas.add(m);
            }
        ColaPrioridad<double[]> pq = new ColaPrioridad<>((a, b) -> Double.compare(a[0], b[0]));
        int ini = sf * C + sc;
        dist[ini] = 0;
        pq.agregar(new double[]{h(g, sf, sc, validas), ini});
        int explorados = 0, fin = -1;
        while (!pq.estaVacia()) {
            double[] cur = pq.sacar();
            int id = (int) cur[1];
            if (cerrado[id]) continue;
            cerrado[id] = true;
            explorados++;
            if (esMeta[id]) {
                fin = id;
                break;
            }
            for (Grafo.Arista a : g.ady[id]) {
                int nid = a.destino;
                Nodo nodo = e.n[nid / C][nid % C];
                if (ambiente == Ambiente.HUMO && nodo.fuegoActivo) continue;
                if (a.bloqueada() || sinCupo.test(id, nid) || !e.caminable(nid / C, nid % C, pasoEspecial) || (evitar != null && evitar.test(nid))) continue;
                double nd = dist[id] + a.costoEntrada(nodo, rescate) * ambiente.multiplicador(nodo);
                if (nd < dist[nid]) {
                    dist[nid] = nd;
                    prev[nid] = id;
                    pq.agregar(new double[]{nd + h(g, nid / C, nid % C, validas), nid});
                }
            }
        }
        ResultadoRuta r = new ResultadoRuta();
        r.explorados = explorados;
        if (fin >= 0) {
            LinkedList<int[]> path = new LinkedList<>();
            for (int x = fin; x != ini; x = prev[x]) path.addFirst(new int[]{x / C, x % C});
            r.ruta = path;
            r.costo = dist[fin];
        }
        r.nanos = System.nanoTime() - t0;
        return r;
    }
}
