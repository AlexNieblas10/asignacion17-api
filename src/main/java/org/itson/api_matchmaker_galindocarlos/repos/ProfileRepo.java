/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itson.api_matchmaker_galindocarlos.repos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.logging.Logger;
import org.itson.api_matchmaker_galindocarlos.DTOS.ProfileDTO;
import org.itson.api_matchmaker_galindocarlos.util.ConexionBD;

/**
 *
 * @author Usuario
 */
public class ProfileRepo {
        
    private static final Logger logger = Logger.getLogger(ProfileRepo.class.getName());
    
    public void createProfile(ProfileDTO profileDTO){
        try {
            // Validar campos requeridos
            if(profileDTO.getNombre() == null || profileDTO.getNombre().isEmpty()) {
                logger.warning("Validation failed: nombre is required");
                return;
            }
            if(profileDTO.getFechaNacimiento() == null) {
                logger.warning("Validation failed: fechaNacimiento is required");
                return;
            }
            if(profileDTO.getGenero() == null || profileDTO.getGenero().isEmpty()) {
                logger.warning("Validation failed: genero is required");
                return;
            }
            if(profileDTO.getPais() == null || profileDTO.getPais().isEmpty()) {
                logger.warning("Validation failed: pais is required");
                return;
            }
            if(profileDTO.getEdad() <= 0) {
                logger.warning("Validation failed: edad must be greater than 0");
                return;
            }

            Connection conexion = ConexionBD.obtenerConexion();
            String sql = "INSERT INTO profile (nombre, apellido_paterno, apellido_materno, " +
                        "fecha_nacimiento, edad, genero, pais, correo_electronico, " +
                        "telefono, celular, direccion, foto_url) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement stmt = conexion.prepareStatement(sql);
            stmt.setString(1, profileDTO.getNombre());
            stmt.setString(2, profileDTO.getApellidoPaterno());
            stmt.setString(3, profileDTO.getApellidoMaterno());
            // Convertir java.util.Date a java.sql.Date
            stmt.setDate(4, new java.sql.Date(profileDTO.getFechaNacimiento().getTime()));
            stmt.setInt(5, profileDTO.getEdad());
            stmt.setString(6, profileDTO.getGenero());
            stmt.setString(7, profileDTO.getPais());
            stmt.setString(8, profileDTO.getCorreoElectronico());
            stmt.setString(9, profileDTO.getTelefono());
            stmt.setString(10, profileDTO.getCelular());
            stmt.setString(11, profileDTO.getDireccion());
            stmt.setString(12, profileDTO.getFotoUrl());

            int resultado = stmt.executeUpdate();

            if(resultado > 0) {
                logger.info("Profile created successfully");
            } else {
                logger.warning("Failed to create profile");
            }

            stmt.close();
            conexion.close();

        }catch (SQLException e) {
            logger.severe("Database error: " + e.getMessage());
        }
    }

    public ProfileDTO findMatchingProfile(String genero, String pais, int edad) {
        ProfileDTO result = null;

        try {
            // Validar parámetros de entrada
            if(genero == null || genero.isEmpty()) {
                logger.warning("Validation failed: genero is required");
                return null;
            }
            if(pais == null || pais.isEmpty()) {
                logger.warning("Validation failed: pais is required");
                return null;
            }
            if(edad <= 0) {
                logger.warning("Validation failed: edad must be greater than 0");
                return null;
            }

            Connection conexion = ConexionBD.obtenerConexion();

            // Query con coincidencia exacta en los 3 criterios, ordenamiento aleatorio
            String sql = "SELECT id, nombre, apellido_paterno, apellido_materno, " +
                        "fecha_nacimiento, edad, genero, pais, correo_electronico, " +
                        "telefono, celular, direccion, foto_url " +
                        "FROM profile " +
                        "WHERE genero = ? AND pais = ? AND edad = ? " +
                        "ORDER BY RAND() " +
                        "LIMIT 1";

            PreparedStatement stmt = conexion.prepareStatement(sql);
            stmt.setString(1, genero);
            stmt.setString(2, pais);
            stmt.setInt(3, edad);

            // Ejecutar query
            ResultSet rs = stmt.executeQuery();

            // Mapear resultado a ProfileDTO
            if(rs.next()) {
                result = new ProfileDTO();
                result.setNombre(rs.getString("nombre"));
                result.setApellidoPaterno(rs.getString("apellido_paterno"));
                result.setApellidoMaterno(rs.getString("apellido_materno"));
                result.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
                result.setEdad(rs.getInt("edad"));
                result.setGenero(rs.getString("genero"));
                result.setPais(rs.getString("pais"));
                result.setCorreoElectronico(rs.getString("correo_electronico"));
                result.setTelefono(rs.getString("telefono"));
                result.setCelular(rs.getString("celular"));
                result.setDireccion(rs.getString("direccion"));
                result.setFotoUrl(rs.getString("foto_url"));

                logger.info("Match found for genero=" + genero + ", pais=" + pais + ", edad=" + edad);
            } else {
                logger.info("No match found for genero=" + genero + ", pais=" + pais + ", edad=" + edad);
            }

            // Cerrar recursos
            rs.close();
            stmt.close();
            conexion.close();

        } catch (SQLException e) {
            logger.severe("Database error during match search: " + e.getMessage());
        }

        return result;
    }
}
