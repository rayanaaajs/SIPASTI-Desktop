/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.sipasti.sparepart;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author raffa
 */
public interface SparepartDAO {
    List<Sparepart> getAll() throws SQLException;
    void insert(Sparepart sparepart) throws SQLException;
    void update(Sparepart sparepart) throws SQLException;
    void delete(int idSparepart) throws SQLException;
}
