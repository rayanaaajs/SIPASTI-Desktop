
package id.ac.polinema.sipasti.sparepart.tipe;

import java.sql.SQLException;
import java.util.List;

public interface TipeSparepartDAO {

    List<TipeSparepart> getAll() throws SQLException;

    void insert(TipeSparepart tipe) throws SQLException;

    void update(TipeSparepart tipe) throws SQLException;
}
