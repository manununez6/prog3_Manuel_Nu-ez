package uade.prog3.tpo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uade.prog3.tpo.model.Conexion;
import uade.prog3.tpo.model.Item;
import uade.prog3.tpo.model.Nodo;
import uade.prog3.tpo.repository.ItemRepository;
import uade.prog3.tpo.repository.NodoRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Datos para dibujar la red en la interfaz grafica (static/index.html).
 *
 * No tiene logica algoritmica: solo lee lo que hay en Neo4j y lo devuelve
 * en un formato comodo para el navegador. Cada ruta sale una sola vez,
 * tal como esta guardada en la base.
 *
 * GET /api/mapa
 */
@RestController
@RequestMapping("/api/mapa")
public class MapaController {

    public record NodoMapa(String id, String nombre, String tipo) { }

    public record RutaMapa(String origen, String destino, double costo) { }

    public record Mapa(List<NodoMapa> nodos, List<RutaMapa> rutas, List<Item> paquetes) { }

    private final NodoRepository nodoRepository;
    private final ItemRepository itemRepository;

    public MapaController(NodoRepository nodoRepository, ItemRepository itemRepository) {
        this.nodoRepository = nodoRepository;
        this.itemRepository = itemRepository;
    }

    @GetMapping
    public Mapa mapa() {
        List<NodoMapa> nodos = new ArrayList<>();
        List<RutaMapa> rutas = new ArrayList<>();

        for (Nodo n : nodoRepository.findAll()) {
            nodos.add(new NodoMapa(n.getId(), n.getNombre(), n.getTipo()));
            for (Conexion c : n.getConexiones()) {
                rutas.add(new RutaMapa(n.getId(), c.getDestino().getId(), c.getCosto()));
            }
        }

        return new Mapa(nodos, rutas, itemRepository.findAll());
    }
}
