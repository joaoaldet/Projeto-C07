package br.com.biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class BibliotecaDAO {
    private final ConnectionDAO conexao = new ConnectionDAO();

    // Lista de tabelas e colunas permitidas. Isso impede que nomes de tabela/coluna
    // digitados pelo usuario sejam inseridos diretamente no SQL.
    private boolean colunaValida(String tabela, String coluna) {
        String[][] dados = {
            {"autor", "id_autor", "nome", "nacionalidade"},
            {"editora", "id_editora", "nome", "cidade"},
            {"usuario", "id_usuario", "nome", "email"},
            {"livro", "id_livro", "titulo", "ano_publicacao", "id_editora"},
            {"emprestimo", "id_emprestimo", "data_emprestimo", "data_devolucao", "id_usuario"},
            {"autoria_livro", "id_livro", "id_autor"},
            {"item_emprestimo", "id_emprestimo", "id_livro"},
            {"multa", "id_multa", "valor", "paga", "id_emprestimo"}
        };
        for (String[] linha : dados) {
            if (linha[0].equals(tabela)) {
                for (int i = 1; i < linha.length; i++) if (linha[i].equals(coluna)) return true;
            }
        }
        return false;
    }

    private boolean tabelaValida(String tabela) {
        String[] tabelas = {"autor", "editora", "usuario", "livro", "emprestimo", "autoria_livro", "item_emprestimo", "multa"};
        return Arrays.asList(tabelas).contains(tabela);
    }

    public void inserir(String tabela, String[] colunas, String[] valores) {
        if (!tabelaValida(tabela) || colunas.length != valores.length || colunas.length == 0) {
            System.out.println("Dados invalidos para insercao."); return;
        }
        for (String coluna : colunas) if (!colunaValida(tabela, coluna)) {
            System.out.println("Coluna invalida: " + coluna); return;
        }
        StringBuilder sql = new StringBuilder("INSERT INTO " + tabela + " (");
        for (int i = 0; i < colunas.length; i++) { if (i > 0) sql.append(", "); sql.append(colunas[i]); }
        sql.append(") VALUES (");
        for (int i = 0; i < valores.length; i++) { if (i > 0) sql.append(", "); sql.append("?"); }
        sql.append(")");
        try (Connection conn = conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < valores.length; i++) pst.setString(i + 1, valores[i].isEmpty() ? null : valores[i]);
            int linhas = pst.executeUpdate();
            System.out.println(linhas + " registro(s) inserido(s) com sucesso.");
        } catch (SQLException e) { System.out.println("Erro ao inserir: " + e.getMessage()); }
    }

    public void listar(String tabela) {
        if (!tabelaValida(tabela)) { System.out.println("Tabela invalida."); return; }
        consultar("SELECT * FROM " + tabela, new String[0]);
    }

    public void buscar(String tabela, String coluna, String valor) {
        if (!tabelaValida(tabela) || !colunaValida(tabela, coluna)) { System.out.println("Tabela ou coluna invalida."); return; }
        consultar("SELECT * FROM " + tabela + " WHERE " + coluna + " = ?", new String[]{valor});
    }

    public void atualizar(String tabela, String colunaAlterar, String novoValor, String[] colunasFiltro, String[] valoresFiltro) {
        if (!tabelaValida(tabela) || !colunaValida(tabela, colunaAlterar) || colunasFiltro.length != valoresFiltro.length) {
            System.out.println("Dados invalidos para atualizacao."); return;
        }
        for (String c : colunasFiltro) if (!colunaValida(tabela, c)) { System.out.println("Filtro invalido."); return; }
        StringBuilder sql = new StringBuilder("UPDATE " + tabela + " SET " + colunaAlterar + " = ?");
        if (colunasFiltro.length > 0) {
            sql.append(" WHERE ");
            for (int i = 0; i < colunasFiltro.length; i++) {
                if (i > 0) sql.append(" AND ");
                sql.append(colunasFiltro[i]).append(" = ?");
            }
        }
        try (Connection conn = conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql.toString())) {
            pst.setString(1, novoValor);
            for (int i = 0; i < valoresFiltro.length; i++) pst.setString(i + 2, valoresFiltro[i]);
            int linhas = pst.executeUpdate();
            System.out.println(linhas + " registro(s) atualizado(s).");
        } catch (SQLException e) { System.out.println("Erro ao atualizar: " + e.getMessage()); }
    }

    public void excluir(String tabela, String[] colunasFiltro, String[] valoresFiltro) {
        if (!tabelaValida(tabela) || colunasFiltro.length != valoresFiltro.length || colunasFiltro.length == 0) {
            System.out.println("Exclusao cancelada: informe um filtro."); return;
        }
        for (String c : colunasFiltro) if (!colunaValida(tabela, c)) { System.out.println("Filtro invalido."); return; }
        StringBuilder sql = new StringBuilder("DELETE FROM " + tabela + " WHERE ");
        for (int i = 0; i < colunasFiltro.length; i++) { if (i > 0) sql.append(" AND "); sql.append(colunasFiltro[i]).append(" = ?"); }
        try (Connection conn = conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < valoresFiltro.length; i++) pst.setString(i + 1, valoresFiltro[i]);
            int linhas = pst.executeUpdate();
            System.out.println(linhas + " registro(s) excluido(s).");
        } catch (SQLException e) { System.out.println("Erro ao excluir: " + e.getMessage()); }
    }

    public void joinEmprestimosMultas() {
        String sql = "SELECT e.id_emprestimo, u.nome AS usuario, e.data_emprestimo, e.data_devolucao, m.id_multa, m.valor, m.paga " +
                "FROM emprestimo e JOIN multa m ON e.id_emprestimo = m.id_emprestimo " +
                "JOIN usuario u ON e.id_usuario = u.id_usuario";
        consultar(sql, new String[0]);
    }

    public void joinUsuarioEmprestimos() {
        String sql = "SELECT u.id_usuario, u.nome AS usuario, e.id_emprestimo, e.data_emprestimo, e.data_devolucao " +
                "FROM usuario u LEFT JOIN emprestimo e ON u.id_usuario = e.id_usuario ORDER BY u.id_usuario";
        consultar(sql, new String[0]);
    }

    public void joinLivrosAutores() {
        String sql = "SELECT l.id_livro, l.titulo, a.nome AS autor, a.nacionalidade, ed.nome AS editora " +
                "FROM livro l JOIN autoria_livro al ON l.id_livro = al.id_livro " +
                "JOIN autor a ON al.id_autor = a.id_autor " +
                "LEFT JOIN editora ed ON l.id_editora = ed.id_editora ORDER BY l.id_livro";
        consultar(sql, new String[0]);
    }

    private void consultar(String sql, String[] valores) {
        try (Connection conn = conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) pst.setString(i + 1, valores[i]);
            try (ResultSet rs = pst.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colunas = meta.getColumnCount();
                boolean encontrou = false;
                while (rs.next()) {
                    encontrou = true;
                    for (int i = 1; i <= colunas; i++) System.out.print(meta.getColumnLabel(i) + ": " + rs.getString(i) + " | ");
                    System.out.println();
                }
                if (!encontrou) System.out.println("Nenhum registro encontrado.");
            }
        } catch (SQLException e) { System.out.println("Erro na consulta: " + e.getMessage()); }
    }
}
