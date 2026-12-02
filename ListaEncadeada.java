import java.math.BigDecimal;

public class ListaEncadeada {
    // Nó da lista: guarda um produto e aponta para o próximo.
    private class No {
        Produto produto;
        No proximo;
        No(Produto produto) { this.produto = produto; }
    }

    private No inicio;
    private int quantidade;

    public boolean inserir(Produto produto) {
        if (buscarPorCodigo(produto.getCodigo()) != null) return false;
        No novo = new No(produto);
        if (inicio == null) {
            inicio = novo;
        } else {
            No atual = inicio;
            while (atual.proximo != null) atual = atual.proximo;
            atual.proximo = novo;
        }
        quantidade++;
        return true;
    }

    public Produto buscarPorCodigo(int codigo) {
        No atual = inicio;
        while (atual != null) {
            if (atual.produto.getCodigo() == codigo) return atual.produto;
            atual = atual.proximo;
        }
        return null;
    }

    public Produto buscarPorNome(String nome) {
        No atual = inicio;
        while (atual != null) {
            if (atual.produto.getNome().equalsIgnoreCase(nome.trim())) return atual.produto;
            atual = atual.proximo;
        }
        return null;
    }

    public boolean atualizar(int codigo, String nome, int qtd, BigDecimal preco) {
        Produto p = buscarPorCodigo(codigo);
        if (p == null) return false;
        p.atualizar(nome, qtd, preco);
        return true;
    }

    public boolean remover(int codigo) {
        if (inicio == null) return false;
        if (inicio.produto.getCodigo() == codigo) {
            inicio = inicio.proximo;
            quantidade--;
            return true;
        }
        No anterior = inicio;
        No atual = inicio.proximo;
        while (atual != null) {
            if (atual.produto.getCodigo() == codigo) {
                anterior.proximo = atual.proximo;
                quantidade--;
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }
        return false;
    }

    public void listarTodos() {
        if (inicio == null) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        No atual = inicio;
        while (atual != null) {
            System.out.println(atual.produto);
            atual = atual.proximo;
        }
    }

    public void listarComprados() {
        No atual = inicio;
        boolean encontrou = false;
        while (atual != null) {
            if (atual.produto.estaComprado()) {
                System.out.println(atual.produto);
                encontrou = true;
            }
            atual = atual.proximo;
        }
        if (!encontrou) System.out.println("Nenhum produto totalmente comprado.");
    }

    public void listarPendentes() {
        No atual = inicio;
        boolean encontrou = false;
        while (atual != null) {
            if (!atual.produto.estaComprado()) {
                System.out.println(atual.produto);
                encontrou = true;
            }
            atual = atual.proximo;
        }
        if (!encontrou) System.out.println("Nenhum produto pendente.");
    }

    public int getQuantidade() { return quantidade; }

    // Métodos usados para percorrer a lista ao atualizar a fila e o resumo.
    public Object getInicio() { return inicio; }
    public Produto getProduto(Object no) { return ((No) no).produto; }
    public Object getProximo(Object no) { return ((No) no).proximo; }
}
