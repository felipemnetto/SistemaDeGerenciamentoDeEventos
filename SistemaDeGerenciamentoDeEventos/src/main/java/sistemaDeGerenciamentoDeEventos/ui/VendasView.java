package sistemaDeGerenciamentoDeEventos.ui;

import java.time.format.DateTimeFormatter;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import sistemaDeGerenciamentoDeEventos.dominio.Evento;
import sistemaDeGerenciamentoDeEventos.dominio.GestaoEventos;
import sistemaDeGerenciamentoDeEventos.dominio.Ingresso;
import sistemaDeGerenciamentoDeEventos.dominio.Venda;

@Route(value = "vendas", layout = MainView.class)
@PageTitle("Vendas")
public class VendasView extends VerticalLayout {
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final GestaoEventos gestao = GestaoEventos.getInstance();

    // componentes
    private final ComboBox<Evento> eventos = new ComboBox<>("Evento");
    private final Grid<Venda> grid = new Grid<>();
    private final VerticalLayout painel = new VerticalLayout();

    public VendasView() {
        configurarCampos();
        configurarGrid();
        configurarPainel();

        HorizontalLayout conteudo = new HorizontalLayout(grid, painel);
        conteudo.setWidthFull();
        conteudo.setFlexGrow(1, grid);

        add(new H2("Vendas"), eventos, conteudo);

        atualizar();
    }

    // filtro de enventos

    private void configurarCampos() {
        eventos.setItems(gestao.getEventos());
        eventos.setItemLabelGenerator(e -> e.getTitulo() + " - " + Formatos.data(e.getData()));
        eventos.setWidth("360px");
        eventos.setClearButtonVisible(true); 
        eventos.addValueChangeListener(e -> atualizar());
    }

    // atualiza o filtro por evento, se nao escolher nenhum, mostra todas
    private void atualizar() {
        Evento ev = eventos.getValue();
        if (ev == null) {
            grid.setItems(gestao.getEventos().stream()
                    .flatMap(e -> e.getVendas().stream())
                    .toList());
        } else {
            grid.setItems(ev.getVendas());
        }
        mostrarDetalhes(null);
    }

    // grid das vendas

    private void configurarGrid() {
        grid.addColumn(v -> v.getId()).setHeader("Venda").setAutoWidth(true);
        grid.addColumn(v -> v.getEvento().getTitulo()).setHeader("Evento").setAutoWidth(true);
        grid.addColumn(v -> v.getNomeComprador()).setHeader("Comprador").setAutoWidth(true);
        grid.addColumn(v -> v.getDataHora().format(DATA_HORA)).setHeader("Data e hora").setAutoWidth(true);
        grid.addColumn(v -> v.quantIngresso()).setHeader("Ingressos").setAutoWidth(true);
        grid.addColumn(v -> Formatos.dinheiro(v.calcularTotal())).setHeader("Total").setAutoWidth(true);
        grid.setHeight("420px");

        // quando clica na venda mostra os ingressos
        grid.asSingleSelect().addValueChangeListener(e -> mostrarDetalhes(e.getValue()));
    }

    // detalhes laterais

    private void configurarPainel() {
        painel.setWidth("340px");
        painel.setHeight("420px");
        painel.setPadding(true);
        painel.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        painel.getStyle().set("overflow", "auto");
        mostrarDetalhes(null);
    }

    private void mostrarDetalhes(Venda v) {
        painel.removeAll();
        if (v == null) {
            painel.add(new Span("Selecione uma venda para ver os ingressos."));
            return;
        }
        painel.add(new H3("Ingressos da venda " + v.getId()));

        for (Ingresso i : v.getIngressos()) {
            VerticalLayout bloco = new VerticalLayout(
                    new Span(i.getId() + " - " + i.getModalidade()),
                    new Span("Participante: " + i.getNomeParticipante()),
                    new Span("CPF: " + i.getCpfParticipante()),
                    new Span("Preço: " + Formatos.dinheiro(i.calcularPreco())),
                    new Span("Entrada antecipada: " + (i.permiteEntradaAntecipada() ? "Sim" : "Não")));
            bloco.setPadding(false);
            bloco.setSpacing(false);
            painel.add(bloco);
        }
    }
}
