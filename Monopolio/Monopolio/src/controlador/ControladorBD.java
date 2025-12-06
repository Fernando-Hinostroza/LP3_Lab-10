package controlador;

import modelo.*;                  // importa clases del modelo para usar en la BD
import java.sql.*;                // importa todo lo necesario para manejar sqlite
import java.util.ArrayList;       // lista dinamica para almacenar datos
import java.util.HashMap;         // mapa para relacionar jugadores con propiedades
import java.util.List;            // interfaz general para listas
import java.util.Map;             // interfaz general para mapas
import java.util.stream.Collectors; // para convertir una lista en texto csv
import java.awt.Color;            // para asignar color a cada jugador

public class ControladorBD {

    private Connection conn;      // conexion unica con la base de datos

    public ControladorBD() {
        this.conn = ConexionSQLite.getConnection(); // obtiene la conexion al iniciar
    }

    public List<Casilla> cargarTablero() {
        List<Casilla> casillas = new ArrayList<>(20); // crea lista para 20 casillas
        String sql = "SELECT * FROM Propiedades ORDER BY posicion"; // consulta ordenada por posicion
        
        try (Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) { // ejecuta la consulta

            while (rs.next()) { // recorre cada fila obtenida
                int pos = rs.getInt("posicion");       // posicion de la casilla
                String nombre = rs.getString("nombre"); // nombre de la casilla
                int precio = rs.getInt("precio");       // precio para saber si es propiedad

                if (precio == 0) { // casilla especial sin precio
                    CasillaEspecial c = new CasillaEspecial(nombre, pos); // crea casilla especial
                    c.setEstrategia(new EstrategiaEspecial()); // asigna estrategia especial
                    casillas.add(c); // agrega al tablero
                } else {
                    // crea casilla de propiedad normal
                    CasillaPropiedad c = new CasillaPropiedad(
                        nombre, pos, precio,
                        rs.getInt("alquiler_base"), // renta base
                        rs.getString("grupo_color")  // grupo de color
                    );
                    c.setEstrategia(new EstrategiaPropiedad()); // estrategia para propiedades
                    casillas.add(c); // agrega al tablero
                }
            }

        } catch (SQLException e) { e.printStackTrace(); } // muestra error si falla
        return casillas; // retorna todas las casillas listas
    }

    public void guardarPartida(Juego juego, String nombrePartida) {

        String sqlPartida = "INSERT INTO PartidasGuardadas(nombre_partida, turno_jugador_idx) VALUES(?, ?)";
        String sqlJugador = "INSERT INTO EstadoJugadores(id_partida_fk, nombre_jugador, dinero, posicion, propiedades_csv) VALUES(?, ?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false); // inicia transaccion manual

            PreparedStatement pstmtPartida = conn.prepareStatement(sqlPartida, Statement.RETURN_GENERATED_KEYS);
            pstmtPartida.setString(1, nombrePartida); // asigna nombre
            pstmtPartida.setInt(2, juego.getJugadores().indexOf(juego.getJugadorActual())); // turno actual
            pstmtPartida.executeUpdate(); // guarda la partida

            ResultSet rsKeys = pstmtPartida.getGeneratedKeys(); // obtiene id autogenerado
            int idPartida = rsKeys.next() ? rsKeys.getInt(1) : -1; // id de partida guardada

            PreparedStatement pstmtJugador = conn.prepareStatement(sqlJugador);

            for (Jugador j : juego.getJugadores()) {
                String propsCSV = j.getPropiedades().stream()
                    .map(p -> String.valueOf(p.getPosicion())) // convierte posiciones a texto
                    .collect(Collectors.joining(",")); // une todos en csv

                pstmtJugador.setInt(1, idPartida); // fk de partida
                pstmtJugador.setString(2, j.getNombre()); // nombre del jugador
                pstmtJugador.setInt(3, j.getDinero()); // dinero actual
                pstmtJugador.setInt(4, j.getPosicion()); // posicion en tablero
                pstmtJugador.setString(5, propsCSV); // propiedades como csv
                pstmtJugador.addBatch(); // agrega a ejecucion masiva
            }

            pstmtJugador.executeBatch(); // ejecuta guardado masivo
            conn.commit(); // confirma todos los cambios

        } catch (SQLException e) { e.printStackTrace(); } // si algo falla lo muestra
        finally { 
            try { conn.setAutoCommit(true); } catch(Exception e){} // vuelve al modo normal
        }
    }

    public Juego cargarPartida(int idPartida, Tablero tablero) {

        Juego juego = new Juego(); // crea nuevo objeto juego
        juego.getTablero().setCasillas(tablero.getCasillas()); // usa las casillas existentes

        String sqlP = "SELECT * FROM PartidasGuardadas WHERE id_partida = ?";
        String sqlJ = "SELECT * FROM EstadoJugadores WHERE id_partida_fk = ?";

        try (PreparedStatement psP = conn.prepareStatement(sqlP);
             PreparedStatement psJ = conn.prepareStatement(sqlJ)) {

            psP.setInt(1, idPartida); // pasa id de partida a buscar
            ResultSet rsP = psP.executeQuery(); // ejecuta carga

            if (rsP.next()) juego.setIndiceJugadorActual(rsP.getInt("turno_jugador_idx")); // restaura turno

            psJ.setInt(1, idPartida); // carga jugadores asociados
            ResultSet rsJ = psJ.executeQuery();

            List<Jugador> jugs = new ArrayList<>(); // lista de jugadores
            Map<Jugador, String> propsMap = new HashMap<>(); // mapa temporal para propiedades

            while (rsJ.next()) { // recorre cada jugador guardado
                Jugador j = new Jugador(
                    rsJ.getString("nombre_jugador"), // nombre
                    rsJ.getInt("dinero"),            // dinero
                    jugs.size()==0 ? Color.RED : Color.BLUE // color para dos jugadores
                );

                j.setPosicion(rsJ.getInt("posicion")); // restaura posicion en tablero
                jugs.add(j); // agrega jugador
                propsMap.put(j, rsJ.getString("propiedades_csv")); // guarda sus propiedades temporales
            }

            juego.setJugadores(jugs); // asigna lista final al juego

            // restaura propiedades reales a cada jugador
            for (Map.Entry<Jugador, String> e : propsMap.entrySet()) {
                for (String s : e.getValue().split(",")) { // separa csv
                    if (!s.isEmpty()) {
                        e.getKey().addPropiedad(
                            (CasillaPropiedad) tablero.getCasilla(Integer.parseInt(s)) // convierte string en posicion
                        );
                    }
                }
            }

            juego.setEstado(EstadoJuego.INICIO_TURNO); // deja el juego listo para jugar
            return juego; // retorna el juego restaurado

        } catch (SQLException e) { 
            return null; // retorna null si hubo error
        }
    }
}
