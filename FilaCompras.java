public class FilaCompras {
    // Nó da fila. A fila é independente da lista encadeada.
    private class No {
        Produto produto;
        No proximo;
        No(Produto produto) { this.produto = produto; }
    }

    private No inicio;
    private No fim;
    private int quantidade;

    // Enqueue: acrescenta no final.
    public void enqueue(Produto produto) {
        if (produto == null || produto.getQuantidadePendente() == 0) return;
        No novo = new No(produto);
        if (inicio == null) inicio = novo;
        else fim.proximo = novo;
        fim = novo;
        quantidade++;
    }

    // Dequeue: retira do começo.
    public Produto dequeue() {
        if (inicio == null) return null;
        Produto produto = inicio.produto;
        inicio = inicio.proximo;
        quantidade--;
        if (inicio == null) fim = null;
        return produto;
    }

    // Peek: consulta o primeiro sem retirar.
    public Produto peek() {
        return inicio == null ? null : inicio.produto;
    }

    public boolean estaVazia() { return inicio == null; }
    public int getQuantidade() { return quantidade; }

    public void limpar() {
        inicio = null;
        fim = null;
        quantidade = 0;
    }

    public void exibir() {
        if (estaVazia()) {
            System.out.println("A fila está vazia.");
            return;
        }
        No atual = inicio;
        int posicao = 1;
        while (atual != null) {
            System.out.println(posicao + " - " + atual.produto.getNome()
                + " | Pendente: " + atual.produto.getQuantidadePendente());
            atual = atual.proximo;
            posicao++;
        }
    }

    // Recria a fila com os produtos pendentes, respeitando a ordem de cadastro.
    public void atualizarFila(ListaEncadeada lista) {
        limpar();
        Object atual = lista.getInicio();
        while (atual != null) {
            Produto p = lista.getProduto(atual);
            if (p.getQuantidadePendente() > 0) enqueue(p);
            atual = lista.getProximo(atual);
        }
    }
}
