package cl.usach.gpiu.enums;

/**
 * Enum que representa los diferentes roles de usuario en el sistema GPIU.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
public enum Rol {
    /**
     * Usuario administrador del PIU - Responsable de registrar, instalar,
     * activar y dar de baja los PIU
     */
    ADMINISTRADOR_PIU("Administrador de PIU", "Gestión completa de dispositivos PIU"),

    /**
     * Gestor del PIU - Encargado de monitorear el estado de los PIU y
     * definir acciones ante fallas
     */
    GESTOR_PIU("Gestor de PIU", "Monitoreo y mantenimiento de PIU"),

    /**
     * Operador del PIU - Supervisa la red completa, ejecuta operaciones
     * de control y genera estadísticas
     */
    OPERADOR_PIU("Operador de PIU", "Supervisión y operación de red PIU"),

    /**
     * Estudiante - Consulta información académica personal (malla, matrícula,
     * horarios, ubicación de salas)
     */
    ESTUDIANTE("Estudiante", "Acceso a información académica personal"),

    /**
     * Profesor - Consulta cursos, horarios y ubicación de salas asignadas
     */
    PROFESOR("Profesor", "Acceso a información de cursos y horarios"),

    /**
     * Funcionario - Consulta funciones y agenda institucional
     */
    FUNCIONARIO("Funcionario", "Acceso a agenda y funciones institucionales"),

    /**
     * Visitante - Accede a información pública sobre la universidad,
     * campus y eventos
     */
    VISITANTE("Visitante", "Acceso a información pública");

    private final String nombre;
    private final String descripcion;

    /**
     * Constructor del enum Rol.
     *
     * @param nombre Nombre descriptivo del rol
     * @param descripcion Descripción de las funciones del rol
     */
    Rol(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el nombre descriptivo del rol.
     *
     * @return Nombre del rol
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la descripción de las funciones del rol.
     *
     * @return Descripción del rol
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Verifica si el rol es un rol administrativo (Admin, Gestor u Operador PIU).
     *
     * @return true si es rol administrativo, false en caso contrario
     */
    public boolean esRolAdministrativo() {
        return this == ADMINISTRADOR_PIU || this == GESTOR_PIU || this == OPERADOR_PIU;
    }

    /**
     * Verifica si el rol puede acceder a información privada.
     *
     * @return true si puede acceder a información privada, false en caso contrario
     */
    public boolean puedeAccederInformacionPrivada() {
        return this != VISITANTE;
    }

    @Override
    public String toString() {
        return nombre;
    }
}