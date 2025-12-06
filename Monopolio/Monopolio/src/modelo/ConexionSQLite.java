package modelo;

import java.sql.*;   // Importamos todas las clases de java.sql para manejar conexiones, consultas y comandos SQL

public class ConexionSQLite {
    private static Connection conn = null;   // Guarda la conexión activa a la base de datos
    private static String url = "jdbc:sqlite:monopoly.db";   // Ruta del archivo SQLite donde se guardaran los datos del juego

    public static Connection getConnection() {   // Metodo que devuelve la conexión activa, o la crea si aun no existe
        if (conn == null) {   // Verifica si ya hay una conexión creada
            try {
                conn = DriverManager.getConnection(url);   // Abre la conexión usando el DriverManager
                System.out.println("Conexión a SQLite establecida.");   // Mensaje informativo de conexion correcta
            } catch (SQLException e) { e.printStackTrace(); }   // Muestra el error SQL por consola si falla
        }
        return conn;   // Retorna la conexión ya lista para usar
    }

    public static void inicializarDB() {   // Metodo principal que crea las tablas si no existen y carga los datos iniciales
    	// Script SQL para tabla de propiedades
        String sqlPropiedades = "CREATE TABLE IF NOT EXISTS Propiedades (posicion INTEGER PRIMARY KEY, nombre TEXT, precio INTEGER, alquiler_base INTEGER, grupo_color TEXT)";
        // Tabla para guardar partidas
        String sqlPartidas = "CREATE TABLE IF NOT EXISTS PartidasGuardadas (id_partida INTEGER PRIMARY KEY AUTOINCREMENT, nombre_partida TEXT, fecha_guardado DATETIME, turno_jugador_idx INTEGER)";
        // Tabla para registrar el estado de cada jugador
        String sqlEstado = "CREATE TABLE IF NOT EXISTS EstadoJugadores (id_estado INTEGER PRIMARY KEY AUTOINCREMENT, id_partida_fk INTEGER, nombre_jugador TEXT, dinero INTEGER, posicion INTEGER, propiedades_csv TEXT, FOREIGN KEY(id_partida_fk) REFERENCES PartidasGuardadas(id_partida))";

        Connection conn = getConnection();   // Obtenemos la conexión para ejecutar los SQL
        try (Statement stmt = conn.createStatement()) {   // Creamos un Statement para ejecutar comandos SQL
            stmt.execute(sqlPropiedades);   // Crea la tabla Propiedades
            stmt.execute(sqlPartidas);   // Crea la tabla PartidasGuardadas
            stmt.execute(sqlEstado);   // Crea la tabla EstadoJugadores
            
            // Actualiza los datos (Borra y reinserta con Puno)
            poblarDatosPeru(stmt);   // Llama al metodo que carga todas las propiedades del tablero versión PERÚ
            
        } catch (SQLException e) { e.printStackTrace(); }   // Muestra cualquier error de SQL
    }

    private static void poblarDatosPeru(Statement stmt) throws SQLException {   // Metodo privado para insertar todas las propiedades personalizadas de Perú
        stmt.execute("DELETE FROM Propiedades;");   // Limpia la tabla para evitar insertar duplicados

        // Fila Superior (Norte - Celeste) – Insercion de las primeras casillas
        stmt.execute("INSERT INTO Propiedades VALUES(0, 'GO', 0, 0, 'ESPECIAL');");   // Casilla GO del inicio
        stmt.execute("INSERT INTO Propiedades VALUES(1, 'Tumbes', 100, 10, 'AZUL_CLARO');");   // Departamento Tumbes
        stmt.execute("INSERT INTO Propiedades VALUES(2, 'Cofre', 0, 0, 'ESPECIAL');");   // Casilla de cofre (evento aleatorio)
        stmt.execute("INSERT INTO Propiedades VALUES(3, 'Piura', 120, 12, 'AZUL_CLARO');");   // Propiedad Piura
        stmt.execute("INSERT INTO Propiedades VALUES(4, 'Lambayeque', 120, 12, 'AZUL_CLARO');");   // Propiedad Lambayeque
        stmt.execute("INSERT INTO Propiedades VALUES(5, 'EN LA CARCEL', 0, 0, 'ESPECIAL');");   // Casilla de cárcel

        // Columna Derecha (Sierra/Selva - Rosa)
        stmt.execute("INSERT INTO Propiedades VALUES(6, 'Ica', 140, 14, 'ROSA');");   // Propiedad Ica
        stmt.execute("INSERT INTO Propiedades VALUES(7, 'Suerte', 0, 0, 'ESPECIAL');");   // Casilla de suerte
        stmt.execute("INSERT INTO Propiedades VALUES(8, 'Huancayo', 160, 16, 'ROSA');");   // Propiedad Huancayo
        stmt.execute("INSERT INTO Propiedades VALUES(9, 'Cajamarca', 160, 16, 'ROSA');");   // Propiedad Cajamarca

        // Fila Inferior (Sur - Naranja)
        stmt.execute("INSERT INTO Propiedades VALUES(10, 'PARADA LIBRE', 0, 0, 'ESPECIAL');");   // Casilla para descansar
        stmt.execute("INSERT INTO Propiedades VALUES(11, 'Puno', 200, 20, 'NARANJA');");   // Nueva propiedad personalizada Puno
        stmt.execute("INSERT INTO Propiedades VALUES(12, 'Cofre', 0, 0, 'ESPECIAL');");   // Casilla cofre (evento aleatorio)
        stmt.execute("INSERT INTO Propiedades VALUES(13, 'Trujillo', 220, 22, 'NARANJA');");   // Propiedad Trujillo
        stmt.execute("INSERT INTO Propiedades VALUES(14, 'Arequipa', 240, 24, 'NARANJA');");   // Propiedad Arequipa
        stmt.execute("INSERT INTO Propiedades VALUES(15, 'A LA CARCEL', 0, 0, 'ESPECIAL');");   // Casilla que manda directo a prisión

        // Columna Izquierda (Top - Verde)
        stmt.execute("INSERT INTO Propiedades VALUES(16, 'Loreto', 300, 30, 'VERDE');");   // Propiedad Loreto
        stmt.execute("INSERT INTO Propiedades VALUES(17, 'Tacna', 300, 30, 'VERDE');");   // Propiedad Tacna
        stmt.execute("INSERT INTO Propiedades VALUES(18, 'Suerte', 0, 0, 'ESPECIAL');");   // Casilla suerte
        stmt.execute("INSERT INTO Propiedades VALUES(19, 'Cusco', 400, 40, 'VERDE');");   // Propiedad Cusco
        
        System.out.println("Datos de PERÚ (Con Puno) cargados.");   // Mensaje informativo que confirma la carga de datos
    }
}
