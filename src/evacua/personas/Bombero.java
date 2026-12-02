package evacua.personas;

public final class Bombero extends PersonalRescate {
    public int foco = -1;
    public Bombero(int id, int f, int c, int resistencia) {
        super(id, EstadoSalud.SANO, f, c, resistencia);
        alertada = true;
    }
    @Override public String etiqueta() { return "P" + id + " (Bombero, " + salud + ")"; }

    public int prioridad(Persona p, evacua.edificio.Nodo n) {
        if (p == this || p instanceof Bombero || !p.activa() || p.asistida) return 5;
        if (n.fuegoActivo) return 1;
        if (n.humo >= 95) return 2;
        if (p.salud == EstadoSalud.HERIDO || p.salud == EstadoSalud.INCAPACITADO) return 3;
        return p.tipo == TipoPersona.NINO || p.tipo == TipoPersona.MOVILIDAD ? 4 : 5;
    }
}
