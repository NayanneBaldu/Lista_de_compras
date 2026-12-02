import java.math.BigDecimal;
import java.math.RoundingMode;

public class Produto {
    private int codigo;
    private String nome;
    private int quantidadeDesejada;
    private int quantidadeComprada;
    private BigDecimal precoEstimado;
    private BigDecimal valorGasto = BigDecimal.ZERO;

    public Produto(int codigo, String nome, int quantidade, BigDecimal preco) {
        this.codigo = codigo;
        this.nome = nome;
        this.quantidadeDesejada = quantidade;
        this.precoEstimado = preco;
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getQuantidadeDesejada() { return quantidadeDesejada; }
    public int getQuantidadeComprada() { return quantidadeComprada; }
    public int getQuantidadePendente() { return quantidadeDesejada - quantidadeComprada; }
    public BigDecimal getValorGasto() { return valorGasto; }
    public BigDecimal getValorEstimado() {
        return precoEstimado.multiply(BigDecimal.valueOf(quantidadeDesejada));
    }
    public BigDecimal getValorRestante() {
        return precoEstimado.multiply(BigDecimal.valueOf(getQuantidadePendente()));
    }
    public boolean estaComprado() { return getQuantidadePendente() == 0; }
    public boolean foiCompradoParcialmente() {
        return quantidadeComprada > 0 && getQuantidadePendente() > 0;
    }

    public void atualizar(String nome, int quantidade, BigDecimal preco) {
        if (nome == null || nome.trim().isEmpty())
            throw new IllegalArgumentException("Informe o nome do produto.");
        if (quantidade <= 0 || quantidade < quantidadeComprada)
            throw new IllegalArgumentException("A quantidade não pode ser menor que a já comprada.");
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        this.nome = nome.trim();
        this.quantidadeDesejada = quantidade;
        this.precoEstimado = preco;
    }

    public void registrarCompra(int quantidade, BigDecimal precoPago) {
        if (quantidade <= 0)
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        if (quantidade > getQuantidadePendente())
            throw new IllegalArgumentException("Quantidade maior que o saldo pendente.");
        if (precoPago == null || precoPago.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        valorGasto = valorGasto.add(precoPago.multiply(BigDecimal.valueOf(quantidade)));
        quantidadeComprada += quantidade;
    }

    public BigDecimal getPrecoMedioPago() {
        if (quantidadeComprada == 0) return BigDecimal.ZERO;
        return valorGasto.divide(BigDecimal.valueOf(quantidadeComprada), 2, RoundingMode.HALF_UP);
    }

    public String toString() {
        return "Código: " + codigo + " | " + nome
            + " | Desejada: " + quantidadeDesejada
            + " | Comprada: " + quantidadeComprada
            + " | Pendente: " + getQuantidadePendente()
            + " | Estimado/un.: R$ " + precoEstimado.setScale(2, RoundingMode.HALF_UP)
            + " | Gasto: R$ " + valorGasto.setScale(2, RoundingMode.HALF_UP);
    }
}
