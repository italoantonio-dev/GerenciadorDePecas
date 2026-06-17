/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.prj_prova_poo1_pecas.bo;

import com.poo.prj_prova_poo1_pecas.dao.OficinaDAO;
import com.poo.prj_prova_poo1_pecas.models.Cliente;
import com.poo.prj_prova_poo1_pecas.models.ItemOrdemServico;
import com.poo.prj_prova_poo1_pecas.models.OrdemServico;
import com.poo.prj_prova_poo1_pecas.models.PecaEstoque;
import java.sql.Connection;
import java.util.List;

/**
 *
 * @author ITALOANTONIOCOSTAFEL
 */
public class OficinaBO {

    private OficinaDAO dao;

    public OficinaBO(Connection conn) {
        this.dao = new OficinaDAO(conn);
    }

    public List<OrdemServico> buscarOrdensDoCliente(String cnpj) throws Exception {
        Cliente cliente = dao.buscarClientePorCnpj(cnpj);
        return dao.listarOsPorCliente(cliente.getId());
    }

    public void aplicarPecaNaOrdem(int idOs, int idPeca, int qtd) throws Exception {
        OrdemServico os = dao.buscarOsPorId(idOs);
        PecaEstoque peca = dao.buscarPecaPorId(idPeca);

        if (peca.getQuantidadeDisponivel() < qtd) {
            throw new Exception("Estoque insuficiente para esta peça");
        }

        double custoAplicado = peca.getPrecoUnitario() * qtd;

        peca.setQuantidadeDisponivel(peca.getQuantidadeDisponivel() - qtd);
        dao.atualizarEstoquePeca(peca);

        os.setCustoTotal(os.getCustoTotal() + custoAplicado);
        dao.atualizarCustoOs(os);
        ItemOrdemServico item = new ItemOrdemServico();
        item.setOrdemServico(os);
        item.setPeca(peca);
        item.setQuantidade(qtd);
        item.setPrecoUnitarioAplicado(peca.getPrecoUnitario());
        dao.inserirItemOs(item);
    }
}
