package cl.duoc.corefitness.pruebas;

import cl.duoc.corefitness.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.getConnection()) {

            System.out.println("Conexión exitosa a MySQL");
            System.out.println("Base de datos: " + conexion.getCatalog());

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());

        }
    }
}
