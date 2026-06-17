package com.poo.prj_prova_poo1_pecas.menus;
import com.poo.prj_prova_poo1_pecas.bo.OficinaBO;
import com.poo.prj_prova_poo1_pecas.models.OrdemServico;
import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {
    private OficinaBO bo;

    public MenuPrincipal(OficinaBO bo) {
        this.bo = bo;
    }

    public void iniciar() {
        try (Scanner scanner = new Scanner(System.in)) {
            int opcao = -1;

            while (opcao != 0) {
                System.out.println("\n--- OFICINA ---");
                System.out.println("1. Aplicar Peca em Ordem de Servico");
                System.out.println("0. Sair");
                System.out.print("Escolha uma opcao: ");

                try {
                    opcao = Integer.parseInt(scanner.nextLine());

                    if (opcao == 1) {
                        executarFluxoAplicacaoPeca(scanner);
                    } else if (opcao != 0) {
                        System.out.println("Opcao invalida.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Erro: Digite um numero valido.");
                }
            }
            System.out.println("Sistema encerrado.");
        }
    }

    private void executarFluxoAplicacaoPeca(Scanner scanner) {
        try {
            System.out.print("Informe o CNPJ do Cliente: ");
            String cnpj = scanner.nextLine();

            List<OrdemServico> ordens = bo.buscarOrdensDoCliente(cnpj);
            
            if (ordens.isEmpty()) {
                System.out.println("Nenhuma Ordem de Servico encontrada para este cliente.");
                return;
            }

            System.out.println("\n--- ORDENS DE SERVICO DO CLIENTE ---");
            for (OrdemServico os : ordens) {
                System.out.printf("ID OS: %d | Placa: %s | Status: %s | Custo: R$%.2f\n", 
                        os.getId(), os.getPlacaVeiculo(), os.getStatus(), os.getCustoTotal());
            }

            System.out.print("\nDigite o ID da Ordem de Servico (OS): ");
            int idOs = Integer.parseInt(scanner.nextLine());

            System.out.print("Digite o ID da Peca a ser utilizada: ");
            int idPeca = Integer.parseInt(scanner.nextLine());

            System.out.print("Digite a quantidade de pecas a instalar: ");
            int qtd = Integer.parseInt(scanner.nextLine());

            bo.aplicarPecaNaOrdem(idOs, idPeca, qtd);
            System.out.println("Sucesso! Peca aplicada, estoque deduzido e faturamento atualizado.");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
