package cl.usach.gpiu.enums;

/**
 * Enumeración que representa los diferentes tipos de eventos institucionales.
 * Incluye categorías para eventos culturales, deportivos, académicos y sociales.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
public enum TipoEvento {

    /**
     * Eventos culturales: obras de teatro, conciertos, exposiciones artísticas
     */
    CULTURAL("Cultural", "Eventos artísticos y culturales", "#9C27B0"),

    /**
     * Eventos deportivos: competencias, torneos, actividades físicas
     */
    DEPORTIVO("Deportivo", "Actividades deportivas y recreativas", "#4CAF50"),

    /**
     * Charlas: conferencias y presentaciones académicas
     */
    CHARLA("Charla", "Conferencias y presentaciones", "#2196F3"),

    /**
     * Talleres: actividades prácticas y de capacitación
     */
    TALLER("Taller", "Actividades prácticas y capacitación", "#FF9800"),

    /**
     * Seminarios: eventos académicos formales
     */
    SEMINARIO("Seminario", "Eventos académicos formales", "#3F51B5"),

    /**
     * Ceremonias: eventos institucionales oficiales
     */
    CEREMONIA("Ceremonia", "Eventos institucionales oficiales", "#E91E63"),

    /**
     * Ferias: exposiciones y muestras
     */
    FERIA("Feria", "Exposiciones y muestras", "#00BCD4"),

    /**
     * Congresos: eventos académicos de gran escala
     */
    CONGRESO("Congreso", "Eventos académicos de gran escala", "#673AB7"),

    /**
     * Eventos sociales: actividades de integración y convivencia
     */
    SOCIAL("Social", "Actividades de integración", "#FFEB3B"),

    /**
     * Competencias: torneos y concursos
     */
    COMPETENCIA("Competencia", "Torneos y concursos", "#F44336");

    private final String nombre;
    private final String descripcion;
    private final String colorHex;

    /**
     * Constructor del enum TipoEvento.
     *
     * @param nombre Nombre descriptivo del tipo de evento
     * @param descripcion Descripción del tipo de evento
     * @param colorHex Color en formato hexadecimal para representación visual
     */
    TipoEvento(String nombre, String descripcion, String colorHex) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.colorHex = colorHex;
    }

    /**
     * Obtiene el nombre del tipo de evento.
     *
     * @return Nombre descriptivo
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la descripción del tipo de evento.
     *
     * @return Descripción del tipo
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene el color hexadecimal asociado al tipo de evento.
     *
     * @return Color en formato hex (ej: "#9C27B0")
     */
    public String getColorHex() {
        return colorHex;
    }

    /**
     * Obtiene el color en formato RGB para uso en aplicaciones web.
     *
     * @return Color en formato RGB (ej: "rgb(156, 39, 176)")
     */
    public String getColorRGB() {
        int r = Integer.parseInt(colorHex.substring(1, 3), 16);
        int g = Integer.parseInt(colorHex.substring(3, 5), 16);
        int b = Integer.parseInt(colorHex.substring(5, 7), 16);
        return String.format("rgb(%d, %d, %d)", r, g, b);
    }

    /**
     * Verifica si el tipo de evento es académico.
     *
     * @return true si es CHARLA, TALLER, SEMINARIO o CONGRESO
     */
    public boolean esAcademico() {
        return this == CHARLA || this == TALLER || this == SEMINARIO || this == CONGRESO;
    }

    /**
     * Verifica si el tipo de evento es recreativo.
     *
     * @return true si es DEPORTIVO, CULTURAL o SOCIAL
     */
    public boolean esRecreativo() {
        return this == DEPORTIVO || this == CULTURAL || this == SOCIAL;
    }

    /**
     * Verifica si el tipo de evento es formal.
     *
     * @return true si es CEREMONIA, CONGRESO o SEMINARIO
     */
    public boolean esFormal() {
        return this == CEREMONIA || this == CONGRESO || this == SEMINARIO;
    }

    /**
     * Verifica si el tipo de evento es competitivo.
     *
     * @return true si es DEPORTIVO o COMPETENCIA
     */
    public boolean esCompetitivo() {
        return this == DEPORTIVO || this == COMPETENCIA;
    }

    /**
     * Obtiene todos los tipos de eventos académicos.
     *
     * @return Array con los tipos académicos
     */
    public static TipoEvento[] getAcademicos() {
        return new TipoEvento[]{CHARLA, TALLER, SEMINARIO, CONGRESO};
    }

    /**
     * Obtiene todos los tipos de eventos recreativos.
     *
     * @return Array con los tipos recreativos
     */
    public static TipoEvento[] getRecreativos() {
        return new TipoEvento[]{DEPORTIVO, CULTURAL, SOCIAL};
    }

    /**
     * Obtiene todos los tipos de eventos formales.
     *
     * @return Array con los tipos formales
     */
    public static TipoEvento[] getFormales() {
        return new TipoEvento[]{CEREMONIA, CONGRESO, SEMINARIO};
    }

    /**
     * Busca un tipo de evento por su nombre (case-insensitive).
     *
     * @param nombre Nombre del tipo de evento
     * @return El TipoEvento correspondiente o null si no se encuentra
     */
    public static TipoEvento buscarPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }

        for (TipoEvento tipo : values()) {
            if (tipo.nombre.equalsIgnoreCase(nombre.trim())) {
                return tipo;
            }
        }
        return null;
    }

    /**
     * Representación en formato legible del tipo de evento.
     *
     * @return Nombre del tipo de evento
     */
    @Override
    public String toString() {
        return nombre;
    }
}