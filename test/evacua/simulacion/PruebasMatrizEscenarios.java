package evacua.simulacion;

import evacua.edificio.Edificio;
import evacua.persistencia.GestorEscenarios;
import evacua.personas.Persona;
import evacua.personas.PersonalRescate;
import evacua.reportes.ReporteSimulacion;

public class PruebasMatrizEscenarios {
    private static String ejecutar(Edificio base, ParametrosSimulacion params) {
        MotorSimulacion motor = new MotorSimulacion(base.copia(), params.copia(), s -> {});
        int[] cierres = {0};
        motor.alTerminar = () -> cierres[0]++;
        motor.iniciar();
        do {
            if (motor.tick >= 3000) throw new AssertionError("Excedió el presupuesto de prueba");
        } while (motor.paso());
        int tickFinal = motor.tick;
        if (motor.paso() || motor.tick != tickFinal || cierres[0] != 1)
            throw new AssertionError("El cierre avanzó de " + tickFinal + " a " + motor.tick + ", callbacks=" + cierres[0]);
        if (motor.salidas.tamano() != motor.evacuadas())
            throw new AssertionError("La cola de salida difiere del contador");
        StringBuilder salida = new StringBuilder(ReporteSimulacion.general(motor));
        for (Persona p : motor.mapa.personas) {
            if (!motor.mapa.dentro(p.f, p.c) || p.evacuada && (p instanceof PersonalRescate || p.tickMuerte >= 0))
                throw new AssertionError("Estado final imposible para P" + p.id);
            salida.append(ReporteSimulacion.individual(p));
        }
        return salida.toString();
    }

    public static void main(String[] args) {
        Edificio base = GestorEscenarios.deTexto("HPPPS\nPPPPP\n#PERSONAS\n0 0 ADULTO SANO\n1 1 NINO SANO");
        int casos = 0;
        for (TipoDesastre tipo : TipoDesastre.values()) {
            for (Intensidad nivel : Intensidad.values()) {
                if (tipo == TipoDesastre.NINGUNO && nivel != Intensidad.BAJA) continue;
                for (TipoGas gas : TipoGas.values()) {
                    if (tipo != TipoDesastre.FUGA_DE_GAS && gas != TipoGas.GAS_NATURAL) continue;
                    for (int semilla : new int[]{1, 7, 42}) {
                        for (boolean astar : new boolean[]{false, true}) {
                            ParametrosSimulacion p = new ParametrosSimulacion();
                            p.desastre = tipo;
                            p.nivel = nivel;
                            p.gas = gas;
                            p.semilla = semilla;
                            p.astar = astar;
                            try {
                                if (!ejecutar(base, p).equals(ejecutar(base, p)))
                                    throw new AssertionError("Reportes diferentes al repetir la semilla");
                            } catch (AssertionError e) {
                                throw new AssertionError(tipo + "/" + nivel + "/" + gas + "/" + semilla + "/A*=" + astar, e);
                            }
                            casos++;
                        }
                    }
                }
            }
        }
        System.out.println(casos + " configuraciones reproducibles, " + (casos * 2) + " ejecuciones.");
    }
}
