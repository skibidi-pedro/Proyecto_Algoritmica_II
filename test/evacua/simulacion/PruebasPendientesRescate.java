package evacua.simulacion;

import evacua.edificio.Edificio;
import evacua.persistencia.GestorEscenarios;
import evacua.personas.*;

public class PruebasPendientesRescate {
    private static void exigir(boolean cumple, String mensaje) {
        if (!cumple) throw new AssertionError(mensaje);
    }

    private static MotorSimulacion iniciar(String plano, TipoDesastre tipo, int origen, boolean astar,
                                           PersonalRescate... personal) {
        Edificio edificio = GestorEscenarios.deTexto(plano);
        for (PersonalRescate r : personal) edificio.personas.add(r);
        ParametrosSimulacion params = new ParametrosSimulacion();
        params.astar = astar;
        params.desastre = tipo;
        params.nivel = Intensidad.BAJA;
        params.gas = TipoGas.GAS_NATURAL;
        params.origenManual = true;
        params.pisoOrigen = params.filaOrigen = 0;
        params.colOrigen = origen;
        params.prob = 0;
        params.capacidad = 1;
        MotorSimulacion motor = new MotorSimulacion(edificio, params, s -> {});
        motor.iniciar();
        return motor;
    }

    private static void terminar(MotorSimulacion m) {
        for (int i = 0; i < 80 && !m.finalizado(); i++) m.paso();
        exigir(m.terminado, "El escenario debe terminar correctamente: " + m.resultadoEscenario());
    }

    static void rescateTrasCongestion(boolean astar) {
        // El rescatista toma su turno antes de que el adulto libere el pasillo.
        MotorSimulacion m = iniciar("SPPH\n.S..\n#PERSONAS\n0 0 RESCATE SANO\n0 3 NINO INCAPACITADO\n0 1 ADULTO SANO",
                TipoDesastre.NINGUNO, 0, astar);
        Persona r = m.mapa.personas.get(0);
        Persona paciente = m.mapa.personas.get(1), adulto = m.mapa.personas.get(2);
        m.paso();
        exigir(r.activa() && adulto.evacuada, "Un pasillo ocupado por un tick no cancela el rescate");
        terminar(m);
        exigir(paciente.evacuada && paciente.asistida && r.tEvac >= paciente.tEvac && m.salidas.tamano() == 2,
                "La salida cuenta una sola vez a cada residente");
    }

    static void bomberoTrasExtincion(boolean astar) {
        Bombero b = new Bombero(20, 0, 0, 100);
        MotorSimulacion m = iniciar("SPPPH\n#PERSONAS\n0 4 NINO SANO", TipoDesastre.INCENDIO, 0, astar, b);
        Persona nino = m.mapa.personas.get(0);
        m.paso();
        exigir(b.activa() && m.mapa.n[0][0].extincion == 1, "Trabaja en el foco situado en la salida");
        m.paso();
        exigir(m.mapa.n[0][0].protegido, "Completa los dos ticks de extinción");
        m.paso();
        exigir(b.activa() && (b.objetivo == nino || b.transportando), "El bombero hereda el rescate tras apagar el foco");
        terminar(m);
        exigir(nino.evacuada && nino.asistida && b.tEvac >= nino.tEvac, "Entrega al niño antes de salir");
    }

    static void hazmatTrasCongestion(boolean astar) {
        Hazmat h = new Hazmat(20, 0, 0, 100);
        MotorSimulacion m = iniciar("SPSH\n.S..\n#PERSONAS\n0 1 ADULTO SANO",
                TipoDesastre.FUGA_DE_GAS, 3, astar, h);
        m.mapa.personas.get(0).alertada = true;
        m.paso();
        exigir(h.activa(), "HAZMAT conserva la reparación mientras se libera el acceso a la fuente");
        for (int i = 0; i < 12 && !m.emergencia().fuga.reparada(); i++) {
            exigir(h.activa(), "Cruzar otra salida camino a la fuga no termina el servicio");
            m.paso();
        }
        exigir(m.emergencia().fuga.reparada() && h.c == 3, "HAZMAT llega y completa la reparación");
        int cierre = m.tick;
        terminar(m);
        exigir(h.tEvac > cierre && m.salidas.tamano() == 1, "Se retira tras cerrar la fuente");
    }

    static void bomberoConAccesoLleno(boolean astar) {
        Bombero b = new Bombero(20, 0, 0, 100);
        MotorSimulacion m = iniciar("SPPDH\n.S...\n#PERSONAS\n0 1 ADULTO SANO", TipoDesastre.INCENDIO, 4, astar, b);
        m.mapa.personas.get(0).alertada = true;
        m.paso();
        exigir(b.activa() && b.foco == 4, "El acceso temporalmente lleno no cancela la extinción");
        terminar(m);
        exigir(m.mapa.n[0][4].protegido && b.fuera(), "El bombero se retira después de extinguir");
    }

    static void accesoPermanentementeLleno(boolean astar) {
        MotorSimulacion m = iniciar("SPPH\n#PERSONAS\n0 0 RESCATE SANO\n0 1 ADULTO SANO\n0 3 NINO INCAPACITADO",
                TipoDesastre.NINGUNO, 0, astar);
        Persona r = m.mapa.personas.get(0);
        m.registrarFallecimiento(m.mapa.personas.get(1), "prueba");
        m.paso();
        exigir(r.fuera() && !m.mapa.personas.get(2).asistida, "Un acceso ocupado permanentemente impide el rescate");
    }

    static void despejeTrasEntrega(boolean astar) {
        PersonalRescate r = new PersonalRescate(20, EstadoSalud.SANO, 0, 0);
        MotorSimulacion m = iniciar("SPPp\n#PERSONAS\n0 0 NINO INCAPACITADO", TipoDesastre.TERREMOTO, 0, astar, r);
        Persona paciente = m.mapa.personas.get(0);
        m.rnd.setSeed(0);
        m.paso();
        exigir(paciente.evacuada && r.activa(), "El portador entrega al paciente y conserva el despeje pendiente");
        for (int i = 0; i < 8 && m.mapa.n[0][3].bloqueado; i++) {
            exigir(r.activa(), "Continúa en servicio hasta despejar el paso");
            m.rnd.setSeed(0);
            m.paso();
        }
        exigir(!m.mapa.n[0][3].bloqueado, "Se acerca al derrumbe y completa la reparación");
        for (int i = 0; i < 8 && !r.fuera(); i++) {
            m.rnd.setSeed(0);
            m.paso();
        }
        exigir(r.fuera() && !r.evacuada && m.salidas.tamano() == 1, "Finaliza el servicio sin duplicar la entrega");
    }

    static void esperaAlSegundoPortador(boolean astar) {
        MotorSimulacion m = iniciar("SPPPH\n#PERSONAS\n0 4 RESCATE SANO\n0 4 NINO INCAPACITADO\n"
                + "0 0 RESCATE SANO\n0 1 MOVILIDAD INCAPACITADO", TipoDesastre.NINGUNO, 0, astar);
        m.params.capacidad = 3;
        Persona paciente = m.mapa.personas.get(3);
        terminar(m);
        exigir(paciente.evacuada && paciente.asistida && m.salidas.tamano() == 2,
                "El segundo portador sigue disponible mientras su compañero atiende al niño");
    }

    public static void main(String[] args) {
        for (boolean astar : new boolean[]{false, true}) {
            rescateTrasCongestion(astar);
            bomberoTrasExtincion(astar);
            hazmatTrasCongestion(astar);
            bomberoConAccesoLleno(astar);
            accesoPermanentementeLleno(astar);
            despejeTrasEntrega(astar);
            esperaAlSegundoPortador(astar);
        }
        System.out.println("Pendientes de rescate, extinción, fuga y despeje con Dijkstra y A*: OK");
    }
}
