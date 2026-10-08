package pe.utp.ferreteria.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.ClienteDTO;

/** Patrón DAO (interfaz): consultas sobre la tabla cliente. Implementación: dao.impl.ClienteDAOImpl. */
public interface ClienteDAO {

    /** Todos los clientes; CLIENTES VARIOS (id 1) primero. */
    List<ClienteDTO> listar() throws SQLException;

    Optional<ClienteDTO> buscarPorId(int id) throws SQLException;
}
