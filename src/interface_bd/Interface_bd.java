/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

package interface_bd;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Interface_bd {
        
    public static void main(String[] args) {
        JFrame janela = new JFrame("Sistema de Gerenciamento de Projetos de Pesquisa Universitários (SIGPesq)");
        janela.setSize(1200, 800);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painel = new JPanel();
        JLabel rotulo = new JLabel("Cadastro de Novo Projeto");
        JButton botao = new JButton("Clique aqui");

        painel.add(rotulo);
        painel.add(botao);
        janela.add(painel);

        janela.setVisible(true);
    }
    
}
