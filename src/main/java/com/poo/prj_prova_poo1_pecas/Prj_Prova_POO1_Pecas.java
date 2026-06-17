/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.poo.prj_prova_poo1_pecas;

import com.poo.prj_prova_poo1_pecas.bo.OficinaBO;
import com.poo.prj_prova_poo1_pecas.menus.MenuPrincipal;
import com.poo.prj_prova_poo1_pecas.util.Conexao;
import java.sql.Connection;

/**
 *
 * @author user
 */
public class Prj_Prova_POO1_Pecas {

    public static void main(String[] args) {
        Connection conn = new Conexao().conectar();
        OficinaBO oBO = new OficinaBO(conn);
        MenuPrincipal menuPrincipal = new MenuPrincipal(oBO);
        menuPrincipal.iniciar();
    }
}
