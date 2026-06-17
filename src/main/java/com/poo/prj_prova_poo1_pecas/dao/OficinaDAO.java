package com.poo.prj_prova_poo1_pecas.dao;

import com.poo.prj_prova_poo1_pecas.models.Cliente;
import com.poo.prj_prova_poo1_pecas.models.ItemOrdemServico;
import com.poo.prj_prova_poo1_pecas.models.OrdemServico;
import com.poo.prj_prova_poo1_pecas.models.PecaEstoque;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OficinaDAO {

    private Connection conn;

    public OficinaDAO(Connection conn) {
        this.conn = conn;
    }

    public Cliente buscarClientePorCnpj(String cnpj) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE cnpj = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cnpj);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setCnpj(rs.getString("cnpj"));
                return c;
            }

        }
        return null;
    }

    public List<OrdemServico> listarOsPorCliente(int idCliente) throws SQLException {
        List<OrdemServico> lista = new ArrayList<>();
        String sql = "SELECT * FROM ordem_servico WHERE id_cliente = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                OrdemServico os = new OrdemServico();
                os.setId(rs.getInt("id"));
                os.setPlacaVeiculo(rs.getString("placa_veiculo"));
                os.setStatus(rs.getString("status"));
                os.setCustoTotal(rs.getDouble("custo_total"));
                lista.add(os);
            }
        }
        return lista;
    }

    public OrdemServico buscarOsPorId(int id) throws SQLException {
        String sql = "SELECT * FROM ordem_servico WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                OrdemServico os = new OrdemServico();
                os.setId(rs.getInt("id"));
                os.setPlacaVeiculo(rs.getString("placa_veiculo"));
                os.setStatus(rs.getString("status"));
                os.setCustoTotal(rs.getDouble("custo_total"));
                return os;
            }
        }
        return null;
    }

    public PecaEstoque buscarPecaPorId(int id) throws SQLException {
        String sql = "SELECT * FROM peca_estoque WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                PecaEstoque pe = new PecaEstoque();
                pe.setId(rs.getInt("id"));
                pe.setNomePeca(rs.getString("nome_peca"));
                pe.setPrecoUnitario(rs.getDouble("preco_unitario"));
                pe.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
                return pe;
            }
        }
        return null;
    }

    public void atualizarEstoquePeca(PecaEstoque peca) throws SQLException {
        String sql = "UPDATE peca_estoque SET quantidade_disponivel = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, peca.getQuantidadeDisponivel());
            stmt.setInt(2, peca.getId());
            stmt.executeUpdate();
        }
    }

    public void inserirItemOs(ItemOrdemServico ios) throws SQLException {
        String sql = "INSERT INTO ordem_servico_peca (id_ordem_servico, id_peca, quantidade, preco_unitario_aplicado) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ios.getOrdemServico().getId());
            stmt.setInt(2, ios.getPeca().getId());
            stmt.setInt(3, ios.getQuantidade());
            stmt.setDouble(4, ios.getPrecoUnitarioAplicado());
            stmt.executeUpdate();
        }
    }

    public void atualizarCustoOs(OrdemServico os) throws SQLException {
        String sql = "UPDATE ordem_servico SET custo_total = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, os.getCustoTotal());
            stmt.setInt(2, os.getId());
            stmt.executeUpdate();
        }
    }
}
