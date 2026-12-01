package br.com.biblioteca;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static final BibliotecaDAO dao = new BibliotecaDAO();

    // Campos usados para inserir, atualizar e filtrar cada entidade.
    private static final Map<String, String[]> CAMPOS_INSERCAO = new LinkedHashMap<String, String[]>();
    private static final Map<String, String[]> CHAVES = new LinkedHashMap<String, String[]>();
    private static final Map<String, String[]> CAMPOS_ATUALIZAVEIS = new LinkedHashMap<String, String[]>();
    private static final Map<String, String[]> CAMPOS_FILTRO = new LinkedHashMap<String, String[]>();
    private static final String[] TABELAS = {"autor", "editora", "usuario", "livro", "emprestimo", "autoria_livro", "item_emprestimo", "multa"};

    static {
        CAMPOS_INSERCAO.put("autor", new String[]{"nome", "nacionalidade"});
        CAMPOS_INSERCAO.put("editora", new String[]{"nome", "cidade"});
        CAMPOS_INSERCAO.put("usuario", new String[]{"nome", "email"});
        CAMPOS_INSERCAO.put("livro", new String[]{"titulo", "ano_publicacao", "id_editora"});
        CAMPOS_INSERCAO.put("emprestimo", new String[]{"data_emprestimo", "data_devolucao", "id_usuario"});
        CAMPOS_INSERCAO.put("autoria_livro", new String[]{"id_livro", "id_autor"});
        CAMPOS_INSERCAO.put("item_emprestimo", new String[]{"id_emprestimo", "id_livro"});
        CAMPOS_INSERCAO.put("multa", new String[]{"valor", "paga", "id_emprestimo"});

        CHAVES.put("autor", new String[]{"id_autor"});
        CHAVES.put("editora", new String[]{"id_editora"});
        CHAVES.put("usuario", new String[]{"id_usuario"});
        CHAVES.put("livro", new String[]{"id_livro"});
        CHAVES.put("emprestimo", new String[]{"id_emprestimo"});
        CHAVES.put("autoria_livro", new String[]{"id_livro", "id_autor"});
        CHAVES.put("item_emprestimo", new String[]{"id_emprestimo", "id_livro"});
        CHAVES.put("multa", new String[]{"id_multa"});

        CAMPOS_ATUALIZAVEIS.put("autor", new String[]{"nome", "nacionalidade"});
        CAMPOS_ATUALIZAVEIS.put("editora", new String[]{"nome", "cidade"});
        CAMPOS_ATUALIZAVEIS.put("usuario", new String[]{"nome", "email"});
        CAMPOS_ATUALIZAVEIS.put("livro", new String[]{"titulo", "ano_publicacao", "id_editora"});
        CAMPOS_ATUALIZAVEIS.put("emprestimo", new String[]{"data_emprestimo", "data_devolucao", "id_usuario"});
        CAMPOS_ATUALIZAVEIS.put("autoria_livro", new String[]{"id_livro", "id_autor"});
        CAMPOS_ATUALIZAVEIS.put("item_emprestimo", new String[]{"id_emprestimo", "id_livro"});
        CAMPOS_ATUALIZAVEIS.put("multa", new String[]{"valor", "paga"});

        CAMPOS_FILTRO.put("autor", new String[]{"id_autor", "nome", "nacionalidade"});
        CAMPOS_FILTRO.put("editora", new String[]{"id_editora", "nome", "cidade"});
        CAMPOS_FILTRO.put("usuario", new String[]{"id_usuario", "nome", "email"});
        CAMPOS_FILTRO.put("livro", new String[]{"id_livro", "titulo", "ano_publicacao", "id_editora"});
        CAMPOS_FILTRO.put("emprestimo", new String[]{"id_emprestimo", "data_emprestimo", "data_devolucao", "id_usuario"});
        CAMPOS_FILTRO.put("autoria_livro", new String[]{"id_livro", "id_autor"});
        CAMPOS_FILTRO.put("item_emprestimo", new String[]{"id_emprestimo", "id_livro"});
        CAMPOS_FILTRO.put("multa", new String[]{"id_multa", "valor", "paga", "id_emprestimo"});
    }

    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println("\n========== SISTEMA DA BIBLIOTECA ==========");
            System.out.println("1 - Gerenciar entidades (CRUD)");
            System.out.println("2 - Executar consultas JOIN");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha: ");
            if (opcao == 1) menuEntidades();
            else if (opcao == 2) menuJoins();
            else if (opcao != 0) System.out.println("Opcao invalida.");
        } while (opcao != 0);
        System.out.println("Sistema encerrado.");
    }

    private static void menuEntidades() {
        System.out.println("\n--- ENTIDADES ---");
        for (int i = 0; i < TABELAS.length; i++) System.out.println((i + 1) + " - " + TABELAS[i]);
        System.out.println("0 - Voltar");
        int opcao = lerInteiro("Escolha a entidade: ");
        if (opcao == 0) return;
        if (opcao < 1 || opcao > TABELAS.length) { System.out.println("Opcao invalida."); return; }
        menuOperacoes(TABELAS[opcao - 1]);
    }

    private static void menuOperacoes(String tabela) {
        int opcao;
        do {
            System.out.println("\n--- " + tabela.toUpperCase() + " ---");
            System.out.println("1 - Inserir registro");
            System.out.println("2 - Busca geral (todos os registros)");
            System.out.println("3 - Buscar por filtro");
            System.out.println("4 - Atualizar registro");
            System.out.println("5 - Excluir registro");
            System.out.println("0 - Voltar");
            opcao = lerInteiro("Escolha: ");
            switch (opcao) {
                case 1: inserir(tabela); break;
                case 2: dao.listar(tabela); break;
                case 3: buscar(tabela); break;
                case 4: atualizar(tabela); break;
                case 5: excluir(tabela); break;
                case 0: break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private static void inserir(String tabela) {
        String[] campos = CAMPOS_INSERCAO.get(tabela);
        String[] valores = new String[campos.length];
        System.out.println("Digite os dados. Para um campo opcional sem valor, pressione ENTER.");
        for (int i = 0; i < campos.length; i++) valores[i] = lerTexto(campos[i] + ": ");
        dao.inserir(tabela, campos, valores);
    }

    private static void buscar(String tabela) {
        String[] campos = CAMPOS_FILTRO.get(tabela);
        int indice = escolherCampo("Campo para pesquisa:", campos);
        String valor = lerTexto("Valor exato para buscar: ");
        dao.buscar(tabela, campos[indice], valor);
    }

    private static void atualizar(String tabela) {
        System.out.println("\n--- ATUALIZACAO ---");
        System.out.println("1 - Atualizar com filtro");
        System.out.println("2 - Atualizar sem filtro");
        System.out.println("0 - Voltar");
        int opcao = lerInteiro("Escolha: ");
        if (opcao == 0) return;
        if (opcao != 1 && opcao != 2) {
            System.out.println("Opcao invalida.");
            return;
        }
        String[] campos = CAMPOS_ATUALIZAVEIS.get(tabela);
        int indice = escolherCampo("Qual campo deseja atualizar?", campos);
        String novoValor = lerTexto("Novo valor para " + campos[indice] + ": ");
        String[] colunasFiltro = new String[0];
        String[] valoresFiltro = new String[0];
        if (opcao == 1) {
            colunasFiltro = CHAVES.get(tabela);
            valoresFiltro = lerValoresChave(colunasFiltro);
        } else {
            System.out.println("ATENCAO: todos os registros serao alterados!");
        }
        System.out.println("Confirma a atualizacao? (S/N)");
        if (lerTexto("").equalsIgnoreCase("S")) {
            dao.atualizar(tabela, campos[indice], novoValor, colunasFiltro, valoresFiltro);
        } else {
            System.out.println("Atualizacao cancelada.");
        }
    }

    private static void excluir(String tabela) {
        String[] chaves = CHAVES.get(tabela);
        String[] valoresChave = lerValoresChave(chaves);
        System.out.println("Confirma a exclusao? (S/N)");
        if (lerTexto("").equalsIgnoreCase("S")) dao.excluir(tabela, chaves, valoresChave);
        else System.out.println("Exclusao cancelada.");
    }

    private static String[] lerValoresChave(String[] chaves) {
        String[] valores = new String[chaves.length];
        System.out.println("Informe a chave do registro:");
        for (int i = 0; i < chaves.length; i++) valores[i] = lerTexto(chaves[i] + ": ");
        return valores;
    }

    private static void menuJoins() {
        int opcao;
        do {
            System.out.println("\n--- CONSULTAS JOIN ---");
            System.out.println("1 - Relacionamento 1:1 (emprestimo e multa)");
            System.out.println("2 - Relacionamento 1:N (usuario e emprestimos)");
            System.out.println("3 - Relacionamento N:M (livros e autores)");
            System.out.println("0 - Voltar");
            opcao = lerInteiro("Escolha: ");
            switch (opcao) {
                case 1: dao.joinEmprestimosMultas(); break;
                case 2: dao.joinUsuarioEmprestimos(); break;
                case 3: dao.joinLivrosAutores(); break;
                case 0: break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private static int escolherCampo(String titulo, String[] campos) {
        System.out.println(titulo);
        for (int i = 0; i < campos.length; i++) System.out.println((i + 1) + " - " + campos[i]);
        int opcao = lerInteiro("Escolha: ");
        while (opcao < 1 || opcao > campos.length) {
            System.out.println("Opcao invalida.");
            opcao = lerInteiro("Escolha: ");
        }
        return opcao - 1;
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try { System.out.print(mensagem); return Integer.parseInt(entrada.nextLine()); }
            catch (NumberFormatException e) { System.out.println("Digite um numero inteiro valido."); }
        }
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine();
    }
}
