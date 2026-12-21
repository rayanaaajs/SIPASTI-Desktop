/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.sipasti.config;
import java.sql.Connection;
/**
 *
 * @author raffa
 */
public class TestDatabaseConnection {
    public static void main(String[] args){
        try{
            DatabaseConnection db = new DatabaseConnection();
            try(Connection connection = db.getConnection()){
                System.out.println("Koneksi PostgreSQL Berhasil");
                System.out.println("Database: " + connection.getCatalog());
            }
        }catch(Exception e){
            System.out.println("Koneksi PostgreSQL gagal");
            e.printStackTrace();
        }
    }
}
