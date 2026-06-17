package com.poo.prj_prova_poo1_pecas.models;

public class ItemOrdemServico {
    private OrdemServico ordemServico;
    private PecaEstoque peca;
    private int quantidade;
    private double precoUnitarioAplicado;

    public ItemOrdemServico() {}
    
    public OrdemServico getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServico ordemServico) { this.ordemServico = ordemServico; }
    public PecaEstoque getPeca() { return peca; }
    public void setPeca(PecaEstoque peca) { this.peca = peca; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public double getPrecoUnitarioAplicado() { return precoUnitarioAplicado; }
    public void setPrecoUnitarioAplicado(double precoUnitarioAplicado) { this.precoUnitarioAplicado = precoUnitarioAplicado; }
}
