package cl.usach.gpiu.enums;

/**
 * Enum que representa los diferentes tipos de contenido que se pueden gestionar
 * en el sistema GPIU.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
public enum TipoContenido {
    /**
     * Información general de la universidad (historia, estructura organizacional,
     * distribución de campus)
     */
    INFORMACION_GENERAL("Información General", "Historia y estructura de la universidad", true),

    /**
     * Eventos culturales y actividades no académicas
     */
    EVENTO("Evento", "Actividades culturales y extracurriculares", true),

    /**
     * Información sobre procesos administrativos (plazos de matrícula,
     * fechas de exámenes, normativas)
     */
    PROCESO_ADMINISTRATIVO("Proceso Administrativo", "Plazos y normativas institucionales", true),

    /**
     * Noticia o aviso institucional
     */
    NOTICIA("Noticia", "Noticias y avisos de la institución", true),

    /**
     * Información académica privada del estudiante (malla curricular,
     * estado de matrícula, horarios)
     */
    INFORMACION_ACADEMICA("Información Académica", "Datos académicos personales del estudiante", false),

    /**
     * Información de cursos del profesor (cursos, horarios, salas asignadas)
     */
    INFORMACION_DOCENTE("Información Docente", "Datos de cursos y horarios del profesor", false),

    /**
     * Información del funcionario (funciones y agenda institucional)
     */
    INFORMACION_FUNCIONARIO("Información Funcionario", "Agenda y funciones del funcionario", false),

    /**
     * Información sobre normativas y reglamentos
     */
    NORMATIVA("Normativa", "Reglamentos y normativas institucionales", true);

    private final String nombre;
    private final String descripcion;
    private final boolean esPublico;

    /**
     * Constructor del enum TipoContenido.
     *
     * @param nombre Nombre descriptivo del tipo de contenido
     * @param descripcion Descripción del tipo de contenido
     * @param esPublico Indica si el contenido es público (true) o privado (false)
     */
    TipoContenido(String nombre, String descripcion, boolean esPublico) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.esPublico = esPublico;
    }

    /**
     * Obtiene el nombre descriptivo del tipo de contenido.
     *
     * @return Nombre del tipo de contenido
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la descripción del tipo de contenido.
     *
     * @return Descripción del tipo de contenido
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Verifica si el contenido es de acceso público.
     *
     * @return true si es público, false si es privado
     */
    public boolean esPublico() {
        return esPublico;
    }

    /**
     * Verifica si el contenido es de acceso privado (requiere autenticación).
     *
     * @return true si es privado, false si es público
     */
    public boolean esPrivado() {
        return !esPublico;
    }

    /**
     * Verifica si el tipo de contenido requiere validación antes de publicarse.
     *
     * @return true si requiere validación, false en caso contrario
     */
    public boolean requiereValidacion() {
        // El contenido privado no requiere validación ya que proviene de sistemas externos
        return esPublico;
    }

    /**
     * Verifica si el contenido puede tener asociado un evento.
     *
     * @return true si puede tener evento asociado, false en caso contrario
     */
    public boolean puedeTenerEvento() {
        return this == EVENTO || this == NOTICIA;
    }

    @Override
    public String toString() {
        return nombre;
    }
}