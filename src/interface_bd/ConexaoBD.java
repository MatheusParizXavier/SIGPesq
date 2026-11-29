/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interface_bd;

//Declaração das Bibliotecas

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class ConexaoBD {
    //Usaremos para ser chamado pelas outras telas para pegar a conexão.
    public static Connection conectar(){
        Connection con = null;
        try{
            //acessar o nosso banco de dados SIGPesq no computador
            String url = "jdbc:mysql://26.209.211.156:3306/SIGPesq?useTimezone=true&serverTimezone=UTC";
            String user = "app";
            String password = "admin";
            
            con = DriverManager.getConnection(url, user, password);
    
        } catch (SQLException e){
            JOptionPane.showMessageDialog(null, "Erro ao conectar com o banco de dados:\n" + e.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
        return con;
    }
}
