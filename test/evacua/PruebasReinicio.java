package evacua;

import evacua.edificio.Edificio;
import evacua.persistencia.GestorEscenarios;
import evacua.reportes.ReporteSimulacion;
import evacua.simulacion.*;

public class PruebasReinicio {
    private static void exigir(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
    }

    public static void main(String[] args) {
        Edificio base = GestorEscenarios.deTexto("HPPPS\n#PERSONAS\n0 1 ADULTO SANO\n0 0 ADULTO SANO");
        base.personas.remove(0);
        Edificio copia = base.copiaConPisos(2);
        exigir(copia.personas.get(0).id == 2 && copia.sigId == 3, "Copiar el plano renumeró al residente");
        MotorSimulacion m = new MotorSimulacion(base, new ParametrosSimulacion(), s -> {});
        for (TipoDesastre tipo : TipoDesastre.values()) {
            m.params.desastre = tipo;
            String primero = null;
            for (int intento = 0; intento < 2; intento++) {
                m.iniciar();
                exigir(base.personas.size() == 1 && base.personas.get(0).id == 2
                        && base.personas.get(0).c == 0 && base.personas.get(0).pasos == 0
                        && base.n[0][0].visitas == 0 && base.sigId == 3, "Estado inicial de " + tipo);
                while (m.paso()) {
                    exigir(m.tick < 3000, "Sin cierre en " + tipo);
                }
                String informe = ReporteSimulacion.general(m);
                if (intento == 0) primero = informe;
                else exigir(primero.equals(informe), "Reinicio no reproducible para " + tipo);
            }
        }
        System.out.println("Reinicio consecutivo y conservación de identidades OK");
    }
}
