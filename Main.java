import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    private static Scanner entrada = new Scanner(System.in);
    private static ListaEncadeada lista = new ListaEncadeada();
    private static FilaCompras fila = new FilaCompras();
    private static int proximoCodigo = 1;

    public static void main(String[] args) {
        int opcao;
        do {
            mostrarMenu();
            opcao = lerInteiro("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1: cadastrarProduto(); break;
                    case 2: lista.listarTodos(); break;
                    case 3: buscarProduto(); break;
                    case 4: atualizarProduto(); break;
                    case 5: compraTotal(); break;
                    case 6: compraParcial(); break;
                    case 7: lista.listarComprados(); break;
                    case 8: lista.listarPendentes(); break;
                    case 9: fila.exibir(); break;
                    case 10: removerProduto(); break;
                    case 11: mostrarResumo(); break;
                    case 0: System.out.println("Programa encerrado!"); break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Atenção: " + e.getMessage());
            }
            System.out.println();
        } while (opcao != 0);
    }

    private static void mostrarMenu() {
        System.out.println("======================================");
        System.out.println("          LISTA DE COMPRAS");
        System.out.println("======================================");
        System.out.println("1 - Cadastrar produto");
        System.out.println("2 - Listar todos os produtos");
        System.out.println("3 - Buscar produto");
        System.out.println("4 - Atualizar produto");
        System.out.println("5 - Registrar compra total");
        System.out.println("6 - Registrar compra parcial");
        System.out.println("7 - Produtos totalmente comprados");
        System.out.println("8 - Produtos pendentes");
        System.out.println("9 - Visualizar fila de compras");
        System.out.println("10 - Remover produto");
        System.out.println("11 - Resumo financeiro");
        System.out.println("0 - Sair");
        System.out.println("======================================");
    }

    private static void cadastrarProduto() {
        String nome = lerTexto("Nome: ");
        int qtd = lerPositivo("Quantidade desejada: ");
        BigDecimal preco = lerPreco("Preço estimado por unidade: R$ ");
        Produto p = new Produto(proximoCodigo, nome, qtd, preco);
        if (lista.inserir(p)) {
            System.out.println("Produto cadastrado! Código: " + proximoCodigo);
            proximoCodigo++;
            fila.atualizarFila(lista);
        }
    }

    private static void buscarProduto() {
        System.out.println("1 - Por código");
        System.out.println("2 - Por nome");
        int tipo = lerInteiro("Escolha: ");
        Produto p = null;
        if (tipo == 1) p = lista.buscarPorCodigo(lerPositivo("Código: "));
        else if (tipo == 2) p = lista.buscarPorNome(lerTexto("Nome: "));
        else {
            System.out.println("Opção inválida.");
            return;
        }
        System.out.println(p == null ? "Produto não encontrado." : p);
    }

    private static void atualizarProduto() {
        int codigo = lerPositivo("Código do produto: ");
        Produto p = lista.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        System.out.println("Atual: " + p);
        String nome = lerTexto("Novo nome: ");
        int qtd = lerPositivo("Nova quantidade desejada: ");
        BigDecimal preco = lerPreco("Novo preço estimado: R$ ");
        lista.atualizar(codigo, nome, qtd, preco);
        fila.atualizarFila(lista);
        System.out.println("Produto atualizado.");
    }

    private static void compraTotal() {
        int codigo = lerPositivo("Código do produto: ");
        Produto p = lista.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        int falta = p.getQuantidadePendente();
        if (falta == 0) {
            System.out.println("Esse produto já foi totalmente comprado.");
            return;
        }
        BigDecimal preco = lerPreco("Preço pago por unidade: R$ ");
        p.registrarCompra(falta, preco);
        fila.atualizarFila(lista);
        System.out.println("Compra total registrada!");
    }

    private static void compraParcial() {
        int codigo = lerPositivo("Código do produto: ");
        Produto p = lista.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        int qtd = lerPositivo("Quantidade comprada (faltam " + p.getQuantidadePendente() + "): ");
        BigDecimal preco = lerPreco("Preço pago por unidade: R$ ");
        p.registrarCompra(qtd, preco);
        fila.atualizarFila(lista);
        System.out.println("Compra parcial registrada!");
    }

    private static void removerProduto() {
        int codigo = lerPositivo("Código do produto: ");
        if (lista.remover(codigo)) {
            fila.atualizarFila(lista);
            System.out.println("Produto removido.");
        } else System.out.println("Produto não encontrado.");
    }

    private static void mostrarResumo() {
        int total = 0, completos = 0, parciais = 0, naoComprados = 0;
        BigDecimal estimado = BigDecimal.ZERO;
        BigDecimal gasto = BigDecimal.ZERO;
        BigDecimal restante = BigDecimal.ZERO;

        Object atual = lista.getInicio();
        while (atual != null) {
            Produto p = lista.getProduto(atual);
            total++;
            if (p.estaComprado()) completos++;
            else if (p.foiCompradoParcialmente()) parciais++;
            else naoComprados++;
            estimado = estimado.add(p.getValorEstimado());
            gasto = gasto.add(p.getValorGasto());
            restante = restante.add(p.getValorRestante());
            atual = lista.getProximo(atual);
        }

        System.out.println("========== RESUMO ==========");
        System.out.println("Produtos cadastrados: " + total);
        System.out.println("Totalmente comprados: " + completos);
        System.out.println("Parcialmente comprados: " + parciais);
        System.out.println("Ainda não comprados: " + naoComprados);
        System.out.println("Valor estimado: R$ " + dinheiro(estimado));
        System.out.println("Valor gasto: R$ " + dinheiro(gasto));
        System.out.println("Valor que falta: R$ " + dinheiro(restante));
        System.out.println("============================");
    }

    private static String dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("O campo não pode ficar vazio.");
        }
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static int lerPositivo(String mensagem) {
        while (true) {
            int numero = lerInteiro(mensagem);
            if (numero > 0) return numero;
            System.out.println("Digite um valor maior que zero.");
        }
    }

    private static BigDecimal lerPreco(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim().replace(",", ".");
            try {
                BigDecimal valor = new BigDecimal(texto);
                if (valor.compareTo(BigDecimal.ZERO) >= 0) return valor;
                System.out.println("O preço não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Preço inválido. Exemplo: 12,50");
            }
        }
    }
}
