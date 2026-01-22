package cl.usach.gpiu.enums;

/**
 * Enum que representa los diferentes estados operativos de un dispositivo
 * Punto de Información Universitaria (PIU).
 *
 * @author Equipo GPIU
 * @version 1.0
 */
public enum EstadoPIU {
    /**
     * PIU operativo y funcionando correctamente
     */
    ACTIVO("Activo", "PIU operativo y en funcionamiento", true, 0),

    /**
     * PIU en mantenimiento programado o preventivo
     */
    EN_MANTENIMIENTO("En Mantenimiento", "PIU temporalmente fuera de servicio por mantenimiento", false, 1),

    /**
     * PIU con falla o error que requiere atención
     */
    EN_FALLA("En Falla", "PIU con problemas técnicos que requieren reparación", false, 3),

    /**
     * PIU desconectado permanentemente o en proceso de traslado
     */
    DESCONECTADO("Desconectado", "PIU fuera de servicio permanentemente o en traslado", false, 2),

    /**
     * PIU en proceso de instalación inicial
     */
    EN_INSTALACION("En Instalación", "PIU siendo configurado para puesta en marcha", false, 1),

    /**
     * PIU en espera de aprobación para desconexión
     */
    PENDIENTE_DESCONEXION("Pendiente de Desconexión", "Solicitud de desconexión en proceso", true, 2);

    private final String nombre;
    private final String descripcion;
    private final boolean operativo;
    private final int nivelPrioridad; // 0=normal, 1=baja prioridad, 2=media prioridad, 3=alta prioridad

    /**
     * Constructor del enum EstadoPIU.
     *
     * @param nombre Nombre descriptivo del estado
     * @param descripcion Descripción del estado
     * @param operativo Indica si el PIU está operativo en este estado
     * @param nivelPrioridad Nivel de prioridad de atención (0-3)
     */
    EstadoPIU(String nombre, String descripcion, boolean operativo, int nivelPrioridad) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.operativo = operativo;
        this.nivelPrioridad = nivelPrioridad;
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
     * Verifica si el PIU está operativo en este estado.
     *
     * @return true si está operativo, false en caso contrario
     */
    public boolean esOperativo() {
        return operativo;
    }

    /**
     * Obtiene el nivel de prioridad de atención del estado.
     *
     * @return Nivel de prioridad (0=normal, 1=baja, 2=media, 3=alta)
     */
    public int getNivelPrioridad() {
        return nivelPrioridad;
    }

    /**
     * Verifica si el estado requiere intervención técnica urgente.
     *
     * @return true si requiere atención urgente, false en caso contrario
     */
    public boolean requiereAtencionUrgente() {
        return this == EN_FALLA;
    }

    /**
     * Verifica si el PIU puede recibir usuarios en este estado.
     *
     * @return true si puede recibir usuarios, false en caso contrario
     */
    public boolean puedeRecibirUsuarios() {
        return operativo && this != PENDIENTE_DESCONEXION;
    }

    /**
     * Verifica si se pueden realizar operaciones de configuración.
     *
     * @return true si se pueden realizar configuraciones, false en caso contrario
     */
    public boolean permiteConfiguracion() {
        return this == EN_INSTALACION || this == EN_MANTENIMIENTO;
    }

    /**
     * Obtiene el color asociado al estado para visualización en interfaz.
     *
     * @return Código de color hexadecimal
     */
    public String getColorEstado() {
        return switch (this) {
            case ACTIVO -> "#28a745"; // Verde
            case EN_MANTENIMIENTO -> "#ffc107"; // Amarillo
            case EN_FALLA -> "#dc3545"; // Rojo
            case DESCONECTADO -> "#6c757d"; // Gris
            case EN_INSTALACION -> "#17a2b8"; // Azul claro
            case PENDIENTE_DESCONEXION -> "#fd7e14"; // Naranja
        };
    }

    @Override
    public String toString() {
        return nombre;
    }
}