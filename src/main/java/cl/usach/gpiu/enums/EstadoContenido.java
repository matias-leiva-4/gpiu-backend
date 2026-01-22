package cl.usach.gpiu.enums;

/**
 * Enum que representa los estados del ciclo de vida del contenido en el sistema GPIU.
 * Estos estados controlan el flujo editorial desde la creación hasta la publicación.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
public enum EstadoContenido {
    /**
     * Contenido en estado de borrador - Aún no está listo para revisión
     */
    BORRADOR("Borrador", "Contenido en proceso de creación", false),

    /**
     * Contenido enviado a revisión - Pendiente de validación
     */
    EN_REVISION("En Revisión", "Pendiente de validación", false),

    /**
     * Contenido aprobado y publicado - Visible en PIU y portal web
     */
    PUBLICADO("Publicado", "Contenido visible públicamente", true),

    /**
     * Contenido rechazado - Devuelto a borrador con observaciones
     */
    RECHAZADO("Rechazado", "Requiere correcciones", false),

    /**
     * Contenido archivado - Ya no se muestra pero se conserva
     */
    ARCHIVADO("Archivado", "Contenido histórico no visible", false);

    private final String nombre;
    private final String descripcion;
    private final boolean visible;

    /**
     * Constructor del enum EstadoContenido.
     *
     * @param nombre Nombre descriptivo del estado
     * @param descripcion Descripción del estado
     * @param visible Indica si el contenido es visible públicamente en este estado
     */
    EstadoContenido(String nombre, String descripcion, boolean visible) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.visible = visible;
    }

    /**
     * Obtiene el nombre descriptivo del estado.
     *
     * @return Nombre del estado
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la descripción del estado.
     *
     * @return Descripción del estado
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Verifica si el contenido es visible públicamente en este estado.
     *
     * @return true si es visible, false en caso contrario
     */
    public boolean esVisible() {
        return visible;
    }

    /**
     * Verifica si el contenido puede ser editado en este estado.
     *
     * @return true si puede ser editado, false en caso contrario
     */
    public boolean esEditable() {
        return this == BORRADOR || this == RECHAZADO;
    }

    /**
     * Verifica si el contenido requiere validación.
     *
     * @return true si requiere validación, false en caso contrario
     */
    public boolean requiereValidacion() {
        return this == EN_REVISION;
    }

    /**
     * Obtiene el siguiente estado válido según el flujo editorial.
     *
     * @return Siguiente estado posible o null si no hay transición definida
     */
    public EstadoContenido getSiguienteEstado() {
        return switch (this) {
            case BORRADOR -> EN_REVISION;
            case EN_REVISION -> PUBLICADO;
            case PUBLICADO -> ARCHIVADO;
            default -> null;
        };
    }

    @Override
    public String toString() {
        return nombre;
    }
}