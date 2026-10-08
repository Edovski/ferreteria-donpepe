package pe.utp.ferreteria.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.ClienteDAO;
import pe.utp.ferreteria.dto.ClienteDTO;

/** Patrón DAO (implementación JDBC para MySQL). PreparedStatement y try-with-resources. */
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SELECT_CLIENTE =
            "SELECT id_cliente, tipo_documento, numero_documento, nombre, telefono FROM cliente ";

    @Override
    public List<ClienteDTO> listar() throws SQLException {
        List<ClienteDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_CLIENTE + "ORDER BY id_cliente");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Optional<ClienteDTO> buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_CLIENTE + "WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    private ClienteDTO mapear(ResultSet rs) throws SQLException {
        ClienteDTO c = new ClienteDTO();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setTipoDocumento(rs.getString("tipo_documento"));
        c.setNumeroDocumento(rs.getString("numero_documento"));
        c.setNombre(rs.getString("nombre"));
        c.setTelefono(rs.getString("telefono"));
        return c;
    }
}
