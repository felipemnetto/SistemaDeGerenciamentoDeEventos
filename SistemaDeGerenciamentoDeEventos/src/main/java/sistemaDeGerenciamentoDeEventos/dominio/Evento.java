package sistemaDeGerenciamentoDeEventos.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Evento{

    private int capacidadeMax, limiteProm, countIngressos, countIngressosProm;
    private String id, titulo, descricao, local;
    private LocalDate data;
    private LocalTime horario_inicio;
    private BigDecimal precoBase, percentDescontoPromocional;
    private List<Venda> vendas;

    public Evento(String id, String titulo, String descricao, String local,
            LocalDate data, LocalTime horario_inicio, int capacidadeMax, BigDecimal precoBase,
            int limiteProm, BigDecimal percentDescontoPromocional){

        if (id == null || id.isBlank() ||
            titulo == null || titulo.isBlank() ||
            descricao == null || descricao.isBlank() ||
            local == null || local.isBlank()) {
            throw new RegraDeNegocioException(
                "Os dados textuais do evento são obrigatórios."
            );
        }
        if (data == null || horario_inicio == null) {
            throw new RegraDeNegocioException(
                "A data e o horário do evento são obrigatórios."
            );
        }
        if (capacidadeMax <= 0 || limiteProm < 0 ||
            limiteProm > capacidadeMax) {
            throw new RegraDeNegocioException(
                "Capacidade ou limite promocional inválido."
            );
        }
        if (precoBase == null || precoBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraDeNegocioException(
                "O preço base não pode ser nulo ou negativo."
            );
        }
        if (percentDescontoPromocional == null ||
            percentDescontoPromocional.compareTo(BigDecimal.ZERO) < 0 ||
            percentDescontoPromocional.compareTo(
                new BigDecimal("100")) > 0) {

            throw new RegraDeNegocioException(
                "O desconto deve estar entre 0 e 100%."
            );
        }

        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.data = data;
        this.horario_inicio = horario_inicio;
        this.capacidadeMax = capacidadeMax;
        this.precoBase = precoBase;
        this.limiteProm = limiteProm;
        this.percentDescontoPromocional = percentDescontoPromocional;
        this.vendas = new LinkedList<>();
    }

    public boolean addListaVenda(Venda aux){
        if (aux == null) {
            throw new RegraDeNegocioException("A venda não pode ser nula.");
        }
        if (aux.getEvento() != this) {
            throw new RegraDeNegocioException(
                    "A venda pertence a outro evento.");
        }
        if(!vendas.contains(aux)){
            vendas.add(aux);
            countIngressos += aux.quantIngresso();
            countIngressosProm += aux.quantIngressoPromo();
            return true;
        }

        return false;
    }

    public String modalidadeMaisVendida(Evento e){
        return e.getVendas().stream()
                .flatMap(v -> v.getIngressos().stream())
                .collect(Collectors.groupingBy(Ingresso::getModalidade, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

    }

    // participantes com direito à entrada antecipada em um evento
    public int entradaAntecipada(Evento evento) {
        return (int) evento.getVendas().stream()
                .flatMap(v -> v.getIngressos().stream())
                .filter(Ingresso::permiteEntradaAntecipada)
                .count();
    }

    public BigDecimal getArrecadacao(){
        return vendas.stream()
                    .map(Venda::getValorTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

    public int calcularDisponibilidade(){
        return  capacidadeMax - countIngressos;
    }

    public int disponibilidadePromocional(){
        return limiteProm - countIngressosProm;
    }

    public double percentualOcupacao() {
    return (capacidadeMax - calcularDisponibilidade()) / (double) capacidadeMax;
    }

    public int getLimiteProm() {
        return limiteProm;
    }

    public BigDecimal getPercentDescontoPromocional() {
        return percentDescontoPromocional;
    }

    public BigDecimal getPrecoBase(){
        return precoBase;
    }

    public String getId() {
        return id;
    }

    public int getCapacidadeMax() {
        return capacidadeMax;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getLocal() {
        return local;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHoraInicio() {
        return horario_inicio;
    }

    public List<Venda> getVendas() {
        return List.copyOf(vendas);
    }

    public int getTotalVendas(){
        return vendas.size();
    }

    public boolean verificaHoras() {
        return verificaHoras(LocalDateTime.now());
    }

    public boolean verificaHoras(LocalDateTime momento) {
        return momento.isBefore(LocalDateTime.of(data, horario_inicio));
    }
}
