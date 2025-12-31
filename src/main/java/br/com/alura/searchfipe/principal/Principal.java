package br.com.alura.searchfipe.principal;

import br.com.alura.searchfipe.model.DadosMarca;
import br.com.alura.searchfipe.model.DadosModelos;
import br.com.alura.searchfipe.model.Veiculo;
import br.com.alura.searchfipe.service.ConsumoApi;
import br.com.alura.searchfipe.service.ConverteDados;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {
    private Scanner escrita = new Scanner(System.in);

    private final String API_URI = "https://parallelum.com.br/fipe/api/v1/";

    private ConsumoApi consumoApi = new ConsumoApi();
    private ConverteDados converteDados = new ConverteDados();


    public void Menu() {
        System.out.println(
                "Escolha um tipo: \nCarros\nMotos\nCaminhoes\n-------");
        String tipo = escrita.nextLine();

        var json = consumoApi.obterDados(API_URI + tipo.toLowerCase() + "/marcas");
        var marcas = converteDados.obterLista(json, DadosMarca.class);

        System.out.println("Lista de Marcas");
        marcas.stream()
                .sorted(Comparator.comparing(DadosMarca::id))
                .limit(10)
                .forEach(System.out::println);

        System.out.println("Escolha a marca pelo codigo: ");
        var marcaCod = escrita.nextLine();

        json = consumoApi.obterDados(API_URI + tipo.toLowerCase() + "/marcas/" + marcaCod + "/modelos");
        var modelosLista = converteDados.obterDados(json, DadosModelos.class);

        System.out.println("Lista de Modelos da marca: ");
        modelosLista.modelos().stream()
                .sorted(Comparator.comparing(DadosMarca::id))
                .forEach(System.out::println);

        System.out.println("Digite o modelo do carro para buscar: ");
        var filtraModelo = escrita.nextLine();

        List<DadosMarca> modelosFiltrados = modelosLista.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(filtraModelo.toLowerCase()))
                .collect(Collectors.toList());

        System.out.println("Lista de modelos encontrados: ");
        modelosFiltrados.forEach(System.out::println);

        System.out.println("Escolha um modelo pelo codigo para executar avaliação: ");
        var modeloCod = escrita.nextLine();

        json = consumoApi.obterDados(API_URI + tipo.toLowerCase() + "/marcas/" + marcaCod + "/modelos/" + modeloCod + "/anos");
        List<DadosMarca> anos = converteDados.obterLista(json, DadosMarca.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i<anos.size();i++){
            json = consumoApi.obterDados(API_URI + tipo.toLowerCase() + "/marcas/" + marcaCod + "/modelos/" + modeloCod + "/anos/"+ anos.get(i).id());
            Veiculo veiculo = converteDados.obterDados(json, Veiculo.class);
            veiculos.add(veiculo);
        }

        System.out.println("Todos os veiculos filtrado por ano: ");
        veiculos.forEach(System.out::println);
    }
}
